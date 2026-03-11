-- 用户关注关系
CREATE TABLE IF NOT EXISTS `user_follow` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL COMMENT '关注者用户ID',
  `follow_user_id` int(11) NOT NULL COMMENT '被关注用户ID',
  `createtime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_follow` (`user_id`,`follow_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- 私信消息
CREATE TABLE IF NOT EXISTS `private_message` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `sender_id` int(11) NOT NULL COMMENT '发送者用户ID',
  `receiver_id` int(11) NOT NULL COMMENT '接收者用户ID',
  `content` text NOT NULL COMMENT '消息内容',
  `is_read` tinyint(2) DEFAULT '0' COMMENT '已读状态：0未读，1已读',
  `createtime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sender_receiver` (`sender_id`,`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信消息表';

-- 内容举报
CREATE TABLE IF NOT EXISTS `content_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `reporter_id` int(11) NOT NULL COMMENT '举报人用户ID',
  `target_type` varchar(32) NOT NULL COMMENT '举报目标类型',
  `target_id` bigint(20) NOT NULL COMMENT '举报目标ID',
  `target_owner_id` int(11) NOT NULL COMMENT '被举报内容作者ID',
  `reason` varchar(500) NOT NULL COMMENT '举报原因',
  `status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT '审核状态',
  `audit_note` varchar(500) DEFAULT NULL COMMENT '审核备注',
  `audited_by` int(11) DEFAULT NULL COMMENT '审核人用户ID',
  `audited_at` datetime DEFAULT NULL COMMENT '审核时间',
  `createtime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_unique` (`reporter_id`,`target_type`,`target_id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_status` (`status`,`createtime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容举报表';
