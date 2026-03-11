package com.graduation.service;

import com.github.pagehelper.PageInfo;
import com.graduation.vo.FollowStatsVo;
import com.graduation.vo.FollowUserItemVo;

public interface IFollowService {

    FollowStatsVo getFollowStats(String username, Integer targetUserId);

    Integer followUser(String username, Integer targetUserId);

    Integer unfollowUser(String username, Integer targetUserId);

    PageInfo<FollowUserItemVo> getFollowUsers(String username, String tab, Integer pageNum, Integer pageSize);
}
