package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.UserCollectMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Question;
import com.graduation.model.User;
import com.graduation.model.UserCollect;
import com.graduation.service.ICollectionService;
import com.graduation.vo.CollectionItemVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class CollectionServiceImpl implements ICollectionService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private UserCollectMapper userCollectMapper;

    @Override
    public PageInfo<CollectionItemVo> getCollections(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        PageHelper.startPage(pageNum, pageSize);
        List<CollectionItemVo> items = userCollectMapper.selectCollectionItems(user.getId());
        return new PageInfo<>(items);
    }

    @Transactional
    @Override
    public Integer collectQuestion(String username, Integer questionId) {
        User user = userMapper.findUserByUsername(username);
        Question question = questionMapper.selectById(questionId);
        if (question == null || !Objects.equals(question.getDeleteStatus(), 0)) {
            throw new ServiceException("问题不存在");
        }
        QueryWrapper<UserCollect> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("question_id", questionId);
        if (userCollectMapper.selectCount(query) > 0) {
            return userCollectMapper.selectCount(query);
        }
        UserCollect userCollect = new UserCollect()
                .setUserId(user.getId())
                .setQuestionId(questionId)
                .setCreatetime(LocalDateTime.now());
        int rows = userCollectMapper.insert(userCollect);
        if (rows != 1) {
            throw new ServiceException("收藏失败");
        }
        return userCollectMapper.selectCount(new QueryWrapper<UserCollect>().eq("question_id", questionId));
    }

    @Transactional
    @Override
    public Integer uncollectQuestion(String username, Integer questionId) {
        User user = userMapper.findUserByUsername(username);
        QueryWrapper<UserCollect> query = new QueryWrapper<>();
        query.eq("user_id", user.getId()).eq("question_id", questionId);
        userCollectMapper.delete(query);
        return userCollectMapper.selectCount(new QueryWrapper<UserCollect>().eq("question_id", questionId));
    }
}
