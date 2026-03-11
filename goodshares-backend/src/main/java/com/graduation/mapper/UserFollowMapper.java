package com.graduation.mapper;

import com.graduation.model.UserFollow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollow> {

    @Select("select count(1) from user_follow where follow_user_id = #{userId}")
    Integer countFollowers(Integer userId);

    @Select("select count(1) from user_follow where user_id = #{userId}")
    Integer countFollowing(Integer userId);

    @Select("select u.id, u.nickname, u.avatar_url as avatarUrl, u.description, f.createtime as followTime " +
            "from user_follow f join user u on f.user_id = u.id " +
            "where f.follow_user_id = #{userId} order by f.createtime desc")
    List<com.graduation.vo.FollowUserItemVo> selectFollowerUsers(Integer userId);

    @Select("select u.id, u.nickname, u.avatar_url as avatarUrl, u.description, f.createtime as followTime " +
            "from user_follow f join user u on f.follow_user_id = u.id " +
            "where f.user_id = #{userId} order by f.createtime desc")
    List<com.graduation.vo.FollowUserItemVo> selectFollowingUsers(Integer userId);
}
