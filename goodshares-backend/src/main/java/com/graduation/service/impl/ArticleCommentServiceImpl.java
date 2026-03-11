package com.graduation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.ArticleCommentMapper;
import com.graduation.mapper.ArticleMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Article;
import com.graduation.model.ArticleComment;
import com.graduation.model.User;
import com.graduation.service.IArticleCommentService;
import com.graduation.utils.SanitizeResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleCommentServiceImpl extends ServiceImpl<ArticleCommentMapper, ArticleComment> implements IArticleCommentService {

    @Resource
    private ArticleCommentMapper articleCommentMapper;
    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private SensitiveWordService sensitiveWordService;

    @Override
    public List<ArticleComment> getComments(Integer articleId) {
        return articleCommentMapper.selectCommentsByArticleId(articleId);
    }

    @Override
    public ArticleComment addComment(Integer articleId, String content, String username) {
        Article article = articleMapper.selectById(articleId);
        if (article == null || !Integer.valueOf(0).equals(article.getStatus())) {
            throw new ServiceException("文章不存在");
        }
        User user = userMapper.findUserByUsername(username);
        SanitizeResult contentResult = sensitiveWordService.sanitizePlainText(content);
        ArticleComment comment = new ArticleComment()
                .setArticleId(articleId)
                .setUserId(user.getId())
                .setUserNickName(user.getNickname())
                .setContent(contentResult.getSanitizedText())
                .setLikeCount(0)
                .setCreatetime(LocalDateTime.now())
                .setVisibleStatus(1);
        int rows = articleCommentMapper.insert(comment);
        if (rows != 1) {
            throw new ServiceException("文章评论发布失败");
        }
        comment.setUserAvatarUrl(user.getAvatarUrl());
        return comment;
    }
}
