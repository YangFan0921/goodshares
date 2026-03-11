package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.mapper.UserMapper;
import com.graduation.model.PrivateMessage;
import com.graduation.model.User;
import com.graduation.service.IPrivateMessageService;
import com.graduation.utils.Result;
import com.graduation.vo.ContactVo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class PrivateMessageController {

    @Resource
    private IPrivateMessageService privateMessageService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private DataSource dataSource;

    @PostConstruct
    public void initDb() {
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS `private_message` (\n" +
                    "  `id` int(11) NOT NULL AUTO_INCREMENT,\n" +
                    "  `sender_id` int(11) NOT NULL,\n" +
                    "  `receiver_id` int(11) NOT NULL,\n" +
                    "  `content` text NOT NULL,\n" +
                    "  `is_read` tinyint(2) DEFAULT '0',\n" +
                    "  `visible_status` tinyint(1) NOT NULL DEFAULT '1',\n" +
                    "  `admin_note` varchar(255) DEFAULT NULL,\n" +
                    "  `admin_updated_by` int(11) DEFAULT NULL,\n" +
                    "  `admin_updated_at` datetime DEFAULT NULL,\n" +
                    "  `createtime` datetime DEFAULT CURRENT_TIMESTAMP,\n" +
                    "  PRIMARY KEY (`id`),\n" +
                    "  KEY `idx_sender_receiver` (`sender_id`,`receiver_id`)\n" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Result success(Object data) {
        return Result.success(data);
    }

    private Result error(String msg) {
        return Result.error("500", msg);
    }

    @GetMapping("/contacts")
    public Result getContacts(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userMapper.findUserByUsername(userDetails.getUsername());
        List<ContactVo> contacts = privateMessageService.getRecentContacts(user.getId());
        return Result.success(contacts);
    }

    @GetMapping("/history/{contactId}")
    public Result getHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Integer contactId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        User user = userMapper.findUserByUsername(userDetails.getUsername());
        PageInfo<PrivateMessage> history = privateMessageService.getHistory(user.getId(), contactId, pageNum, pageSize);
        return Result.success(history);
    }

    @PostMapping("")
    public Result sendMessage(@AuthenticationPrincipal UserDetails userDetails, @RequestBody Map<String, Object> req) {
        User user = userMapper.findUserByUsername(userDetails.getUsername());
        Integer receiverId = (Integer) req.get("receiverId");
        String content = (String) req.get("content");

        if (receiverId == null || content == null || content.trim().isEmpty()) {
            return error("参数错误");
        }
        boolean success = privateMessageService.sendMessage(user.getId(), receiverId, content);
        return success ? success("发送成功") : error("发送失败");
    }

    @GetMapping("/unread")
    public Result getUnreadCount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userMapper.findUserByUsername(userDetails.getUsername());
        int count = privateMessageService.getUnreadCount(user.getId());
        return Result.success(count);
    }
}
