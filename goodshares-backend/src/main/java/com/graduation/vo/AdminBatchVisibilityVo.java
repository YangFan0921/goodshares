package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class AdminBatchVisibilityVo implements Serializable {

    @NotEmpty(message = "ids is required")
    private List<Integer> ids;

    @NotNull(message = "visible is required")
    private Boolean visible;

    private String note;
}
