package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class PublicUserProfileVo implements Serializable {

    private Integer id;
    private String nickname;
    private String avatarUrl;
    private String sex;
    private String selfIntroduction;
    private Integer type;
    private Integer questions;
    private Integer collections;
    private Integer followingCount;
    private Integer followerCount;
    private Boolean followedByCurrentUser;
}
