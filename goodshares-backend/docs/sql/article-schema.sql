-- 专栏文章表
CREATE TABLE IF NOT EXISTS `article` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL COMMENT '文章标题',
  `cover_image` varchar(500) DEFAULT NULL COMMENT '文章封面海报',
  `content` longtext NOT NULL COMMENT '文章正文(HTML)',
  `user_id` int(11) NOT NULL COMMENT '作者ID',
  `view_count` int(11) DEFAULT '0' COMMENT '阅读浏览量',
  `like_count` int(11) DEFAULT '0' COMMENT '点赞数',
  `collect_count` int(11) DEFAULT '0' COMMENT '收藏数',
  `status` tinyint(2) DEFAULT '0' COMMENT '状态(0:正常 1:下架/删除)',
  `createtime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `updatetime` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_createtime` (`createtime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专栏文章表';

-- 文章评论表
CREATE TABLE IF NOT EXISTS `article_comment` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `article_id` int(11) NOT NULL COMMENT '所属文章ID',
  `user_id` int(11) NOT NULL COMMENT '评论者ID',
  `user_nick_name` varchar(50) DEFAULT NULL COMMENT '评论者昵称(冗余)',
  `content` text NOT NULL COMMENT '评论内容',
  `like_count` int(11) DEFAULT '0' COMMENT '评论被点赞数',
  `createtime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_article_id` (`article_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章评论表';
