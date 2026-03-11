package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AdminVisibilityUpdateVo implements Serializable {

    @NotNull(message = "visible is required")
    private Boolean visible;

    private String note;
}
