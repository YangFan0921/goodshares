package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.graduation.model.ContentReport;
import com.graduation.vo.ReportAuditVo;
import com.graduation.vo.ReportCreateVo;
import com.graduation.vo.ReportItemVo;

public interface IContentReportService extends IService<ContentReport> {

    ContentReport createReport(String username, ReportCreateVo vo);

    PageInfo<ReportItemVo> listReports(String status, String targetType, Integer pageNum, Integer pageSize);

    void auditReport(Long reportId, ReportAuditVo vo, String adminUsername);
}
