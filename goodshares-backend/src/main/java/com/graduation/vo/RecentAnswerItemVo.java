package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class RecentAnswerItemVo implements Serializable {

    private Long id;
    private Integer questionId;
    private String questionTitle;
    private String snippet;
    private LocalDateTime createtime;
    private Integer likeCount;
    private Integer acceptStatus;
}
