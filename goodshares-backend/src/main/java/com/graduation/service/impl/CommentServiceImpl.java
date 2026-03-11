package com.graduation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.CommentMapper;
import com.graduation.mapper.NoticeMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Answer;
import com.graduation.model.Comment;
import com.graduation.model.Notice;
import com.graduation.model.Question;
import com.graduation.model.User;
import com.graduation.service.ICommentService;
import com.graduation.utils.SanitizeResult;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.CommentVo;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private SchemaSupportService schemaSupportService;
    @Resource
    private NoticeRealtimeService noticeRealtimeService;
    @Resource
    private HotQuestionCacheService hotQuestionCacheService;
    @Resource
    private SensitiveWordService sensitiveWordService;

    @Transactional
    @Override
    public Comment saveComment(CommentVo commentVo, String username) {
        User user = userMapper.findUserByUsername(username);
        Answer answer = answerMapper.selectById(commentVo.getAnswerId());
        if (answer == null || !Objects.equals(answer.getVisibleStatus(), 1)) {
            throw new ServiceException("Answer not found");
        }
        Question question = questionMapper.selectById(answer.getQuestId());
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        SanitizeResult contentResult = sensitiveWordService.sanitizePlainText(commentVo.getContent());
        Comment comment = new Comment()
                .setUserId(user.getId())
                .setContent(contentResult.getSanitizedText())
                .setAnswerId(commentVo.getAnswerId())
                .setUserNickName(user.getNickname())
                .setCreatetime(LocalDateTime.now())
                .setVisibleStatus(1);
        int rows = commentMapper.insert(comment);
        if (rows != 1) {
            throw new ServiceException("Failed to create comment");
        }
        insertStructuredCommentNotice(question, answer, comment, user);
        hotQuestionCacheService.refreshQuestion(question.getId());
        return comment;
    }

    @Override
    public boolean removeCommentById(Long id, String username) {
        User user = userMapper.findUserByUsername(username);
        if (user.getType() == 1) {
            return commentMapper.deleteById(id) == 1;
        }
        Comment comment = commentMapper.selectById(id);
        if (comment != null && Objects.equals(comment.getVisibleStatus(), 1) && Objects.equals(user.getId(), comment.getUserId())) {
            return commentMapper.deleteById(id) == 1;
        }
        throw new ServiceException("You cannot delete this comment");
    }

    @Transactional
    @Override
    public Comment updateComment(Long commentId, CommentVo commentVo, String username) {
        User user = userMapper.findUserByUsername(username);
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null && Objects.equals(comment.getVisibleStatus(), 1)
                && (user.getType() == 1 || Objects.equals(user.getId(), comment.getUserId()))) {
            SanitizeResult contentResult = sensitiveWordService.sanitizePlainText(commentVo.getContent());
            int rows = commentMapper.updateCommentContentById(contentResult.getSanitizedText(), commentId);
            if (rows != 1) {
                throw new ServiceException("Failed to update comment");
            }
            comment.setContent(contentResult.getSanitizedText());
            return comment;
        }
        throw new ServiceException("You cannot update this comment");
    }

    private void insertStructuredCommentNotice(Question question, Answer answer, Comment comment, User actor) {
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "comment notice write");
            return;
        }
        try {
            if (!Objects.equals(actor.getId(), answer.getUserId())) {
                Notice answerNotice = new Notice()
                        .setType(Notice.COMMENT_ANSWER)
                        .setQuestionId(question.getId())
                        .setAnswerId(answer.getId())
                        .setCommentId(comment.getId())
                        .setCreatetime(comment.getCreatetime())
                        .setUserId(actor.getId())
                        .setReplyUserId(answer.getUserId())
                        .setReadStatus(0);
                int answerRows = noticeMapper.insert(answerNotice);
                if (answerRows == 1) {
                    noticeRealtimeService.pushNoticeCreated(answerNotice.getId(), answer.getUserId());
                }
            }
            if (!Objects.equals(question.getUserId(), answer.getUserId()) && !Objects.equals(actor.getId(), question.getUserId())) {
                Notice questionNotice = new Notice()
                        .setType(Notice.COMMENT_QUESTION)
                        .setQuestionId(question.getId())
                        .setAnswerId(answer.getId())
                        .setCommentId(comment.getId())
                        .setCreatetime(comment.getCreatetime())
                        .setUserId(actor.getId())
                        .setReplyUserId(question.getUserId())
                        .setReadStatus(0);
                int questionRows = noticeMapper.insert(questionNotice);
                if (questionRows == 1) {
                    noticeRealtimeService.pushNoticeCreated(questionNotice.getId(), question.getUserId());
                }
            }
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "comment notice write");
                return;
            }
            throw e;
        }
    }
}
