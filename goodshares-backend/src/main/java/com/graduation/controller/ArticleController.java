package com.graduation.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.model.Article;
import com.graduation.model.User;
import com.graduation.service.IArticleService;
import com.graduation.utils.Result;
import com.graduation.utils.Constants;
import com.graduation.vo.ArticleVo;
import com.graduation.mapper.UserMapper;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Resource
    private IArticleService articleService;

    @Resource
    private UserMapper userMapper;

    @GetMapping
    public Result getArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize,
            @AuthenticationPrincipal UserDetails userDetails) {

        Integer currentUserId = null;
        if (userDetails != null) {
            User user = userMapper.findUserByUsername(userDetails.getUsername());
            currentUserId = user != null ? user.getId() : null;
        }

        Page<Article> page = new Page<>(pageNum, pageSize);
        IPage<ArticleVo> voPage = articleService.getArticleFeed(page, currentUserId);
        return Result.success(voPage);
    }

    @GetMapping("/{id}")
    public Result getArticleDetail(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Integer currentUserId = null;
        if (userDetails != null) {
            User user = userMapper.findUserByUsername(userDetails.getUsername());
            currentUserId = user != null ? user.getId() : null;
        }

        ArticleVo vo = articleService.getArticleDetail(id, currentUserId);
        if (vo == null) {
            return Result.error(Constants.CODE_500, "文章不存在或已下架");
        }
        return Result.success(vo);
    }

    @PostMapping
    public Result publishArticle(
            @RequestBody Article article,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return Result.error(Constants.CODE_500, "请先登录");
        }
        User user = userMapper.findUserByUsername(userDetails.getUsername());

        article.setUserId(user.getId());
        article.setStatus(0);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCollectCount(0);

        boolean success = articleService.publishArticle(article);
        return success ? Result.success(article) : Result.error(Constants.CODE_500, "发布失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteArticle(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return Result.error(Constants.CODE_500, "请先登录");
        }
        User user = userMapper.findUserByUsername(userDetails.getUsername());

        boolean success = articleService.deleteArticle(id, user.getId());
        return success ? Result.success("删除成功") : Result.error(Constants.CODE_500, "删除失败或无权限");
    }

    @GetMapping("/user/{userId}")
    public Result getArticlesByUser(
            @PathVariable Integer userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<Article> page = new Page<>(pageNum, pageSize);
        IPage<ArticleVo> voPage = articleService.getArticlesByUserId(page, userId);
        return Result.success(voPage);
    }
}
