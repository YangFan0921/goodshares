package com.graduation.vo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
public class AdminBatchReadVo implements Serializable {

    @NotEmpty(message = "ids is required")
    private List<Integer> ids;
}
