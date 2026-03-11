package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class NoticeItemVo implements Serializable {
    private Integer id;
    private String type;
    private String actionText;
    private Boolean isRead;
    private LocalDateTime createtime;
    private NoticeActorVo actorUser;
    private NoticeTargetVo question;
    private NoticeTargetVo answer;
    private NoticeTargetVo comment;
}
