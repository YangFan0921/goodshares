package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class FollowUserItemVo implements Serializable {
    private Integer id;
    private String nickname;
    private String avatarUrl;
    private String selfIntroduction;
    private Integer type;
    private Boolean followedByCurrentUser;
}
