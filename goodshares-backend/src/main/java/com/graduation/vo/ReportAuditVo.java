package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Accessors(chain = true)
public class ReportAuditVo implements Serializable {

    @NotBlank(message = "status is required")
    private String status;

    private Boolean lockUser = false;

    private String auditNote;
}
