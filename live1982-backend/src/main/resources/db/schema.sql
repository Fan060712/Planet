-- Spring Boot sql.init schema（与 init_live1982_normalized.sql 表结构一致，无建库语句）

CREATE TABLE IF NOT EXISTS pl_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username VARCHAR(64) NOT NULL COMMENT '登录名',
    password VARCHAR(128) NOT NULL COMMENT 'BCrypt 密文',
    nickname VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(512) DEFAULT NULL COMMENT '头像 URL',
    status INT DEFAULT 1 COMMENT '0 禁用 1 正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台用户';

CREATE TABLE IF NOT EXISTS pl_news (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资讯主键',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    summary VARCHAR(512) DEFAULT NULL COMMENT '摘要',
    cover_url VARCHAR(512) DEFAULT NULL COMMENT '封面',
    content MEDIUMTEXT COMMENT '正文 HTML',
    published_at DATETIME DEFAULT NULL COMMENT '发布时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (id),
    KEY idx_published_at (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演出动态';

CREATE TABLE IF NOT EXISTS pl_tour_city (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '站点主键',
    city_name VARCHAR(64) NOT NULL COMMENT '城市',
    lng DOUBLE NOT NULL COMMENT '经度',
    lat DOUBLE NOT NULL COMMENT '纬度',
    venue VARCHAR(256) DEFAULT NULL COMMENT '场馆',
    show_time VARCHAR(128) DEFAULT NULL COMMENT '场次文案',
    highlight VARCHAR(512) DEFAULT NULL COMMENT '亮点',
    PRIMARY KEY (id),
    KEY idx_city_name (city_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡演城市';

CREATE TABLE IF NOT EXISTS pl_concert_resource (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源主键',
    res_type VARCHAR(32) NOT NULL COMMENT 'tour/song/stage/theme',
    title VARCHAR(256) NOT NULL COMMENT '标题',
    summary VARCHAR(512) DEFAULT NULL COMMENT '摘要',
    cover_url VARCHAR(512) DEFAULT NULL COMMENT '封面',
    detail MEDIUMTEXT COMMENT '详情 HTML',
    PRIMARY KEY (id),
    KEY idx_res_type (res_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演出精粹';

DROP TABLE IF EXISTS pl_user_work;
CREATE TABLE IF NOT EXISTS pl_user_work (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '作品主键',
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content_html MEDIUMTEXT COMMENT '正文 HTML（过滤后）',
    content_text VARCHAR(2000) DEFAULT NULL COMMENT '正文纯文本',
    image_url VARCHAR(512) NOT NULL COMMENT '图片 URL',
    image_width INT DEFAULT NULL COMMENT '图片宽度',
    image_height INT DEFAULT NULL COMMENT '图片高度',
    image_size BIGINT DEFAULT NULL COMMENT '图片大小(字节)',
    image_mime VARCHAR(64) DEFAULT NULL COMMENT '图片 MIME',
    image_storage_path VARCHAR(600) DEFAULT NULL COMMENT '图片存储相对路径',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_created_at (user_id, created_at),
    CONSTRAINT fk_work_user FOREIGN KEY (user_id) REFERENCES pl_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 作品';

CREATE TABLE IF NOT EXISTS pl_user_work_like (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_user (work_id, user_id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_like_work FOREIGN KEY (work_id) REFERENCES pl_user_work(id) ON DELETE CASCADE,
    CONSTRAINT fk_like_user FOREIGN KEY (user_id) REFERENCES pl_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作品点赞记录';

