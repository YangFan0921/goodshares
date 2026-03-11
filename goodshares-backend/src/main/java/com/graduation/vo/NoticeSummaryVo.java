package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class NoticeSummaryVo implements Serializable {
    private Integer unreadCount;
    private Boolean hasMore;
    private List<NoticeItemVo> list = new ArrayList<>();
}
