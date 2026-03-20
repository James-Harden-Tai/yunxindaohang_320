-- 孕心导航风格个人媒体平台数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS redbook DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE redbook;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户唯一ID',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    password VARCHAR(100) COMMENT '加密后的密码',
    nickname VARCHAR(20) UNIQUE COMMENT '用户昵称',
    avatar VARCHAR(255) DEFAULT '/default-avatar.png' COMMENT '头像URL',
    intro VARCHAR(100) COMMENT '个人简介',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    status TINYINT DEFAULT 0 COMMENT '账号状态：0-正常，1-禁用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 内容表
CREATE TABLE IF NOT EXISTS content (
    content_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '内容唯一ID',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    title VARCHAR(30) NOT NULL COMMENT '内容标题',
    content VARCHAR(500) COMMENT '内容正文',
    tags VARCHAR(100) COMMENT '话题标签，用逗号分隔',
    category VARCHAR(20) DEFAULT 'recommend' COMMENT '内容分类',
    content_type TINYINT DEFAULT 1 COMMENT '内容类型：1-图文，2-短视频',
    file_url VARCHAR(1000) COMMENT '图片/视频URL，多个用逗号分隔',
    cover_url VARCHAR(255) COMMENT '封面URL',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    collect_count INT DEFAULT 0 COMMENT '收藏数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    status TINYINT DEFAULT 0 COMMENT '内容状态：0-有效，1-违规，2-删除，3-草稿',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容表';

-- 互动表
CREATE TABLE IF NOT EXISTS interaction (
    inter_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '互动唯一ID',
    user_id BIGINT NOT NULL COMMENT '互动用户ID',
    content_id BIGINT NOT NULL COMMENT '内容ID',
    inter_type TINYINT NOT NULL COMMENT '互动类型：1-点赞，2-收藏，3-评论',
    comment_content VARCHAR(200) COMMENT '评论内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '互动时间',
    INDEX idx_user_id (user_id),
    INDEX idx_content_id (content_id),
    INDEX idx_inter_type (inter_type),
    UNIQUE KEY uk_user_content_type (user_id, content_id, inter_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='互动表';

-- 关注表
CREATE TABLE IF NOT EXISTS follow (
    follow_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关注唯一ID',
    user_id BIGINT NOT NULL COMMENT '关注者ID',
    followed_id BIGINT NOT NULL COMMENT '被关注者ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
    status TINYINT DEFAULT 0 COMMENT '关注状态：0-正常，1-取消关注',
    INDEX idx_user_id (user_id),
    INDEX idx_followed_id (followed_id),
    UNIQUE KEY uk_user_followed (user_id, followed_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注表';

-- 搜索历史表
CREATE TABLE IF NOT EXISTS search_history (
    history_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '搜索历史ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    keyword VARCHAR(50) NOT NULL COMMENT '搜索关键词',
    search_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
    INDEX idx_user_id (user_id),
    INDEX idx_search_time (search_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索历史表';

-- 插入测试数据
-- 测试用户（密码都是123456的MD5值）
INSERT INTO user (phone, password, nickname, intro) VALUES
('13800138001', 'e10adc3949ba59abbe56e057f20f883e', '孕心导航达人', '分享生活，记录美好'),
('13800138002', 'e10adc3949ba59abbe56e057f20f883e', '美食博主', '美食探店 | 日常vlog'),
('13800138003', 'e10adc3949ba59abbe56e057f20f883e', '旅行家', '走遍世界每个角落');

-- 测试内容
INSERT INTO content (user_id, title, content, tags, category, content_type, like_count, collect_count, comment_count) VALUES
(1, '今日穿搭分享', '今天穿了一件新买的连衣裙，超级好看！', '穿搭,日常', 'fashion', 1, 128, 56, 23),
(2, '探店｜超好吃的日料店', '这家日料店真的绝了，刺身超级新鲜！', '美食,探店,日料', 'food', 1, 256, 128, 45),
(3, '云南旅行攻略', '去了云南一周，整理了超详细的攻略分享给大家', '旅行,云南,攻略', 'travel', 1, 512, 256, 89),
(1, '周末vlog', '记录一下周末的日常～', '日常,vlog', 'emotion', 2, 89, 34, 12),
(2, '自制蛋糕教程', '超简单的蛋糕制作方法，新手也能学会', '美食,烘焙,教程', 'food', 1, 345, 178, 67);

-- 测试互动数据
INSERT INTO interaction (user_id, content_id, inter_type) VALUES
(2, 1, 1),
(3, 1, 1),
(1, 2, 1),
(3, 2, 1),
(1, 3, 1),
(2, 3, 1);

INSERT INTO interaction (user_id, content_id, inter_type) VALUES
(2, 1, 2),
(3, 2, 2),
(1, 3, 2);

INSERT INTO interaction (user_id, content_id, inter_type, comment_content) VALUES
(2, 1, 3, '太好看了！求链接'),
(3, 1, 3, '搭配得很棒'),
(1, 2, 3, '看着就很好吃'),
(1, 3, 3, '攻略写得很详细，收藏了');

-- 测试关注数据
INSERT INTO follow (user_id, followed_id) VALUES
(2, 1),
(3, 1),
(1, 2),
(3, 2);
