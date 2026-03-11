package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.service.IContentReportService;
import com.graduation.utils.Result;
import com.graduation.vo.ReportAuditVo;
import com.graduation.vo.ReportItemVo;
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
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    @Resource
    private IContentReportService contentReportService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_TEACHER')")
    public Result listReports(@RequestParam(required = false) String status,
            @RequestParam(required = false) String targetType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ReportItemVo> pageInfo = contentReportService.listReports(status, targetType, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Result auditReport(@PathVariable Long id,
            @Validated @RequestBody ReportAuditVo vo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        contentReportService.auditReport(id, vo, user.getUsername());
        return Result.success("ok");
    }
}
