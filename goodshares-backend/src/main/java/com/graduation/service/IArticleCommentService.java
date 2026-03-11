package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.model.ArticleComment;

import java.util.List;

public interface IArticleCommentService extends IService<ArticleComment> {

    List<ArticleComment> getComments(Integer articleId);

    ArticleComment addComment(Integer articleId, String content, String username);
}
