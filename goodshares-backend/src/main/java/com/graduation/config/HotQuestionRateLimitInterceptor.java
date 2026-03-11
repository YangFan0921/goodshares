package com.graduation.config;

import com.graduation.mapper.UserMapper;
import com.graduation.model.User;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class HotQuestionRateLimitInterceptor implements HandlerInterceptor {

    private static final int LIMIT = 30;

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            String key = resolveRateLimitKey();
            if (key == null) {
                return true;
            }
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1L) {
                stringRedisTemplate.expire(key, 60, TimeUnit.SECONDS);
            }
            if (count != null && count > LIMIT) {
                response.setStatus(429);
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.setContentType(MediaType.TEXT_PLAIN_VALUE);
                response.getWriter().write("Too many hot question requests");
                return false;
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    private String resolveRateLimitKey() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        User user = userMapper.findUserByUsername(authentication.getName());
        if (user != null && user.getId() != null) {
            return "rate:hot:user:" + user.getId();
        }
        return "rate:hot:user:" + authentication.getName();
    }
}
