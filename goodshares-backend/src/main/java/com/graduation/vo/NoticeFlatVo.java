package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class NoticeFlatVo implements Serializable {
    private Integer id;
    private Integer type;
    private Integer readStatus;
    private LocalDateTime createtime;
    private Integer actorUserId;
    private String actorNickname;
    private Integer questionId;
    private String questionTitle;
    private Long answerId;
    private String answerContent;
    private Long commentId;
    private String commentContent;
}
