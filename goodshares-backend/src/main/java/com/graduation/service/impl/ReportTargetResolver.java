package com.graduation.service.impl;

import com.graduation.exception.ServiceException;
import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.ArticleCommentMapper;
import com.graduation.mapper.ArticleMapper;
import com.graduation.mapper.CommentMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Answer;
import com.graduation.model.Article;
import com.graduation.model.ArticleComment;
import com.graduation.model.Comment;
import com.graduation.model.ContentReport;
import com.graduation.model.Question;
import com.graduation.model.User;
import com.graduation.vo.ReportTargetSummaryVo;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class ReportTargetResolver {

    private static final Set<String> SUPPORTED_TYPES = new HashSet<>(Arrays.asList(
            ContentReport.TARGET_QUESTION,
            ContentReport.TARGET_ANSWER,
            ContentReport.TARGET_COMMENT,
            ContentReport.TARGET_ARTICLE,
            ContentReport.TARGET_ARTICLE_COMMENT));

    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private ArticleCommentMapper articleCommentMapper;
    @Resource
    private UserMapper userMapper;

    public ReportTargetSummaryVo resolveRequired(String targetType, Long targetId) {
        if (!SUPPORTED_TYPES.contains(targetType)) {
            throw new ServiceException("不支持的举报类型");
        }
        ReportTargetSummaryVo summary = resolveNullable(targetType, targetId);
        if (summary == null) {
            throw new ServiceException("举报目标不存在");
        }
        return summary;
    }

    public ReportTargetSummaryVo resolveNullable(String targetType, Long targetId) {
        if (targetType == null || targetId == null) {
            return null;
        }
        switch (targetType) {
            case ContentReport.TARGET_QUESTION:
                return resolveQuestion(targetId.intValue());
            case ContentReport.TARGET_ANSWER:
                return resolveAnswer(targetId);
            case ContentReport.TARGET_COMMENT:
                return resolveComment(targetId);
            case ContentReport.TARGET_ARTICLE:
                return resolveArticle(targetId.intValue());
            case ContentReport.TARGET_ARTICLE_COMMENT:
                return resolveArticleComment(targetId.intValue());
            default:
                return null;
        }
    }

    private ReportTargetSummaryVo resolveQuestion(Integer targetId) {
        Question question = questionMapper.selectById(targetId);
        if (question == null || !Integer.valueOf(0).equals(question.getDeleteStatus())) {
            return null;
        }
        return baseSummary(ContentReport.TARGET_QUESTION, Long.valueOf(targetId), question.getUserId(),
                truncate(question.getTitle(), 80));
    }

    private ReportTargetSummaryVo resolveAnswer(Long targetId) {
        Answer answer = answerMapper.selectById(targetId);
        if (answer == null) {
            return null;
        }
        return baseSummary(ContentReport.TARGET_ANSWER, targetId, answer.getUserId(), truncate(answer.getContent(), 80));
    }

    private ReportTargetSummaryVo resolveComment(Long targetId) {
        Comment comment = commentMapper.selectById(targetId);
        if (comment == null) {
            return null;
        }
        return baseSummary(ContentReport.TARGET_COMMENT, targetId, comment.getUserId(), truncate(comment.getContent(), 80));
    }

    private ReportTargetSummaryVo resolveArticle(Integer targetId) {
        Article article = articleMapper.selectById(targetId);
        if (article == null || !Integer.valueOf(0).equals(article.getStatus())) {
            return null;
        }
        return baseSummary(ContentReport.TARGET_ARTICLE, Long.valueOf(targetId), article.getUserId(),
                truncate(article.getTitle(), 80));
    }

    private ReportTargetSummaryVo resolveArticleComment(Integer targetId) {
        ArticleComment comment = articleCommentMapper.selectById(targetId);
        if (comment == null) {
            return null;
        }
        return baseSummary(ContentReport.TARGET_ARTICLE_COMMENT, Long.valueOf(targetId), comment.getUserId(),
                truncate(comment.getContent(), 80));
    }

    private ReportTargetSummaryVo baseSummary(String targetType, Long targetId, Integer ownerId, String text) {
        User owner = ownerId == null ? null : userMapper.selectById(ownerId);
        return new ReportTargetSummaryVo()
                .setTargetType(targetType)
                .setTargetId(targetId)
                .setOwnerId(ownerId)
                .setOwnerNickname(owner == null ? "" : owner.getNickname())
                .setText(stripHtml(text));
    }

    private String stripHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String truncate(String text, int maxLength) {
        String plain = stripHtml(text);
        if (plain.length() <= maxLength) {
            return plain;
        }
        return plain.substring(0, maxLength) + "...";
    }
}
