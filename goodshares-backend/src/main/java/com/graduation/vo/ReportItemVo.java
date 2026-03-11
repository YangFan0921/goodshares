package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class ReportItemVo implements Serializable {
    private Long id;
    private Integer reporterId;
    private String reporterNickname;
    private String targetType;
    private Long targetId;
    private Integer targetOwnerId;
    private String targetOwnerNickname;
    private String reason;
    private String status;
    private String auditNote;
    private Integer auditedBy;
    private String auditedByNickname;
    private LocalDateTime auditedAt;
    private LocalDateTime createtime;
    private ReportTargetSummaryVo targetSummary;
}
