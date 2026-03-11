package com.graduation.controller;

import com.graduation.service.IAdminService;
import com.graduation.utils.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/admin/overview")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
public class AdminOverviewController {

    @Resource
    private IAdminService adminService;

    @GetMapping
    public Result getOverview() {
        return Result.success(adminService.getOverview());
    }
}
