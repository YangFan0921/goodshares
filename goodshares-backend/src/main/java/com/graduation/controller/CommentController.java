package com.graduation.controller;

import com.graduation.exception.ServiceException;
import com.graduation.model.Comment;
import com.graduation.service.ICommentService;
import com.graduation.vo.CommentVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Slf4j
@RequestMapping("/api/comments")
public class CommentController {

    @Resource
    private ICommentService commentService;

    @PostMapping("")
    public Comment postComment(@Validated CommentVo commentVo,
                               BindingResult result,
                               @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            throw new ServiceException(result.getFieldError().getDefaultMessage());
        }
        return commentService.saveComment(commentVo, user.getUsername());
    }

    @DeleteMapping("/{id}/delete")
    public String remove(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        boolean deleted = commentService.removeCommentById(id, user.getUsername());
        return deleted ? "删除成功" : "要删除的评论不存在";
    }

    @PostMapping("/{id}/update")
    public Comment updateComment(@PathVariable Long id,
                                 @Validated CommentVo commentVo,
                                 @AuthenticationPrincipal UserDetails user,
                                 BindingResult result) {
        if (result.hasErrors()) {
            throw new ServiceException(result.getFieldError().getDefaultMessage());
        }
        return commentService.updateComment(id, commentVo, user.getUsername());
    }
}
