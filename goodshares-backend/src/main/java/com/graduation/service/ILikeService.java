package com.graduation.service;

public interface ILikeService {

    Integer countQuestionLikes(Integer questionId);

    Integer countQuestionCollections(Integer questionId);

    Boolean isQuestionLikedByUser(Integer questionId, Integer userId);

    Boolean isQuestionCollectedByUser(Integer questionId, Integer userId);

    Boolean isAnswerLikedByUser(Long answerId, Integer userId);
}
