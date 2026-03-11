package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class NoticeRealtimePayloadVo implements Serializable {
    private String eventType;
    private Integer unreadCount;
    private Boolean hasMore;
    private Integer noticeId;
    private NoticeItemVo notice;
    private List<NoticeItemVo> list = new ArrayList<>();
}
