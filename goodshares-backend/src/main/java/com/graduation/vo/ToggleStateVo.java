package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class ToggleStateVo implements Serializable {
    private Boolean active;
    private Integer count;
}
