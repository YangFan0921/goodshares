package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Accessors(chain = true)
public class ReportCreateVo implements Serializable {

    @NotBlank(message = "targetType is required")
    private String targetType;

    @NotNull(message = "targetId is required")
    private Long targetId;

    @NotBlank(message = "reason is required")
    private String reason;
}
