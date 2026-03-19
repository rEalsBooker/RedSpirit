-- ============================================
-- 红色精神实践展示平台 - 数据库初始化脚本
-- 数据库名: red_spirit_db
-- 版本: 1.0
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS red_spirit_db 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE red_spirit_db;

-- ============================================
-- 用户表 (t_user)
-- ============================================
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    uid INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID，主键自增',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(100) NOT NULL COMMENT '登录密码',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱地址',
    role VARCHAR(10) NOT NULL DEFAULT 'user' COMMENT '角色标识 (admin/user)',
    status INT NOT NULL DEFAULT 1 COMMENT '状态 (1:正常, 0:冻结)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表';

-- ============================================
-- 案例信息表 (t_case)
-- ============================================
DROP TABLE IF EXISTS t_case;
CREATE TABLE t_case (
    cid INT AUTO_INCREMENT PRIMARY KEY COMMENT '案例ID，主键自增',
    title VARCHAR(100) NOT NULL COMMENT '案例标题',
    category VARCHAR(20) NOT NULL COMMENT '分类 (医疗/教育/企业)',
    content TEXT COMMENT '详细事迹描述',
    img_path VARCHAR(200) DEFAULT NULL COMMENT '封面图片存储路径',
    video_path VARCHAR(200) DEFAULT NULL COMMENT '视频存储路径',
    status INT NOT NULL DEFAULT 0 COMMENT '状态 (0:待审核, 1:已通过, 2:已驳回)',
    author_id INT DEFAULT NULL COMMENT '发布人ID，关联t_user的uid',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投稿时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (author_id) REFERENCES t_user(uid) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='红色案例信息表';

-- ============================================
-- 创建索引
-- ============================================
CREATE INDEX idx_case_status ON t_case(status);
CREATE INDEX idx_case_category ON t_case(category);
CREATE INDEX idx_case_author ON t_case(author_id);
CREATE INDEX idx_user_username ON t_user(username);

-- ============================================
-- 插入初始数据
-- ============================================

-- 插入管理员账号 (密码: admin123)
INSERT INTO t_user (username, password, email, role) VALUES 
('admin', 'admin123', 'admin@redspirit.com', 'admin');

-- 插入测试用户 (密码: user123)
INSERT INTO t_user (username, password, email, role) VALUES 
('testuser', 'user123', 'test@redspirit.com', 'user'),
('zhangsan', 'zhang123', 'zhangsan@example.com', 'user'),
('lisi', 'lisi123', 'lisi@example.com', 'user');

-- 插入示例红色案例数据（状态为已通过）
INSERT INTO t_case (title, category, content, img_path, status, author_id) VALUES 
('长征精神永放光芒', '教育', 
 '长征是人类历史上的伟大奇迹，中央红军共进行了380余次战斗，转战14个省，翻越18座大山，跨过24条大河，走过荒草地，翻过雪山，行程约二万五千里。红军战士们用坚定的信念和顽强的意志，谱写了人类历史上最壮丽的史诗。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=长征精神', 
 1, 1),

('抗疫一线的红色堡垒', '医疗', 
 '在新冠疫情最危急的时刻，无数医护人员挺身而出，他们穿上厚重的防护服，与病毒进行殊死搏斗。党员医护人员冲锋在前，用实际行动诠释了什么是"生命至上、举国同心、舍生忘死、尊重科学、命运与共"的伟大抗疫精神。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=抗疫精神', 
 1, 1),

('张桂梅：大山里的燃灯者', '教育', 
 '张桂梅校长扎根云南贫困山区40余年，创办了全国第一所全免费女子高中，帮助近2000名贫困山区女孩走出大山，考上大学，改变命运。她用实际行动践行了共产党员的初心和使命，被誉为"燃灯校长"。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=燃灯者', 
 1, 2),

('逐梦星辰：中国航天精神', '企业', 
 '从"两弹一星"到载人航天，从嫦娥探月到天问问火，中国航天人始终秉承"特别能吃苦、特别能战斗、特别能攻关、特别能奉献"的载人航天精神，一步一个脚印，实现了从跟跑到并跑再到领跑的历史性跨越。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=航天精神', 
 1, 1),

('脱贫攻坚中的党员先锋', '企业', 
 '在脱贫攻坚战中，300多万名驻村干部、第一书记奔赴一线，他们放弃城市的舒适生活，来到最艰苦的地方，带领贫困群众发展产业、改善民生。1800多名党员干部献出了宝贵的生命，用青春和热血书写了人类减贫史上的壮丽篇章。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=脱贫攻坚', 
 1, 2),

('新时代雷锋精神传承者', '医疗', 
 '雷锋精神在新时代焕发出新的光彩。全国各地涌现出无数"活雷锋"，他们或是默默无闻的志愿者，或是见义勇为的普通市民，或是爱岗敬业的劳动者。他们用平凡的行动诠释着"全心全意为人民服务"的精神内涵。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=雷锋精神', 
 1, 3);

-- 插入待审核案例数据
INSERT INTO t_case (title, category, content, img_path, status, author_id) VALUES 
('抗洪抢险中的人民子弟兵', '企业', 
 '每当洪水来袭，人民子弟兵总是冲在最前面。他们用血肉之躯筑起防洪大堤，用青春年华守护人民生命财产安全。这是新时代军人践行"人民军队为人民"誓言的生动实践。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=抗洪精神', 
 0, 3),

('乡村教师的坚守', '教育', 
 '在偏远山区，有这样一群人，他们放弃了城市的繁华，选择在大山深处默默耕耘。他们是乡村教师，用知识点亮孩子们的希望，用爱心温暖每一个幼小的心灵。', 
 'https://placehold.co/600x400/DE2910/FFFFFF?text=乡村教育', 
 0, 2);

SELECT '数据库初始化完成！' AS message;
