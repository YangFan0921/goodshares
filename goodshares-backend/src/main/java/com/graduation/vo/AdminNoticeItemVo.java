package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class AdminNoticeItemVo implements Serializable {

    private Integer id;
    private Integer type;
    private String typeLabel;
    private Integer actorUserId;
    private String actorNickname;
    private Integer replyUserId;
    private String replyNickname;
    private Integer questionId;
    private String questionTitle;
    private Long answerId;
    private String answerContent;
    private Long commentId;
    private String commentContent;
    private Integer readStatus;
    private Integer visibleStatus;
    private LocalDateTime createtime;
}
