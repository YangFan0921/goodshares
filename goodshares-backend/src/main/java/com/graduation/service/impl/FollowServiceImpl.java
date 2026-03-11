package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.UserFollowMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.User;
import com.graduation.model.UserFollow;
import com.graduation.service.IFollowService;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.FollowStatsVo;
import com.graduation.vo.FollowUserItemVo;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class FollowServiceImpl implements IFollowService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private UserFollowMapper userFollowMapper;
    @Resource
    private SchemaSupportService schemaSupportService;

    @Override
    public FollowStatsVo getFollowStats(String username, Integer targetUserId) {
        User currentUser = userMapper.findUserByUsername(username);
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new ServiceException("User not found");
        }
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "follow read");
            return emptyFollowStats();
        }
        try {
            boolean followed = false;
            if (currentUser != null) {
                QueryWrapper<UserFollow> query = new QueryWrapper<>();
                query.eq("user_id", currentUser.getId()).eq("follow_user_id", targetUserId);
                followed = userFollowMapper.selectCount(query) > 0;
            }
            return new FollowStatsVo()
                    .setFollowingCount(safeCount(userFollowMapper.countFollowing(targetUserId)))
                    .setFollowerCount(safeCount(userFollowMapper.countFollowers(targetUserId)))
                    .setFollowedByCurrentUser(followed);
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "follow read");
                return emptyFollowStats();
            }
            throw e;
        }
    }

    @Transactional
    @Override
    public Integer followUser(String username, Integer targetUserId) {
        ensureFollowWritable();
        User currentUser = userMapper.findUserByUsername(username);
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new ServiceException("User not found");
        }
        if (currentUser.getId().equals(targetUserId)) {
            throw new ServiceException("Cannot follow yourself");
        }
        QueryWrapper<UserFollow> query = new QueryWrapper<>();
        query.eq("user_id", currentUser.getId()).eq("follow_user_id", targetUserId);
        try {
            if (userFollowMapper.selectCount(query) == 0) {
                UserFollow follow = new UserFollow()
                        .setUserId(currentUser.getId())
                        .setFollowUserId(targetUserId)
                        .setCreatetime(LocalDateTime.now());
                int rows = userFollowMapper.insert(follow);
                if (rows != 1) {
                    throw new ServiceException("Failed to follow user");
                }
            }
            return safeCount(userFollowMapper.countFollowers(targetUserId));
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "follow write");
                throw new ServiceException("当前数据库未完成关注功能初始化");
            }
            throw e;
        }
    }

    @Transactional
    @Override
    public Integer unfollowUser(String username, Integer targetUserId) {
        ensureFollowWritable();
        User currentUser = userMapper.findUserByUsername(username);
        QueryWrapper<UserFollow> query = new QueryWrapper<>();
        query.eq("user_id", currentUser.getId()).eq("follow_user_id", targetUserId);
        try {
            userFollowMapper.delete(query);
            return safeCount(userFollowMapper.countFollowers(targetUserId));
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "follow write");
                throw new ServiceException("当前数据库未完成关注功能初始化");
            }
            throw e;
        }
    }

    @Override
    public PageInfo<FollowUserItemVo> getFollowUsers(String username, String tab, Integer pageNum, Integer pageSize) {
        User currentUser = userMapper.findUserByUsername(username);
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "follow read");
            return new PageInfo<>(Collections.<FollowUserItemVo>emptyList());
        }
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<FollowUserItemVo> users;
            if ("followers".equalsIgnoreCase(tab)) {
                users = userFollowMapper.selectFollowerUsers(currentUser.getId());
            } else {
                users = userFollowMapper.selectFollowingUsers(currentUser.getId());
            }
            for (FollowUserItemVo item : users) {
                QueryWrapper<UserFollow> query = new QueryWrapper<>();
                query.eq("user_id", currentUser.getId()).eq("follow_user_id", item.getId());
                item.setFollowedByCurrentUser(userFollowMapper.selectCount(query) > 0);
            }
            return new PageInfo<>(users);
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "follow read");
                return new PageInfo<>(Collections.<FollowUserItemVo>emptyList());
            }
            throw e;
        }
    }

    private void ensureFollowWritable() {
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "follow write");
            throw new ServiceException("当前数据库未完成关注功能初始化");
        }
    }

    private FollowStatsVo emptyFollowStats() {
        return new FollowStatsVo()
                .setFollowingCount(0)
                .setFollowerCount(0)
                .setFollowedByCurrentUser(false);
    }

    private Integer safeCount(Integer count) {
        return count == null ? 0 : count;
    }
}
