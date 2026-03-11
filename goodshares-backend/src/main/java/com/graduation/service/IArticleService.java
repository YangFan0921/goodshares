package com.graduation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.model.Article;
import com.graduation.vo.ArticleVo;

public interface IArticleService extends IService<Article> {

    IPage<ArticleVo> getArticleFeed(Page<Article> page, Integer currentUserId);

    ArticleVo getArticleDetail(Integer articleId, Integer currentUserId);

    boolean publishArticle(Article article);

    boolean deleteArticle(Integer articleId, Integer currentUserId);

    IPage<ArticleVo> getArticlesByUserId(Page<Article> page, Integer userId);
}
