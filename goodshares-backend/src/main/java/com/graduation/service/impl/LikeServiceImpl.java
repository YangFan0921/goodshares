package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.graduation.mapper.AnswerLikeMapper;
import com.graduation.mapper.QuestionLikeMapper;
import com.graduation.mapper.UserCollectMapper;
import com.graduation.model.AnswerLike;
import com.graduation.model.QuestionLike;
import com.graduation.model.UserCollect;
import com.graduation.service.ILikeService;
import com.graduation.utils.SchemaSupportService;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class LikeServiceImpl implements ILikeService {

    @Resource
    private QuestionLikeMapper questionLikeMapper;
    @Resource
    private UserCollectMapper userCollectMapper;
    @Resource
    private AnswerLikeMapper answerLikeMapper;
    @Resource
    private SchemaSupportService schemaSupportService;

    @Override
    public Integer countQuestionLikes(Integer questionId) {
        if (!schemaSupportService.hasQuestionLikeTable()) {
            schemaSupportService.warnFeatureUnavailable("question_like", "question like read");
            return 0;
        }
        QueryWrapper<QuestionLike> query = new QueryWrapper<>();
        query.eq("question_id", questionId);
        try {
            return questionLikeMapper.selectCount(query);
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("question_like", "question like read");
                return 0;
            }
            throw e;
        }
    }

    @Override
    public Integer countQuestionCollections(Integer questionId) {
        QueryWrapper<UserCollect> query = new QueryWrapper<>();
        query.eq("question_id", questionId);
        return userCollectMapper.selectCount(query);
    }

    @Override
    public Boolean isQuestionLikedByUser(Integer questionId, Integer userId) {
        if (userId == null) {
            return false;
        }
        if (!schemaSupportService.hasQuestionLikeTable()) {
            schemaSupportService.warnFeatureUnavailable("question_like", "question like read");
            return false;
        }
        QueryWrapper<QuestionLike> query = new QueryWrapper<>();
        query.eq("question_id", questionId).eq("user_id", userId);
        try {
            return questionLikeMapper.selectCount(query) > 0;
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("question_like", "question like read");
                return false;
            }
            throw e;
        }
    }

    @Override
    public Boolean isQuestionCollectedByUser(Integer questionId, Integer userId) {
        if (userId == null) {
            return false;
        }
        QueryWrapper<UserCollect> query = new QueryWrapper<>();
        query.eq("question_id", questionId).eq("user_id", userId);
        return userCollectMapper.selectCount(query) > 0;
    }

    @Override
    public Boolean isAnswerLikedByUser(Long answerId, Integer userId) {
        if (userId == null) {
            return false;
        }
        if (!schemaSupportService.hasAnswerLikeTable()) {
            schemaSupportService.warnFeatureUnavailable("answer_like", "answer like read");
            return false;
        }
        QueryWrapper<AnswerLike> query = new QueryWrapper<>();
        query.eq("answer_id", answerId).eq("user_id", userId);
        try {
            return answerLikeMapper.selectCount(query) > 0;
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("answer_like", "answer like read");
                return false;
            }
            throw e;
        }
    }
}
