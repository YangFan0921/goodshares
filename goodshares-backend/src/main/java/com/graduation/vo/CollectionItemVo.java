package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class CollectionItemVo implements Serializable {
    private Integer questionId;
    private String title;
    private Integer status;
    private Integer userId;
    private String userNickName;
    private LocalDateTime questionCreatetime;
    private LocalDateTime collectCreatetime;
}
