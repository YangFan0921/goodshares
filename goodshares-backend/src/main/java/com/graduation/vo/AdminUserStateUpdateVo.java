package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AdminUserStateUpdateVo implements Serializable {

    @NotNull(message = "enabled is required")
    private Boolean enabled;

    @NotNull(message = "locked is required")
    private Boolean locked;

    private String note;
}
