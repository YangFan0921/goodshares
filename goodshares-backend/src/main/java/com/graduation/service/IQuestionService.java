package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.graduation.model.Question;
import com.graduation.vo.HotQuestionVo;
import com.graduation.vo.QuestionVo;

import java.util.List;

public interface IQuestionService extends IService<Question> {

    PageInfo<Question> getMyQuestions(String username, Integer pageNum, Integer pageSize);

    PageInfo<Question> getClassroomQuestions(String username, Integer pageNum, Integer pageSize);

    void saveQuestion(QuestionVo questionVo, String username);

    void updateQuestion(String username, Integer questionId, QuestionVo questionVo);

    Integer countQuestionsByUserId(Integer userId);

    Integer collectQuestionsByUserId(Integer userId);

    PageInfo<Question> getTeacherQuestions(String username, Integer pageNum, Integer pageSize);

    Question getQuestionById(String username, Integer id);

    List<HotQuestionVo> getHotQuestion(String username);

    int deleteQuestionById(String username, Integer id);

    Integer likeQuestion(String username, Integer questionId);

    Integer unlikeQuestion(String username, Integer questionId);

    PageInfo<Question> getRecommendedQuestions(Integer pageNum, Integer pageSize);

    PageInfo<Question> getFilteredQuestions(String statuses, String keyword, String tags, Integer pageNum,
            Integer pageSize);

    PageInfo<Question> getFollowingQuestions(String username, Integer pageNum, Integer pageSize);

    com.graduation.vo.DashboardDataVo getDashboardData();
}
