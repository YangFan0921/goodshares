package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class RecentQuestionItemVo implements Serializable {

    private Integer id;
    private String title;
    private Integer status;
    private LocalDateTime createtime;
}
