-- 卡通世界数据库初始化脚本
CREATE DATABASE IF NOT EXISTS cartoon_world DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cartoon_world;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar_url VARCHAR(500) COMMENT '头像URL',
    language VARCHAR(10) DEFAULT 'zh-CN' COMMENT '语言偏好（zh-CN, en-US）',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态（ACTIVE, DISABLED）',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色（USER, ADMIN）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 动漫人物表
CREATE TABLE IF NOT EXISTS characters (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '人物名称',
    name_en VARCHAR(100) COMMENT '英文名称',
    alias TEXT COMMENT '别名（JSON格式）',
    category VARCHAR(50) COMMENT '分类（日漫、美漫、国漫等）',
    birth_date DATE COMMENT '生日/首次出现日期',
    origin_work VARCHAR(100) COMMENT '所属作品',
    description TEXT COMMENT '文字介绍',
    description_en TEXT COMMENT '英文介绍',
    image_url VARCHAR(500) COMMENT '头像URL',
    video_url VARCHAR(500) COMMENT '介绍视频URL',
    popularity INT DEFAULT 0 COMMENT '热度值',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_popularity (popularity),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动漫人物表';

-- 动漫表
CREATE TABLE IF NOT EXISTS movies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '电影标题',
    title_en VARCHAR(200) COMMENT '英文标题',
    release_date DATE COMMENT '上映日期',
    duration INT COMMENT '时长（分钟）',
    description TEXT COMMENT '简介',
    description_en TEXT COMMENT '英文简介',
    cover_url VARCHAR(500) COMMENT '封面URL',
    video_url VARCHAR(500) COMMENT '视频链接/播放地址',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    category VARCHAR(50) COMMENT '类型',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_release_date (release_date),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动漫表';

-- 游戏表
CREATE TABLE IF NOT EXISTS games (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL COMMENT '游戏名称',
    name_en VARCHAR(200) COMMENT '英文名称',
    game_type VARCHAR(50) COMMENT '游戏类型（益智、动作、RPG等）',
    platform VARCHAR(50) COMMENT '平台（PC、手机、网页等）',
    game_url VARCHAR(500) COMMENT '游戏链接',
    description TEXT COMMENT '简介',
    description_en TEXT COMMENT '英文简介',
    cover_url VARCHAR(500) COMMENT '封面URL',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_game_type (game_type),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏表';


-- AI对话记录表
CREATE TABLE IF NOT EXISTS ai_conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID（可为空，支持匿名）',
    question TEXT NOT NULL COMMENT '用户问题',
    answer TEXT NOT NULL COMMENT 'AI回答',
    character_id BIGINT COMMENT '相关人物ID（可为空）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话记录表';


-- 用户-管理员消息表
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    subject VARCHAR(200) COMMENT '主题',
    content TEXT NOT NULL COMMENT '消息内容',
    read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_receiver (receiver_id),
    INDEX idx_sender (sender_id),
    INDEX idx_read (read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';
