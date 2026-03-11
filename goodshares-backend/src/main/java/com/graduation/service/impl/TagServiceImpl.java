package com.graduation.service.impl;

import com.graduation.mapper.TagMapper;
import com.graduation.model.Tag;
import com.graduation.service.ITagService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author graduation.com
 * @since 2023-03-02
 */
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements ITagService {

    // 成员变量充当缓存
    private List<Tag> tags = new CopyOnWriteArrayList<>();

    private Map<String, Tag> tagMap = new ConcurrentHashMap<>();

    @Resource
    private RedisTemplate<String, List<Tag>> redisTemplate;

    @Override
    public List<Tag> getTags() {
        try {
            List<Tag> cached = redisTemplate.opsForValue().get("tags");
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
        } catch (Exception e) {
            // Redis unavailable, fall through to DB
        }
        List<Tag> tags = list();
        try {
            redisTemplate.opsForValue().set("tags", tags);
        } catch (Exception e) {
            // Redis unavailable, skip caching
        }
        return tags;
    }

    @Override
    public Map<String, Tag> getTagMap() {
        Map<String, Tag> map = new HashMap<>();
        for (Tag tag : getTags()) {
            map.put(tag.getName(), tag);
        }
        return map;
    }

    @Override
    public List<com.graduation.vo.KnowledgeZoneVo> getKnowledgeZones() {
        List<Tag> allTags = getTags();

        // 定义四个默认分区
        com.graduation.vo.KnowledgeZoneVo frontend = new com.graduation.vo.KnowledgeZoneVo()
                .setZoneName("前端开发专区").setIcon("Monitor").setDescription("涵盖 Vue, React, HTML 等网页及大前端技术栈");
        com.graduation.vo.KnowledgeZoneVo backend = new com.graduation.vo.KnowledgeZoneVo()
                .setZoneName("后端架构专区").setIcon("Cpu").setDescription("Java, SpringBoot, 数据库及微服务相关问题");
        com.graduation.vo.KnowledgeZoneVo ops = new com.graduation.vo.KnowledgeZoneVo()
                .setZoneName("运维与服务器专区").setIcon("Cloudy").setDescription("Linux主机操作, Docker部署环境排错");
        com.graduation.vo.KnowledgeZoneVo others = new com.graduation.vo.KnowledgeZoneVo()
                .setZoneName("综合兴趣专区").setIcon("CoffeeCup").setDescription("其他经验分享，职场交流与面试八股文");

        // 如果数据库没有分配到上述专区，默认掉入others
        List<Tag> feTags = new java.util.ArrayList<>();
        List<Tag> beTags = new java.util.ArrayList<>();
        List<Tag> opsTags = new java.util.ArrayList<>();
        List<Tag> otherTags = new java.util.ArrayList<>();

        // 简易归类逻辑规则（根据名称是否包含关键字）
        for (Tag t : allTags) {
            String name = t.getName().toLowerCase();
            if (name.contains("前端") || name.contains("vue") || name.contains("react") || name.contains("js")
                    || name.contains("html") || name.contains("css")) {
                feTags.add(t);
            } else if (name.contains("后端") || name.contains("java") || name.contains("spring") || name.contains("db")
                    || name.contains("sql") || name.contains("数据") || name.contains("redis")
                    || name.contains("mysql")) {
                beTags.add(t);
            } else if (name.contains("服务器") || name.contains("linux") || name.contains("docker") || name.contains("发布")
                    || name.contains("运维")) {
                opsTags.add(t);
            } else {
                otherTags.add(t);
            }
        }

        frontend.setTags(feTags);
        backend.setTags(beTags);
        ops.setTags(opsTags);
        others.setTags(otherTags);

        return java.util.Arrays.asList(frontend, backend, ops, others);
    }
}
