package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class FollowStatsVo implements Serializable {
    private Integer followingCount;
    private Integer followerCount;
    private Boolean followedByCurrentUser;
}
