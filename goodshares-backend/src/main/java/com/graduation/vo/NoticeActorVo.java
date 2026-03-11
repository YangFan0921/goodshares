package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class NoticeActorVo implements Serializable {
    private Integer id;
    private String nickname;
}
