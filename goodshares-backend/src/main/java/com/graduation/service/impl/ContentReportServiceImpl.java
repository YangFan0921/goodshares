package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.ContentReportMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.ContentReport;
import com.graduation.model.User;
import com.graduation.service.IContentReportService;
import com.graduation.vo.ReportAuditVo;
import com.graduation.vo.ReportCreateVo;
import com.graduation.vo.ReportItemVo;
import com.graduation.vo.ReportTargetSummaryVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContentReportServiceImpl extends ServiceImpl<ContentReportMapper, ContentReport> implements IContentReportService {

    @Resource
    private ContentReportMapper contentReportMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ReportTargetResolver reportTargetResolver;

    @Override
    public ContentReport createReport(String username, ReportCreateVo vo) {
        User reporter = requireUser(username);
        String targetType = normalizeTargetType(vo.getTargetType());
        ReportTargetSummaryVo target = reportTargetResolver.resolveRequired(targetType, vo.getTargetId());
        if (reporter.getId().equals(target.getOwnerId())) {
            throw new ServiceException("不能举报自己的内容");
        }
        QueryWrapper<ContentReport> duplicateQuery = new QueryWrapper<>();
        duplicateQuery.eq("reporter_id", reporter.getId())
                .eq("target_type", targetType)
                .eq("target_id", vo.getTargetId());
        if (contentReportMapper.selectCount(duplicateQuery) > 0) {
            throw new ServiceException("你已经举报过该内容");
        }
        ContentReport report = new ContentReport()
                .setReporterId(reporter.getId())
                .setTargetType(targetType)
                .setTargetId(vo.getTargetId())
                .setTargetOwnerId(target.getOwnerId())
                .setReason(vo.getReason().trim())
                .setStatus(ContentReport.STATUS_PENDING)
                .setCreatetime(LocalDateTime.now());
        int rows = contentReportMapper.insert(report);
        if (rows != 1) {
            throw new ServiceException("举报提交失败");
        }
        return report;
    }

    @Override
    public PageInfo<ReportItemVo> listReports(String status, String targetType, Integer pageNum, Integer pageSize) {
        QueryWrapper<ContentReport> query = new QueryWrapper<>();
        if (StringUtils.hasText(status)) {
            query.eq("status", status.trim().toUpperCase());
        }
        if (StringUtils.hasText(targetType)) {
            query.eq("target_type", targetType.trim().toUpperCase());
        }
        query.orderByDesc("createtime");
        PageHelper.startPage(pageNum, pageSize);
        List<ContentReport> reports = contentReportMapper.selectList(query);
        PageInfo<ContentReport> raw = new PageInfo<>(reports);
        List<ReportItemVo> items = reports.stream().map(this::toItem).collect(Collectors.toList());
        PageInfo<ReportItemVo> result = new PageInfo<>();
        BeanUtils.copyProperties(raw, result, "list");
        result.setList(items);
        return result;
    }

    @Override
    public void auditReport(Long reportId, ReportAuditVo vo, String adminUsername) {
        ContentReport report = contentReportMapper.selectById(reportId);
        if (report == null) {
            throw new ServiceException("举报记录不存在");
        }
        if (!ContentReport.STATUS_PENDING.equals(report.getStatus())) {
            throw new ServiceException("该举报已审核");
        }
        String status = vo.getStatus() == null ? "" : vo.getStatus().trim().toUpperCase();
        if (!ContentReport.STATUS_APPROVED.equals(status) && !ContentReport.STATUS_REJECTED.equals(status)) {
            throw new ServiceException("审核状态不合法");
        }
        User admin = requireUser(adminUsername);
        report.setStatus(status)
                .setAuditNote(vo.getAuditNote())
                .setAuditedBy(admin.getId())
                .setAuditedAt(LocalDateTime.now());
        int rows = contentReportMapper.updateById(report);
        if (rows != 1) {
            throw new ServiceException("审核失败");
        }
        if (ContentReport.STATUS_APPROVED.equals(status) && Boolean.TRUE.equals(vo.getLockUser())) {
            User owner = userMapper.selectById(report.getTargetOwnerId());
            if (owner != null && owner.getLocked() != 1) {
                owner.setLocked(1);
                userMapper.updateById(owner);
            }
        }
    }

    private ReportItemVo toItem(ContentReport report) {
        User reporter = userMapper.selectById(report.getReporterId());
        User owner = userMapper.selectById(report.getTargetOwnerId());
        User auditor = report.getAuditedBy() == null ? null : userMapper.selectById(report.getAuditedBy());
        ReportTargetSummaryVo targetSummary = reportTargetResolver.resolveNullable(report.getTargetType(), report.getTargetId());
        if (targetSummary == null) {
            targetSummary = new ReportTargetSummaryVo()
                    .setTargetType(report.getTargetType())
                    .setTargetId(report.getTargetId())
                    .setOwnerId(report.getTargetOwnerId())
                    .setOwnerNickname(owner == null ? "" : owner.getNickname())
                    .setText("目标内容已删除");
        }
        return new ReportItemVo()
                .setId(report.getId())
                .setReporterId(report.getReporterId())
                .setReporterNickname(reporter == null ? "" : reporter.getNickname())
                .setTargetType(report.getTargetType())
                .setTargetId(report.getTargetId())
                .setTargetOwnerId(report.getTargetOwnerId())
                .setTargetOwnerNickname(owner == null ? "" : owner.getNickname())
                .setReason(report.getReason())
                .setStatus(report.getStatus())
                .setAuditNote(report.getAuditNote())
                .setAuditedBy(report.getAuditedBy())
                .setAuditedByNickname(auditor == null ? "" : auditor.getNickname())
                .setAuditedAt(report.getAuditedAt())
                .setCreatetime(report.getCreatetime())
                .setTargetSummary(targetSummary);
    }

    private String normalizeTargetType(String targetType) {
        return targetType == null ? "" : targetType.trim().toUpperCase();
    }

    private User requireUser(String username) {
        User user = userMapper.findUserByUsername(username);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return user;
    }
}
