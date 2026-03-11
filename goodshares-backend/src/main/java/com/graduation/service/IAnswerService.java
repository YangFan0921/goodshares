package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.model.Answer;
import com.graduation.vo.AnswerVo;

import java.util.List;

public interface IAnswerService extends IService<Answer> {

    Answer saveAnswer(AnswerVo answerVo, String username);

    List<Answer> getAnswersByQuestionId(Long questionId, String username);

    int accept(Long answerId, String username);

    Integer likeAnswer(String username, Long answerId);

    Integer unlikeAnswer(String username, Long answerId);
}
