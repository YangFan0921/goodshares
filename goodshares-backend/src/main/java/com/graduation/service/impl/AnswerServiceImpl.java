package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.AnswerLikeMapper;
import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.NoticeMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Answer;
import com.graduation.model.AnswerLike;
import com.graduation.model.Notice;
import com.graduation.model.Question;
import com.graduation.model.User;
import com.graduation.service.IAnswerService;
import com.graduation.service.ILikeService;
import com.graduation.utils.SanitizeResult;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.AnswerVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class AnswerServiceImpl extends ServiceImpl<AnswerMapper, Answer> implements IAnswerService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private AnswerLikeMapper answerLikeMapper;
    @Resource
    private ILikeService likeService;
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
    public Answer saveAnswer(AnswerVo answerVo, String username) {
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(answerVo.getQuestionId());
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        SanitizeResult contentResult = sensitiveWordService.sanitizeRichText(answerVo.getContent());
        Answer answer = new Answer()
                .setContent(contentResult.getSanitizedText())
                .setUserNickName(user.getNickname())
                .setQuestId(answerVo.getQuestionId())
                .setCreatetime(LocalDateTime.now())
                .setUserId(user.getId())
                .setLikeCount(0)
                .setAcceptStatus(0)
                .setVisibleStatus(1);
        int rows = answerMapper.insert(answer);
        if (rows != 1) {
            throw new ServiceException("Failed to create answer");
        }
        questionMapper.updateStatus(Question.SOLVING, answerVo.getQuestionId());
        if (!Objects.equals(question.getUserId(), user.getId())) {
            insertStructuredAnswerNotice(question, answer, user);
        }
        answer.setLikedByCurrentUser(false);
        hotQuestionCacheService.refreshQuestion(answerVo.getQuestionId());
        return answer;
    }

    @Override
    public List<Answer> getAnswersByQuestionId(Long questionId, String username) {
        User user = userMapper.findUserByUsername(username);
        List<Answer> answers = answerMapper.findAnswersWithCommentsByQuestionId(questionId);
        Question question = questionMapper.selectById(questionId);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("Question not found");
        }
        question.setPageViews((question.getPageViews() == null ? 0 : question.getPageViews()) + 1);
        int rows = questionMapper.updateById(question);
        if (rows != 1) {
            throw new ServiceException("Failed to update page views");
        }
        for (Answer answer : answers) {
            answer.setLikedByCurrentUser(likeService.isAnswerLikedByUser(answer.getId(), user.getId()));
        }
        hotQuestionCacheService.refreshQuestion(question.getId());
        return answers;
    }

    @Transactional
    @Override
    public int accept(Long answerId, String username) {
        User user = userMapper.findUserByUsername(username);
        Answer answer = answerMapper.selectById(answerId);
        Question question = answer == null ? null : questionMapper.selectById(answer.getQuestId());
        if (answer == null || !Objects.equals(answer.getVisibleStatus(), 1) || answer.getAcceptStatus() == 1
                || question == null || question.getDeleteStatus() != 0) {
            return 0;
        }
        if (!Objects.equals(user.getId(), question.getUserId())) {
            return 2;
        }
        int rows = answerMapper.updateAcceptStatus(1, answerId);
        if (rows != 1) {
            throw new ServiceException("Failed to accept answer");
        }
        rows = questionMapper.updateStatus(Question.SOLVED, answer.getQuestId());
        if (rows != 1) {
            throw new ServiceException("Failed to update question status");
        }
        hotQuestionCacheService.refreshQuestion(answer.getQuestId());
        return 1;
    }

    @Transactional
    @Override
    public Integer likeAnswer(String username, Long answerId) {
        ensureAnswerLikeWritable();
        User user = userMapper.findUserByUsername(username);
        Answer answer = answerMapper.selectById(answerId);
        if (answer == null || !Objects.equals(answer.getVisibleStatus(), 1)) {
            throw new ServiceException("Answer not found");
        }
        QueryWrapper<AnswerLike> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("answer_id", answerId);
        try {
            boolean created = false;
            if (answerLikeMapper.selectCount(query) == 0) {
                AnswerLike answerLike = new AnswerLike()
                        .setUserId(user.getId())
                        .setAnswerId(answerId)
                        .setCreatetime(LocalDateTime.now());
                int rows = answerLikeMapper.insert(answerLike);
                if (rows != 1) {
                    throw new ServiceException("Failed to like answer");
                }
                answerMapper.updateLikeCount(answerId, 1);
                created = true;
            }
            if (created) {
                createAnswerLikeNotice(answer, user);
                hotQuestionCacheService.refreshQuestion(answer.getQuestId());
            }
        } catch (BadSqlGrammarException e) {
            handleMissingAnswerLikeSchema(e);
        }
        Answer latest = answerMapper.selectById(answerId);
        return latest == null || latest.getLikeCount() == null ? 0 : latest.getLikeCount();
    }

    @Transactional
    @Override
    public Integer unlikeAnswer(String username, Long answerId) {
        ensureAnswerLikeWritable();
        User user = userMapper.findUserByUsername(username);
        Answer answer = answerMapper.selectById(answerId);
        if (answer == null || !Objects.equals(answer.getVisibleStatus(), 1)) {
            throw new ServiceException("Answer not found");
        }
        QueryWrapper<AnswerLike> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("answer_id", answerId);
        try {
            if (answerLikeMapper.delete(query) > 0) {
                answerMapper.updateLikeCount(answerId, -1);
                if (answer != null) {
                    hotQuestionCacheService.refreshQuestion(answer.getQuestId());
                }
            }
        } catch (BadSqlGrammarException e) {
            handleMissingAnswerLikeSchema(e);
        }
        Answer latest = answerMapper.selectById(answerId);
        return latest == null || latest.getLikeCount() == null ? 0 : latest.getLikeCount();
    }

    private void insertStructuredAnswerNotice(Question question, Answer answer, User actor) {
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "answer notice write");
            return;
        }
        try {
            Notice notice = new Notice()
                    .setType(Notice.ANSWER_QUESTION)
                    .setQuestionId(question.getId())
                    .setAnswerId(answer.getId())
                    .setCreatetime(answer.getCreatetime())
                    .setUserId(actor.getId())
                    .setReplyUserId(question.getUserId())
                    .setReadStatus(0);
            int rows = noticeMapper.insert(notice);
            if (rows == 1) {
                noticeRealtimeService.pushNoticeCreated(notice.getId(), question.getUserId());
            }
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "answer notice write");
                return;
            }
            throw e;
        }
    }

    private void createAnswerLikeNotice(Answer answer, User actor) {
        if (answer == null || Objects.equals(answer.getUserId(), actor.getId())) {
            return;
        }
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "answer like notice write");
            return;
        }
        try {
            Notice notice = new Notice()
                    .setType(Notice.ANSWER_LIKE)
                    .setQuestionId(answer.getQuestId())
                    .setAnswerId(answer.getId())
                    .setCreatetime(LocalDateTime.now())
                    .setUserId(actor.getId())
                    .setReplyUserId(answer.getUserId())
                    .setReadStatus(0);
            int rows = noticeMapper.insert(notice);
            if (rows == 1) {
                noticeRealtimeService.pushNoticeCreated(notice.getId(), answer.getUserId());
            }
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "answer like notice write");
                return;
            }
            throw e;
        }
    }

    private void ensureAnswerLikeWritable() {
        if (!schemaSupportService.hasAnswerLikeTable()) {
            schemaSupportService.warnFeatureUnavailable("answer_like", "answer like write");
            throw new ServiceException("当前数据库未完成回答点赞功能初始化");
        }
    }

    private void handleMissingAnswerLikeSchema(BadSqlGrammarException e) {
        if (schemaSupportService.isMissingSchemaException(e)) {
            schemaSupportService.warnFeatureUnavailable("answer_like", "answer like write");
            throw new ServiceException("当前数据库未完成回答点赞功能初始化");
        }
        throw e;
    }
}
