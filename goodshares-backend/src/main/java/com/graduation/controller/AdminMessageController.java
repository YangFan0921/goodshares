package com.graduation.controller;

import com.graduation.service.IAdminMessageService;
import com.graduation.utils.Result;
import com.graduation.vo.AdminBatchReadVo;
import com.graduation.vo.AdminBatchVisibilityVo;
import com.graduation.vo.AdminConversationClearVo;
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
@RequestMapping("/api/admin/messages")
public class AdminMessageController {

    @Resource
    private IAdminMessageService adminMessageService;

    @GetMapping("/private")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listPrivateMessages(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String senderKeyword,
            @RequestParam(required = false) String receiverKeyword,
            @RequestParam(defaultValue = "ALL") String readStatus,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminMessageService.listPrivateMessages(
                keyword, senderKeyword, receiverKeyword, readStatus, visibility, pageNum, pageSize));
    }

    @PostMapping("/private/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updatePrivateMessageVisibility(@PathVariable Integer id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.updatePrivateMessageVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/private/batch-visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result batchUpdatePrivateMessageVisibility(@Validated @RequestBody AdminBatchVisibilityVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.batchUpdatePrivateMessageVisibility(vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/private/conversation/clear")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result clearConversation(@Validated @RequestBody AdminConversationClearVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.clearConversation(vo, user.getUsername());
        return Result.success("ok");
    }

    @GetMapping("/notices")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listNotices(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String actorKeyword,
            @RequestParam(required = false) String receiverKeyword,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "ALL") String readStatus,
            @RequestParam(defaultValue = "ALL") String visibility,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(adminMessageService.listNotices(
                keyword, actorKeyword, receiverKeyword, type, readStatus, visibility, pageNum, pageSize));
    }

    @PostMapping("/notices/{id}/visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateNoticeVisibility(@PathVariable Integer id,
            @Validated @RequestBody AdminVisibilityUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.updateNoticeVisibility(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/notices/batch-visibility")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result batchUpdateNoticeVisibility(@Validated @RequestBody AdminBatchVisibilityVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.batchUpdateNoticeVisibility(vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/notices/batch-read")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result batchMarkNoticesRead(@Validated @RequestBody AdminBatchReadVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminMessageService.batchMarkNoticesRead(vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/notices/user/{userId}/clear")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result clearUserNotices(@PathVariable Integer userId,
            @RequestBody(required = false) AdminVisibilityUpdateVo vo,
            @AuthenticationPrincipal UserDetails user) {
        adminMessageService.clearUserNotices(userId, vo == null ? null : vo.getNote(), user.getUsername());
        return Result.success("ok");
    }
}
