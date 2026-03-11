package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.ArticleMapper;
import com.graduation.model.Article;
import com.graduation.service.IArticleService;
import com.graduation.utils.SanitizeResult;
import com.graduation.vo.ArticleVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements IArticleService {

    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private SensitiveWordService sensitiveWordService;

    @Override
    public IPage<ArticleVo> getArticleFeed(Page<Article> page, Integer currentUserId) {
        return articleMapper.selectArticleFeed(page);
    }

    @Override
    @Transactional
    public ArticleVo getArticleDetail(Integer articleId, Integer currentUserId) {
        articleMapper.updateViewCount(articleId, 1);
        return articleMapper.selectArticleDetail(articleId);
    }

    @Override
    public boolean publishArticle(Article article) {
        if (article == null) {
            throw new ServiceException("文章不能为空");
        }
        SanitizeResult titleResult = sensitiveWordService.sanitizePlainText(article.getTitle());
        SanitizeResult contentResult = sensitiveWordService.sanitizeRichText(article.getContent());
        article.setTitle(titleResult.getSanitizedText());
        article.setContent(contentResult.getSanitizedText());
        if (article.getCoverImage() == null || article.getCoverImage().trim().isEmpty()) {
            article.setCoverImage("");
        }
        return this.save(article);
    }

    @Override
    public boolean deleteArticle(Integer articleId, Integer currentUserId) {
        Article article = this.getById(articleId);
        if (article == null || !article.getUserId().equals(currentUserId)) {
            return false;
        }
        Article updateArticle = new Article();
        updateArticle.setId(articleId);
        updateArticle.setStatus(1);
        return this.updateById(updateArticle);
    }

    @Override
    public IPage<ArticleVo> getArticlesByUserId(Page<Article> page, Integer userId) {
        return articleMapper.selectArticlesByUserId(page, userId);
    }
}
