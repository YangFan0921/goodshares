package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class NoticeTargetVo implements Serializable {
    private Long id;
    private String text;
}
