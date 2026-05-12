-- =====================================================
-- 开往1982 / Planet Live 演唱会平台 - 数据库初始化脚本
-- 风格对齐文化遗产项目 init_v3_normalized.sql（注释、索引、utf8mb4）
-- 表结构与 MyBatis-Plus 实体 com.planetlive.entity.* 一致
-- =====================================================

CREATE DATABASE IF NOT EXISTS planet_live_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE planet_live_db;

SET TIME_ZONE = '+08:00';

-- =====================================================
-- 一、用户与 AI 作品（用户 → 作品 一对多）
-- =====================================================

CREATE TABLE IF NOT EXISTS `pl_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    `username` VARCHAR(64) NOT NULL COMMENT '登录名（唯一）',
    `password` VARCHAR(128) NOT NULL COMMENT 'BCrypt 密文',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像 URL',
    `status` INT DEFAULT 1 COMMENT '状态：0 禁用 1 正常',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台用户';

CREATE TABLE IF NOT EXISTS `pl_user_work` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作品主键',
    `user_id` BIGINT NOT NULL COMMENT '所属用户',
    `title` VARCHAR(256) DEFAULT NULL COMMENT '作品标题',
    `prompt_text` VARCHAR(1024) DEFAULT NULL COMMENT '生成提示词',
    `image_url` VARCHAR(512) DEFAULT NULL COMMENT '生成图 URL',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`),
    CONSTRAINT `fk_work_user` FOREIGN KEY (`user_id`) REFERENCES `pl_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户 AI 设计作品';

-- =====================================================
-- 二、演出资讯（首页 /news/page、详情）
-- =====================================================

CREATE TABLE IF NOT EXISTS `pl_news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资讯主键',
    `title` VARCHAR(256) NOT NULL COMMENT '标题',
    `summary` VARCHAR(512) DEFAULT NULL COMMENT '摘要',
    `cover_url` VARCHAR(512) DEFAULT NULL COMMENT '封面图',
    `content` MEDIUMTEXT COMMENT '正文 HTML',
    `published_at` DATETIME DEFAULT NULL COMMENT '发布时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (`id`),
    KEY `idx_published_at` (`published_at`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演出动态与深度稿';

-- =====================================================
-- 三、巡演城市（/tour/cities 地图标点）
-- =====================================================

CREATE TABLE IF NOT EXISTS `pl_tour_city` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '站点主键',
    `city_name` VARCHAR(64) NOT NULL COMMENT '城市名',
    `lng` DOUBLE NOT NULL COMMENT '经度',
    `lat` DOUBLE NOT NULL COMMENT '纬度',
    `venue` VARCHAR(256) DEFAULT NULL COMMENT '场馆',
    `show_time` VARCHAR(128) DEFAULT NULL COMMENT '场次时间文案',
    `highlight` VARCHAR(512) DEFAULT NULL COMMENT '站点亮点',
    PRIMARY KEY (`id`),
    KEY `idx_city_name` (`city_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='开往1982 巡演城市站点';

-- =====================================================
-- 四、演出精粹资源（/resources/page，res_type：tour/song/stage/theme）
-- =====================================================

CREATE TABLE IF NOT EXISTS `pl_concert_resource` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源主键',
    `res_type` VARCHAR(32) NOT NULL COMMENT '类型：tour/song/stage/theme 等',
    `title` VARCHAR(256) NOT NULL COMMENT '标题',
    `summary` VARCHAR(512) DEFAULT NULL COMMENT '摘要',
    `cover_url` VARCHAR(512) DEFAULT NULL COMMENT '封面',
    `detail` MEDIUMTEXT COMMENT '详情 HTML',
    PRIMARY KEY (`id`),
    KEY `idx_res_type` (`res_type`),
    KEY `idx_title` (`title`(64))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演唱会多媒体与主题素材';
