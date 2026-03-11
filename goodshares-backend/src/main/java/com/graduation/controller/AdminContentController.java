package com.graduation.controller;

import com.graduation.service.IAdminService;
import com.graduation.utils.Result;
import com.graduation.vo.AdminVisibilityUpdateVo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/admin")
public class AdminContentController {

    @Resource
    private IAdminService adminService;

    @GetMapping("/questions")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listQuestions(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ownerKeyword,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.listQuestions(keyword, ownerKeyword, visibility, pageNum, pageSize));
    }

    @GetMapping("/answers")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listAnswers(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ownerKeyword,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.listAnswers(keyword, ownerKeyword, visibility, pageNum, pageSize));
    }

    @GetMapping("/comments")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listComments(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ownerKeyword,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.listComments(keyword, ownerKeyword, visibility, pageNum, pageSize));
    }

    @GetMapping("/articles")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listArticles(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ownerKeyword,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.listArticles(keyword, ownerKeyword, visibility, pageNum, pageSize));
    }

    @GetMapping("/article-comments")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listArticleComments(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ownerKeyword,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.listArticleComments(keyword, ownerKeyword, visibility, pageNum, pageSize));
    }

    @PostMapping("/questions/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateQuestionVisibility(@PathVariable Integer id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateQuestionVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/answers/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateAnswerVisibility(@PathVariable Long id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateAnswerVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/comments/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateCommentVisibility(@PathVariable Long id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateCommentVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/articles/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateArticleVisibility(@PathVariable Integer id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateArticleVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/article-comments/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateArticleCommentVisibility(@PathVariable Integer id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateArticleCommentVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }
}
