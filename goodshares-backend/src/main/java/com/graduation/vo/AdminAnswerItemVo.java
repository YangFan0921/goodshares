package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminAnswerItemVo implements Serializable {

    private Long id;
    private String content;
    private Integer userId;
    private String userNickName;
    private Integer questId;
    private String questionTitle;
    private Integer acceptStatus;
    private Integer visibleStatus;
    private Integer likeCount;
    private LocalDateTime createtime;
}
