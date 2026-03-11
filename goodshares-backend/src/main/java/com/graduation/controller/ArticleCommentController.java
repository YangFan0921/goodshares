package com.graduation.controller;

import com.graduation.model.ArticleComment;
import com.graduation.service.IArticleCommentService;
import com.graduation.utils.Constants;
import com.graduation.utils.Result;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleCommentController {

    @Resource
    private IArticleCommentService articleCommentService;

    @GetMapping("/{articleId}/comments")
    public Result getComments(@PathVariable Integer articleId) {
        List<ArticleComment> comments = articleCommentService.getComments(articleId);
        return Result.success(comments);
    }

    @PostMapping("/{articleId}/comments")
    public Result addComment(
            @PathVariable Integer articleId,
            @RequestParam String content,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return Result.error(Constants.CODE_500, "请先登录");
        }

        ArticleComment comment = articleCommentService.addComment(articleId, content, userDetails.getUsername());
        return Result.success(comment);
    }
}
