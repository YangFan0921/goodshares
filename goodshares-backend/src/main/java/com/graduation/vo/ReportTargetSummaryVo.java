package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class ReportTargetSummaryVo implements Serializable {
    private String targetType;
    private Long targetId;
    private Integer ownerId;
    private String ownerNickname;
    private String text;
}
