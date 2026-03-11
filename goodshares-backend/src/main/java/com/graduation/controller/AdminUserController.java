package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.service.IAdminService;
import com.graduation.utils.Result;
import com.graduation.vo.AdminUserItemVo;
import com.graduation.vo.AdminUserRoleUpdateVo;
import com.graduation.vo.AdminUserStateUpdateVo;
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
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Resource
    private IAdminService adminService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listUsers(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(required = false) Integer locked,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<AdminUserItemVo> users = adminService.listUsers(keyword, role, enabled, locked, pageNum, pageSize);
        return Result.success(users);
    }

    @PostMapping("/{id}/state")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateState(@PathVariable Integer id,
            @Validated @RequestBody AdminUserStateUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateUserState(id, vo, user.getUsername());
        return Result.success("ok");
    }

    @PostMapping("/{id}/role")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result updateRole(@PathVariable Integer id,
            @Validated @RequestBody AdminUserRoleUpdateVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        adminService.updateUserRole(id, vo, user.getUsername());
        return Result.success("ok");
    }
}
