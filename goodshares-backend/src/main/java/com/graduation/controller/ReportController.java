package com.graduation.controller;

import com.graduation.model.ContentReport;
import com.graduation.service.IContentReportService;
import com.graduation.utils.Result;
import com.graduation.vo.ReportCreateVo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Resource
    private IContentReportService contentReportService;

    @PostMapping
    public Result createReport(@AuthenticationPrincipal UserDetails user,
            @Validated @RequestBody ReportCreateVo vo,
            BindingResult result) {
        if (result.hasErrors()) {
            return Result.error("400", result.getFieldError().getDefaultMessage());
        }
        ContentReport report = contentReportService.createReport(user.getUsername(), vo);
        return Result.success(report);
    }
}
