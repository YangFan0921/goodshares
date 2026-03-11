package com.graduation.service;

import com.github.pagehelper.PageInfo;
import com.graduation.vo.AdminAnswerItemVo;
import com.graduation.vo.AdminArticleCommentItemVo;
import com.graduation.vo.AdminArticleItemVo;
import com.graduation.vo.AdminCommentItemVo;
import com.graduation.vo.AdminOverviewVo;
import com.graduation.vo.AdminQuestionItemVo;
import com.graduation.vo.AdminUserItemVo;
import com.graduation.vo.AdminUserRoleUpdateVo;
import com.graduation.vo.AdminUserStateUpdateVo;
import com.graduation.vo.AdminVisibilityUpdateVo;

public interface IAdminService {

    AdminOverviewVo getOverview();

    PageInfo<AdminUserItemVo> listUsers(String keyword, String role, Integer enabled, Integer locked, Integer pageNum, Integer pageSize);

    void updateUserState(Integer userId, AdminUserStateUpdateVo vo, String operatorUsername);

    void updateUserRole(Integer userId, AdminUserRoleUpdateVo vo, String operatorUsername);

    PageInfo<AdminQuestionItemVo> listQuestions(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize);

    PageInfo<AdminAnswerItemVo> listAnswers(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize);

    PageInfo<AdminCommentItemVo> listComments(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize);

    PageInfo<AdminArticleItemVo> listArticles(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize);

    PageInfo<AdminArticleCommentItemVo> listArticleComments(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize);

    void updateQuestionVisibility(Integer questionId, AdminVisibilityUpdateVo vo, String operatorUsername);

    void updateAnswerVisibility(Long answerId, AdminVisibilityUpdateVo vo, String operatorUsername);

    void updateCommentVisibility(Long commentId, AdminVisibilityUpdateVo vo, String operatorUsername);

    void updateArticleVisibility(Integer articleId, AdminVisibilityUpdateVo vo, String operatorUsername);

    void updateArticleCommentVisibility(Integer commentId, AdminVisibilityUpdateVo vo, String operatorUsername);
}
