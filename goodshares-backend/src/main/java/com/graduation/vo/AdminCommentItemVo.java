package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminCommentItemVo implements Serializable {

    private Long id;
    private String content;
    private Integer userId;
    private String userNickName;
    private Long answerId;
    private Integer questionId;
    private String questionTitle;
    private Integer visibleStatus;
    private LocalDateTime createtime;
}
