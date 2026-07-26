-- Music Platform Database Init Script
-- 教学演示项目，使用测试数据

CREATE DATABASE IF NOT EXISTS music_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE music_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(500) NOT NULL,
    `nickname` VARCHAR(100) NOT NULL,
    `avatar` VARCHAR(500) DEFAULT NULL,
    `bio` VARCHAR(500) DEFAULT NULL,
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0=普通用户, 1=管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0=禁用, 1=正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 音乐类型表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE,
    `sort_order` INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 标签表
CREATE TABLE IF NOT EXISTS `tag` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 音乐表
CREATE TABLE IF NOT EXISTS `music` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(200) NOT NULL,
    `artist` VARCHAR(200) NOT NULL,
    `album` VARCHAR(200) DEFAULT NULL,
    `category_id` BIGINT DEFAULT NULL,
    `language` VARCHAR(50) DEFAULT NULL,
    `release_date` DATE DEFAULT NULL,
    `duration` INT DEFAULT NULL COMMENT '时长(秒)',
    `cover_url` VARCHAR(500) DEFAULT NULL,
    `file_url` VARCHAR(500) NOT NULL,
    `description` TEXT DEFAULT NULL,
    `lyrics` TEXT DEFAULT NULL,
    `uploader_id` BIGINT NOT NULL,
    `recommender` VARCHAR(200) DEFAULT NULL,
    `play_count` INT DEFAULT 0,
    `collect_count` INT DEFAULT 0,
    `avg_score` DECIMAL(3,1) DEFAULT 0.0,
    `score_count` INT DEFAULT 0,
    `status` TINYINT DEFAULT 0 COMMENT '0=待审核, 1=已通过, 2=已拒绝',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_title` (`title`),
    INDEX `idx_artist` (`artist`),
    INDEX `idx_category` (`category_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_play_count` (`play_count`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 音乐标签关联表
CREATE TABLE IF NOT EXISTS `music_tag` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `music_id` BIGINT NOT NULL,
    `tag_id` BIGINT NOT NULL,
    UNIQUE KEY `uk_music_tag` (`music_id`, `tag_id`),
    INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 歌单表
CREATE TABLE IF NOT EXISTS `playlist` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(500) DEFAULT NULL,
    `cover_url` VARCHAR(500) DEFAULT NULL,
    `is_public` TINYINT DEFAULT 1 COMMENT '1=公开, 0=私密',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 歌单音乐关联表
CREATE TABLE IF NOT EXISTS `playlist_music` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `playlist_id` BIGINT NOT NULL,
    `music_id` BIGINT NOT NULL,
    `sort_order` INT DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_playlist_music` (`playlist_id`, `music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
CREATE TABLE IF NOT EXISTS `collection` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `music_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_music` (`user_id`, `music_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评分表
CREATE TABLE IF NOT EXISTS `rating` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `music_id` BIGINT NOT NULL,
    `score` TINYINT NOT NULL COMMENT '1-5分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_music` (`user_id`, `music_id`),
    INDEX `idx_music_id` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `music_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID',
    `like_count` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1 COMMENT '0=隐藏, 1=正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_music_id` (`music_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 动态表
CREATE TABLE IF NOT EXISTS `post` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `music_id` BIGINT DEFAULT NULL,
    `playlist_id` BIGINT DEFAULT NULL,
    `like_count` INT DEFAULT 0,
    `comment_count` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1 COMMENT '0=隐藏, 1=正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 动态评论表
CREATE TABLE IF NOT EXISTS `post_comment` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `post_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `like_count` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 点赞记录表
CREATE TABLE IF NOT EXISTS `like_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `target_id` BIGINT NOT NULL,
    `target_type` TINYINT NOT NULL COMMENT '1=动态, 2=评论',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_target` (`user_id`, `target_id`, `target_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 举报表
CREATE TABLE IF NOT EXISTS `report` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `reporter_id` BIGINT NOT NULL,
    `target_id` BIGINT NOT NULL,
    `target_type` TINYINT NOT NULL COMMENT '1=评论, 2=动态, 3=音乐',
    `reason` TINYINT NOT NULL COMMENT '1=色情, 2=暴力, 3=侵权, 4=其他',
    `description` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0=待处理, 1=已处理-有效, 2=已处理-无效',
    `handler_id` BIGINT DEFAULT NULL,
    `handle_remark` VARCHAR(500) DEFAULT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 播放记录表
CREATE TABLE IF NOT EXISTS `play_record` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `music_id` BIGINT NOT NULL,
    `play_duration` INT DEFAULT NULL COMMENT '实际播放时长(秒)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_music_id` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==================== 测试数据 ====================

-- 管理员 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$ftTYMc34Umk/BBbseThaOu7bv4enAJMgwvoMME58APNkAy4U2mmzS', '平台管理员', 1, 1);

-- 测试用户 (密码: 123456)
INSERT INTO `user` (`username`, `password`, `nickname`, `bio`, `role`, `status`) VALUES
('zhangsan', '$2a$10$ol5LeS/QfwALbFpmcvqD0uZq7QcKUoL2kqTOlPWnWgCNJy2jcjPx2', '张三', '热爱音乐的程序员', 0, 1),
('lisi', '$2a$10$ol5LeS/QfwALbFpmcvqD0uZq7QcKUoL2kqTOlPWnWgCNJy2jcjPx2', '李四', '古典音乐爱好者', 0, 1),
('wangwu', '$2a$10$ol5LeS/QfwALbFpmcvqD0uZq7QcKUoL2kqTOlPWnWgCNJy2jcjPx2', '王五', '摇滚不死', 0, 1),
('zhaoliu', '$2a$10$ol5LeS/QfwALbFpmcvqD0uZq7QcKUoL2kqTOlPWnWgCNJy2jcjPx2', '赵六', '民谣歌手', 0, 1),
('sunqi', '$2a$10$ol5LeS/QfwALbFpmcvqD0uZq7QcKUoL2kqTOlPWnWgCNJy2jcjPx2', '孙七', '电子音乐制作人', 0, 1);

-- 音乐类型
INSERT INTO `category` (`name`, `sort_order`) VALUES
('流行', 1), ('摇滚', 2), ('古典', 3), ('民谣', 4), ('电子', 5),
('爵士', 6), ('R&B', 7), ('说唱', 8), ('轻音乐', 9), ('原声', 10);

-- 标签
INSERT INTO `tag` (`name`) VALUES
('治愈'), ('伤感'), ('欢快'), ('安静'), ('热血'),
('怀旧'), ('浪漫'), ('励志'), ('放松'), ('运动');

-- 测试音乐 (使用本地文件存储，音频文件需预先下载到 D:/music-platform-uploads/music/)
INSERT INTO `music` (`title`, `artist`, `album`, `category_id`, `language`, `release_date`, `duration`, `cover_url`, `file_url`, `description`, `uploader_id`, `recommender`, `play_count`, `collect_count`, `avg_score`, `score_count`, `status`) VALUES
('星辰大海', '黄霄雲', '星辰大海', 1, '中文', '2021-01-15', 245, 'https://picsum.photos/seed/music1/300/300', '/api/uploads/music/test1.mp3', '一首充满希望与力量的歌曲', 2, '张三', 1520, 230, 4.5, 48, 1),
('夜曲', '周杰伦', '十一月的萧邦', 1, '中文', '2005-11-01', 268, 'https://picsum.photos/seed/music2/300/300', '/api/uploads/music/test2.mp3', '经典华语流行', 2, '李四', 3200, 560, 4.8, 120, 1),
('Bohemian Rhapsody', 'Queen', 'A Night at the Opera', 2, '英语', '1975-10-31', 355, 'https://picsum.photos/seed/music3/300/300', '/api/uploads/music/test3.mp3', '摇滚史上的不朽名作', 3, '王五', 2800, 420, 4.9, 95, 1),
('月光奏鸣曲', '贝多芬', NULL, 3, '纯音乐', '1801-01-01', 900, 'https://picsum.photos/seed/music4/300/300', '/api/uploads/music/test4.mp3', '古典音乐经典之作', 3, '赵六', 980, 180, 4.7, 35, 1),
('成都', '赵雷', '无法长大', 4, '中文', '2016-12-21', 312, 'https://picsum.photos/seed/music5/300/300', '/api/uploads/music/test5.mp3', '一首关于成都的民谣', 4, '孙七', 2100, 380, 4.6, 72, 1),
('Faded', 'Alan Walker', 'Different World', 5, '英语', '2015-12-03', 212, 'https://picsum.photos/seed/music6/300/300', '/api/uploads/music/test6.mp3', '经典电子音乐', 5, '张三', 4100, 620, 4.7, 88, 1),
('晴天', '周杰伦', '叶惠美', 1, '中文', '2003-07-31', 269, 'https://picsum.photos/seed/music7/300/300', '/api/uploads/music/test7.mp3', '青春的记忆', 2, '李四', 5600, 890, 4.9, 200, 1),
('Take Five', 'Dave Brubeck', 'Time Out', 6, '纯音乐', '1959-01-01', 324, 'https://picsum.photos/seed/music8/300/300', '/api/uploads/music/test8.mp3', '爵士乐经典', 3, '王五', 650, 120, 4.5, 28, 1),
('光年之外', '邓紫棋', '光年之外', 1, '中文', '2016-12-30', 235, 'https://picsum.photos/seed/music9/300/300', '/api/uploads/music/test9.mp3', '电影太空旅客主题曲', 4, '赵六', 1800, 310, 4.4, 55, 1),
('平凡之路', '朴树', '猎户星座', 4, '中文', '2014-07-16', 282, 'https://picsum.photos/seed/music10/300/300', '/api/uploads/music/test10.mp3', '电影后会无期主题曲', 5, '孙七', 2400, 450, 4.6, 90, 1);

-- 音乐标签关联
INSERT INTO `music_tag` (`music_id`, `tag_id`) VALUES
(1, 3), (1, 8), (2, 6), (2, 7), (3, 5), (3, 6),
(4, 4), (4, 9), (5, 1), (5, 6), (6, 5), (6, 10),
(7, 1), (7, 6), (7, 7), (8, 9), (8, 4), (9, 5), (9, 8), (10, 8);

-- 测试歌单
INSERT INTO `playlist` (`user_id`, `name`, `description`, `is_public`) VALUES
(2, '我的最爱', '精选我喜欢的歌曲', 1),
(2, '深夜独白', '深夜听的安静歌曲', 0),
(3, '古典精选', '最爱的古典音乐', 1),
(4, '民谣时光', '民谣歌单', 1);

-- 歌单音乐
INSERT INTO `playlist_music` (`playlist_id`, `music_id`, `sort_order`) VALUES
(1, 1, 0), (1, 2, 1), (1, 7, 2), (1, 6, 3),
(2, 4, 0), (2, 8, 1),
(3, 4, 0), (3, 8, 1),
(4, 5, 0), (4, 10, 1);

-- 收藏
INSERT INTO `collection` (`user_id`, `music_id`) VALUES
(2, 1), (2, 2), (2, 7), (3, 3), (3, 4), (4, 5), (4, 10), (5, 6);

-- 评分
INSERT INTO `rating` (`user_id`, `music_id`, `score`) VALUES
(2, 1, 5), (2, 2, 5), (2, 7, 5), (3, 3, 5), (3, 4, 4),
(4, 5, 4), (4, 10, 5), (5, 6, 4), (5, 7, 5);

-- 评论
INSERT INTO `comment` (`user_id`, `music_id`, `content`, `like_count`, `status`) VALUES
(2, 1, '太好听了，每次听都有力量！', 12, 1),
(3, 3, 'Queen永远的神！', 8, 1),
(4, 5, '在成都的街头走一走', 15, 1),
(5, 6, 'Faded永远的经典', 6, 1),
(2, 7, '青春啊', 20, 1);

-- 动态
INSERT INTO `post` (`user_id`, `content`, `music_id`, `like_count`, `comment_count`, `status`) VALUES
(2, '今天发现了一首超好听的歌，分享给大家！', 1, 5, 2, 1),
(3, '摇滚不死！', 3, 3, 1, 1),
(4, '在成都的街头走一走~', 5, 8, 3, 1),
(5, '电子音乐才是未来', 6, 2, 0, 1);

-- 动态评论
INSERT INTO `post_comment` (`post_id`, `user_id`, `content`, `like_count`, `status`) VALUES
(1, 3, '确实好听！', 2, 1),
(1, 4, '已收藏', 1, 1),
(2, 2, '同感！', 1, 1),
(3, 2, '赵雷的歌都好听', 3, 1),
(3, 5, '想去了', 1, 1),
(3, 3, '民谣yyds', 2, 1);
