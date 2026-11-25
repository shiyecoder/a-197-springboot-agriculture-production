-- ============================================================
-- 设施农业智慧生产大数据平台 数据库初始化脚本
-- 数据库：smart_farm    字符集：utf8mb4
-- 注意：密码 BCrypt 加密；默认账号 admin/123456 manager/123456 farmer/123456
-- ============================================================

DROP DATABASE IF EXISTS smart_farm;
CREATE DATABASE smart_farm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_farm;

-- ============= 用户/角色/菜单 =============
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(120) NOT NULL COMMENT 'BCrypt密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机',
    email VARCHAR(80) COMMENT '邮箱',
    gender TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
    intro VARCHAR(255) COMMENT '简介',
    status TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表';

CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE,
    name VARCHAR(50),
    remark VARCHAR(200),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='角色表';

CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50),
    path VARCHAR(120),
    component VARCHAR(120),
    icon VARCHAR(50),
    type CHAR(1) COMMENT 'D目录 M菜单 B按钮',
    perm VARCHAR(80),
    sort INT DEFAULT 0,
    hidden TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='菜单表';

CREATE TABLE sys_user_role (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY(user_id, role_id)
);

CREATE TABLE sys_role_menu (
    role_id BIGINT,
    menu_id BIGINT,
    PRIMARY KEY(role_id, menu_id)
);

-- ============= 业务表 =============
CREATE TABLE t_greenhouse (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE COMMENT '编号',
    name VARCHAR(80) COMMENT '名称',
    location VARCHAR(120) COMMENT '位置',
    area DECIMAL(10,2) COMMENT '面积(㎡)',
    type VARCHAR(20) COMMENT '玻璃温室/塑料温室/连栋温室/日光温室',
    leader VARCHAR(50) COMMENT '负责人',
    status TINYINT DEFAULT 1 COMMENT '1运行中 2停用 3维护中',
    cover VARCHAR(255) COMMENT '封面图(上传路径)',
    remark VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='大棚';

CREATE TABLE t_device (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE,
    greenhouse_id BIGINT,
    name VARCHAR(80),
    type VARCHAR(20) COMMENT '温度/湿度/光照/CO2/土壤/控制器',
    brand VARCHAR(50),
    image VARCHAR(255),
    install_time DATE,
    status TINYINT DEFAULT 1 COMMENT '1在线 2离线 3故障',
    remark VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='设备';

CREATE TABLE t_crop (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    variety VARCHAR(50),
    grow_days INT,
    temp_min DECIMAL(5,1),
    temp_max DECIMAL(5,1),
    humi_min DECIMAL(5,1),
    humi_max DECIMAL(5,1),
    light_min INT,
    light_max INT,
    cover VARCHAR(255),
    key_points VARCHAR(500),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='作物';

CREATE TABLE t_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE,
    greenhouse_id BIGINT,
    crop_id BIGINT,
    name VARCHAR(80),
    start_date DATE,
    end_date DATE,
    leader VARCHAR(50),
    status TINYINT DEFAULT 1 COMMENT '1待开始 2进行中 3已结束 4已取消',
    expect_yield DECIMAL(10,2),
    remark VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='种植计划';

CREATE TABLE t_fertilize (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT,
    fert_name VARCHAR(80),
    fert_type VARCHAR(20) COMMENT '基肥/追肥/叶面肥/有机肥',
    dosage DECIMAL(10,2),
    method VARCHAR(50),
    operator VARCHAR(50),
    fert_time DATETIME,
    effect VARCHAR(255),
    attach VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='施肥记录';

CREATE TABLE t_yield (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT,
    harvest_date DATE,
    weight DECIMAL(10,2),
    quality VARCHAR(10) COMMENT '优/良/合格/次',
    recorder VARCHAR(50),
    remark VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='产量记录';

CREATE TABLE t_env_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    greenhouse_id BIGINT,
    ts DATETIME,
    temperature DECIMAL(5,2),
    humidity DECIMAL(5,2),
    light INT,
    co2 INT,
    soil DECIMAL(5,2),
    INDEX idx_gh_ts(greenhouse_id, ts)
) COMMENT='环境时序数据(可对接TDengine)';

CREATE TABLE t_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    greenhouse_id BIGINT,
    metric VARCHAR(20),
    value DECIMAL(10,2),
    threshold VARCHAR(50),
    level TINYINT DEFAULT 2 COMMENT '1严重 2警告 3提示',
    status TINYINT DEFAULT 0 COMMENT '0未处理 1已处理',
    occur_time DATETIME,
    handler VARCHAR(50),
    handle_time DATETIME,
    remark VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='报警';

CREATE TABLE t_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(120),
    content TEXT,
    publisher VARCHAR(50),
    top TINYINT DEFAULT 0,
    cover VARCHAR(255),
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='公告';

-- ============= 初始化角色 =============
INSERT INTO sys_role(id,code,name,remark,create_time) VALUES
(1,'ADMIN','系统管理员','拥有全部权限','2025-12-15 09:00:00'),
(2,'MANAGER','基地管理员','业务管理','2025-12-16 10:00:00'),
(3,'FARMER','种植员','大棚作业','2025-12-17 11:00:00');

-- ============= 初始化菜单 =============
-- type: D=目录 M=菜单 B=按钮; hidden=1 表示前端隐藏（菜单管理）
INSERT INTO sys_menu(id,parent_id,name,path,component,icon,type,perm,sort,hidden,create_time) VALUES
(1,0,'工作台','/dashboard','dashboard/index','Odometer','M','dashboard:view',1,0,'2025-12-15 09:00:00'),

(10,0,'大棚管理','/greenhouse',NULL,'House','D','',2,0,'2025-12-15 09:00:00'),
(11,10,'大棚列表','/greenhouse/list','greenhouse/list','House','M','greenhouse:list',1,0,'2025-12-15 09:00:00'),
(12,10,'设备管理','/greenhouse/device','device/list','Cpu','M','device:list',2,0,'2025-12-15 09:00:00'),

(20,0,'生产管理','/prod',NULL,'Apple','D','',3,0,'2025-12-15 09:00:00'),
(21,20,'作物管理','/prod/crop','crop/list','Apple','M','crop:list',1,0,'2025-12-15 09:00:00'),
(22,20,'种植计划','/prod/plan','plan/list','Calendar','M','plan:list',2,0,'2025-12-15 09:00:00'),
(23,20,'施肥记录','/prod/fertilize','fertilize/list','MagicStick','M','fertilize:list',3,0,'2025-12-15 09:00:00'),
(24,20,'产量记录','/prod/yield','yield/list','TrendCharts','M','yield:list',4,0,'2025-12-15 09:00:00'),

(30,0,'环境监测','/env',NULL,'Sunny','D','',4,0,'2025-12-15 09:00:00'),
(31,30,'实时数据','/env/realtime','env/realtime','DataLine','M','env:realtime',1,0,'2025-12-15 09:00:00'),
(32,30,'历史趋势','/env/history','env/history','TrendCharts','M','env:history',2,0,'2025-12-15 09:00:00'),
(33,30,'异常报警','/env/alert','env/alert','Warning','M','alert:list',3,0,'2025-12-15 09:00:00'),

(40,0,'数据分析','/analysis',NULL,'PieChart','D','',5,0,'2025-12-15 09:00:00'),
(41,40,'产量预测','/analysis/predict','analysis/predict','DataAnalysis','M','analysis:predict',1,0,'2025-12-15 09:00:00'),
(42,40,'环境-产量关联','/analysis/relate','analysis/relate','Connection','M','analysis:relate',2,0,'2025-12-15 09:00:00'),
(43,40,'分析报告','/analysis/report','analysis/report','Document','M','analysis:report',3,0,'2025-12-15 09:00:00'),

(50,0,'公告通知','/notice/list','notice/list','Bell','M','notice:list',6,0,'2025-12-15 09:00:00'),

(60,0,'系统管理','/system',NULL,'Setting','D','',7,0,'2025-12-15 09:00:00'),
(61,60,'用户管理','/system/user','system/user','User','M','user:list',1,0,'2025-12-15 09:00:00'),
(62,60,'角色管理','/system/role','system/role','UserFilled','M','role:list',2,0,'2025-12-15 09:00:00'),
(63,60,'菜单管理','/system/menu','system/menu','Menu','M','menu:list',3,1,'2025-12-15 09:00:00'); -- hidden=1 前端隐藏

-- 角色-菜单关联
-- ADMIN 拥有全部菜单
INSERT INTO sys_role_menu(role_id,menu_id) SELECT 1,id FROM sys_menu;
-- MANAGER 拥有除系统管理外所有
INSERT INTO sys_role_menu(role_id,menu_id) SELECT 2,id FROM sys_menu WHERE id < 60;
-- FARMER 仅大棚/生产/环境/公告/工作台
INSERT INTO sys_role_menu(role_id,menu_id) SELECT 3,id FROM sys_menu WHERE id IN (1,10,11,12,20,21,22,23,24,30,31,32,33,50);

-- ============= 初始化用户 =============
-- BCrypt 密码: 123456 -> $2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha
INSERT INTO sys_user(id,username,password,nickname,phone,email,gender,intro,status,create_time) VALUES
(1,'admin','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','超级管理员','13800000000','admin@farm.com',1,'系统管理员',1,'2025-12-15 09:00:00'),
(2,'manager','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','张经理','13800000001','manager@farm.com',1,'基地负责人',1,'2025-12-18 09:30:00'),
(3,'farmer','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','李种植','13800000002','farmer@farm.com',1,'一线种植员',1,'2025-12-20 14:20:00'),
(4,'wangwu','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','王五','13800000003','wangwu@farm.com',1,'',1,'2025-12-25 16:00:00'),
(5,'zhaoliu','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','赵六','13800000004','zhaoliu@farm.com',2,'',1,'2026-01-05 10:30:00'),
(6,'sunqi','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','孙七','13800000005','sunqi@farm.com',2,'',1,'2026-01-12 11:00:00'),
(7,'zhouba','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','周八','13800000006','zhouba@farm.com',1,'',0,'2026-01-20 15:30:00'),
(8,'wujiu','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','吴九','13800000007','wujiu@farm.com',1,'',1,'2026-02-01 09:00:00'),
(9,'zhengshi','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','郑十','13800000008','zhengshi@farm.com',2,'',1,'2026-02-10 10:00:00'),
(10,'liuyi','$2b$10$yuiWD9k7hbmEQpNWQtaGt.pd2XNa8WabRyYbVqflvEdR4UQK4zAha','刘一','13800000009','liuyi@farm.com',1,'',1,'2026-03-01 08:30:00');

INSERT INTO sys_user_role(user_id,role_id) VALUES
(1,1),(2,2),(3,3),(4,3),(5,3),(6,3),(7,3),(8,2),(9,3),(10,3);

-- ============= 大棚 =============
INSERT INTO t_greenhouse(id,code,name,location,area,type,leader,status,cover,remark,create_time) VALUES
(1,'GH001','1号智能温室','榆林市农业园区A区',1200.50,'玻璃温室','张经理',1,NULL,'示范温室','2025-12-16 09:00:00'),
(2,'GH002','2号番茄连栋棚','榆林市农业园区A区',2400.00,'连栋温室','张经理',1,NULL,'番茄主产','2025-12-18 10:00:00'),
(3,'GH003','3号草莓塑料棚','榆林市农业园区B区',800.00,'塑料温室','李种植',1,NULL,'草莓季节','2025-12-22 09:30:00'),
(4,'GH004','4号黄瓜日光温室','榆林市农业园区B区',1500.00,'日光温室','王五',1,NULL,'冬春黄瓜','2026-01-04 11:00:00'),
(5,'GH005','5号叶菜玻璃温室','榆林市农业园区C区',1000.00,'玻璃温室','赵六',3,NULL,'维护中','2026-01-15 14:00:00'),
(6,'GH006','6号瓜果连栋棚','榆林市农业园区C区',2000.00,'连栋温室','孙七',1,NULL,'瓜果','2026-02-02 10:00:00'),
(7,'GH007','7号花卉日光温室','榆林市农业园区D区',900.00,'日光温室','吴九',2,NULL,'已停用','2026-02-20 09:00:00'),
(8,'GH008','8号育苗连栋棚','榆林市农业园区D区',600.00,'连栋温室','郑十',1,NULL,'育苗专用','2026-03-05 11:30:00');

-- ============= 设备 =============
INSERT INTO t_device(id,code,greenhouse_id,name,type,brand,image,install_time,status,remark,create_time) VALUES
(1,'DEV001',1,'温度传感器A','温度','拓普','/api/file/device/dev1.png','2025-12-20',1,'','2025-12-20 09:00:00'),
(2,'DEV002',1,'湿度传感器A','湿度','拓普',NULL,'2025-12-20',1,'','2025-12-20 09:05:00'),
(3,'DEV003',1,'光照传感器A','光照','汉威',NULL,'2025-12-20',1,'','2025-12-20 09:10:00'),
(4,'DEV004',1,'CO2传感器A','CO2','汉威',NULL,'2025-12-20',1,'','2025-12-20 09:15:00'),
(5,'DEV005',2,'温度传感器B','温度','拓普',NULL,'2025-12-22',1,'','2025-12-22 10:00:00'),
(6,'DEV006',2,'湿度传感器B','湿度','拓普',NULL,'2025-12-22',1,'','2025-12-22 10:05:00'),
(7,'DEV007',2,'风机控制器','控制器','建大仁科',NULL,'2025-12-23',1,'','2025-12-23 14:00:00'),
(8,'DEV008',3,'土壤湿度A','土壤','建大仁科',NULL,'2026-01-02',1,'','2026-01-02 11:00:00'),
(9,'DEV009',3,'温度C','温度','拓普',NULL,'2026-01-02',2,'离线','2026-01-02 11:30:00'),
(10,'DEV010',4,'温度D','温度','拓普',NULL,'2026-01-15',1,'','2026-01-15 09:00:00'),
(11,'DEV011',4,'湿度D','湿度','拓普',NULL,'2026-01-15',1,'','2026-01-15 09:30:00'),
(12,'DEV012',5,'光照E','光照','汉威',NULL,'2026-01-20',3,'故障维修中','2026-01-20 10:00:00'),
(13,'DEV013',6,'CO2 F','CO2','汉威',NULL,'2026-02-05',1,'','2026-02-05 11:00:00'),
(14,'DEV014',6,'温度F','温度','拓普',NULL,'2026-02-05',1,'','2026-02-05 11:10:00'),
(15,'DEV015',8,'温度H','温度','拓普',NULL,'2026-03-08',1,'','2026-03-08 14:00:00');

-- ============= 作物 =============
INSERT INTO t_crop(id,name,variety,grow_days,temp_min,temp_max,humi_min,humi_max,light_min,light_max,cover,key_points,create_time) VALUES
(1,'番茄','大红一号',120,15,28,55,80,15000,40000,NULL,'保持夜间温度不低于12℃；定期摘心','2025-12-16 09:00:00'),
(2,'草莓','红颜',100,10,25,60,85,8000,30000,NULL,'分株后及时浇水；防霜冻','2025-12-20 10:00:00'),
(3,'黄瓜','津优35',90,18,30,65,85,12000,35000,NULL,'吊蔓栽培；及时落蔓','2026-01-05 09:00:00'),
(4,'生菜','奶油生菜',45,12,22,60,80,5000,20000,NULL,'低温短日照；防抽薹','2026-01-12 11:00:00'),
(5,'辣椒','螺丝椒',110,18,30,55,80,10000,30000,NULL,'坐果后增施钾肥','2026-02-01 10:00:00'),
(6,'西瓜','甜王',95,22,32,55,75,18000,45000,NULL,'人工辅助授粉；控制坐果数量','2026-02-15 09:00:00'),
(7,'白菜','春优2号',60,8,22,60,85,8000,25000,NULL,'低温春化要充分','2026-03-01 11:00:00');

-- ============= 种植计划 =============
INSERT INTO t_plan(id,code,greenhouse_id,crop_id,name,start_date,end_date,leader,status,expect_yield,remark,create_time) VALUES
(1,'PLAN001',1,1,'1号棚冬季番茄','2026-01-01','2026-04-30','张经理',2,3500.00,'第一季','2025-12-28 10:00:00'),
(2,'PLAN002',2,1,'2号棚春季番茄','2026-02-15','2026-06-15','张经理',2,7000.00,'第二季','2026-02-10 09:30:00'),
(3,'PLAN003',3,2,'3号棚草莓','2026-01-05','2026-04-15','李种植',3,1200.00,'已结束','2026-01-02 10:00:00'),
(4,'PLAN004',4,3,'4号棚黄瓜','2026-01-20','2026-04-20','王五',2,4500.00,'','2026-01-16 11:00:00'),
(5,'PLAN005',6,5,'6号棚螺丝椒','2026-03-01','2026-06-30','孙七',2,3200.00,'','2026-02-25 09:00:00'),
(6,'PLAN006',8,7,'8号棚春白菜','2026-03-10','2026-05-10','郑十',2,1800.00,'','2026-03-08 10:00:00'),
(7,'PLAN007',1,4,'1号棚补种生菜','2026-05-10','2026-06-25','张经理',1,800.00,'待开始','2026-04-15 14:00:00'),
(8,'PLAN008',5,4,'5号棚生菜(取消)','2026-02-01','2026-03-15','赵六',4,500.00,'温室维护取消','2026-01-25 09:00:00');

-- ============= 施肥记录 =============
INSERT INTO t_fertilize(id,plan_id,fert_name,fert_type,dosage,method,operator,fert_time,effect,attach,create_time) VALUES
(1,1,'复合肥','基肥',50.00,'撒施','李种植','2026-01-02 09:00:00','长势良好',NULL,'2026-01-02 09:30:00'),
(2,1,'尿素','追肥',15.00,'冲施','李种植','2026-01-25 14:00:00','叶色深绿',NULL,'2026-01-25 14:30:00'),
(3,1,'磷酸二氢钾','叶面肥',2.50,'喷施','李种植','2026-02-15 10:00:00','果实膨大',NULL,'2026-02-15 10:30:00'),
(4,2,'有机肥','基肥',200.00,'撒施','王五','2026-02-12 09:00:00','土壤疏松',NULL,'2026-02-12 09:30:00'),
(5,2,'复合肥','追肥',30.00,'冲施','王五','2026-03-05 14:00:00','',NULL,'2026-03-05 14:30:00'),
(6,3,'有机肥','基肥',150.00,'撒施','李种植','2026-01-04 08:00:00','',NULL,'2026-01-04 08:30:00'),
(7,3,'钾肥','追肥',10.00,'冲施','李种植','2026-02-10 10:00:00','果实增大',NULL,'2026-02-10 10:30:00'),
(8,4,'复合肥','基肥',60.00,'撒施','王五','2026-01-19 09:00:00','',NULL,'2026-01-19 09:30:00'),
(9,4,'尿素','追肥',20.00,'冲施','王五','2026-02-25 14:00:00','',NULL,'2026-02-25 14:30:00'),
(10,4,'磷酸二氢钾','叶面肥',3.00,'喷施','王五','2026-03-20 10:00:00','',NULL,'2026-03-20 10:30:00'),
(11,5,'有机肥','基肥',180.00,'撒施','孙七','2026-02-28 09:00:00','',NULL,'2026-02-28 09:30:00'),
(12,5,'复合肥','追肥',25.00,'冲施','孙七','2026-03-25 14:00:00','',NULL,'2026-03-25 14:30:00'),
(13,6,'有机肥','基肥',120.00,'撒施','郑十','2026-03-09 09:00:00','',NULL,'2026-03-09 09:30:00'),
(14,6,'尿素','追肥',12.00,'冲施','郑十','2026-04-05 14:00:00','',NULL,'2026-04-05 14:30:00');

-- ============= 产量记录 =============
INSERT INTO t_yield(id,plan_id,harvest_date,weight,quality,recorder,remark,create_time) VALUES
(1,1,'2026-03-10',280.00,'优','李种植','第一茬','2026-03-10 17:00:00'),
(2,1,'2026-03-20',320.50,'良','李种植','','2026-03-20 17:00:00'),
(3,1,'2026-03-30',410.00,'优','李种植','','2026-03-30 17:00:00'),
(4,1,'2026-04-08',380.00,'优','李种植','','2026-04-08 17:00:00'),
(5,1,'2026-04-18',420.00,'良','李种植','','2026-04-18 17:00:00'),
(6,3,'2026-02-15',150.00,'优','李种植','早春','2026-02-15 17:00:00'),
(7,3,'2026-03-01',180.50,'优','李种植','','2026-03-01 17:00:00'),
(8,3,'2026-03-15',200.00,'良','李种植','','2026-03-15 17:00:00'),
(9,3,'2026-03-30',220.00,'优','李种植','','2026-03-30 17:00:00'),
(10,3,'2026-04-12',160.00,'合格','李种植','尾季','2026-04-12 17:00:00'),
(11,4,'2026-03-15',350.00,'优','王五','','2026-03-15 17:00:00'),
(12,4,'2026-03-28',380.00,'良','王五','','2026-03-28 17:00:00'),
(13,4,'2026-04-10',420.00,'优','王五','','2026-04-10 17:00:00'),
(14,2,'2026-04-15',520.00,'优','张经理','春茄第一茬','2026-04-15 17:00:00'),
(15,5,'2026-04-18',180.00,'优','孙七','','2026-04-18 17:00:00');

-- ============= 报警 =============
INSERT INTO t_alert(id,greenhouse_id,metric,value,threshold,level,status,occur_time,handler,handle_time,remark,create_time) VALUES
(1,1,'temperature',36.50,'15-28',1,1,'2026-01-15 13:25:00','李种植','2026-01-15 13:40:00','开通风','2026-01-15 13:25:00'),
(2,1,'humidity',92.00,'55-80',2,1,'2026-01-22 06:30:00','李种植','2026-01-22 07:00:00','除湿启动','2026-01-22 06:30:00'),
(3,2,'co2',280.00,'350-1500',2,1,'2026-02-18 10:10:00','张经理','2026-02-18 10:30:00','补CO2','2026-02-18 10:10:00'),
(4,3,'temperature',8.00,'10-25',1,1,'2026-02-22 03:45:00','李种植','2026-02-22 04:30:00','加温','2026-02-22 03:45:00'),
(5,4,'humidity',45.00,'65-85',3,0,'2026-03-12 11:00:00',NULL,NULL,'','2026-03-12 11:00:00'),
(6,4,'light',2500.00,'12000-35000',2,0,'2026-03-25 16:20:00',NULL,NULL,'阴雨','2026-03-25 16:20:00'),
(7,6,'temperature',31.50,'18-30',2,1,'2026-04-05 13:30:00','孙七','2026-04-05 13:45:00','遮阳','2026-04-05 13:30:00'),
(8,8,'co2',1620.00,'350-1500',1,0,'2026-04-15 09:50:00',NULL,NULL,'通风','2026-04-15 09:50:00'),
(9,1,'temperature',29.20,'15-28',3,0,'2026-04-18 14:30:00',NULL,NULL,'','2026-04-18 14:30:00'),
(10,2,'humidity',88.50,'55-80',3,1,'2026-04-19 08:00:00','张经理','2026-04-19 08:20:00','已通风','2026-04-19 08:00:00');

-- ============= 公告 =============
INSERT INTO t_notice(id,title,content,publisher,top,cover,create_time) VALUES
(1,'设施农业平台正式上线','<p>各位同事，平台正式上线，欢迎使用！</p>','超级管理员',1,NULL,'2026-01-10 09:00:00'),
(2,'1月份大棚生产例会通知','<p>1月20日下午2点会议室开会。</p>','超级管理员',0,NULL,'2026-01-18 10:00:00'),
(3,'低温寒潮预警','<p>未来三天将有寒潮，请做好保温措施。</p>','张经理',1,NULL,'2026-02-22 08:30:00'),
(4,'春季种植计划申报','<p>请各负责人于3月10日前提交春季种植计划。</p>','超级管理员',0,NULL,'2026-03-01 09:30:00'),
(5,'设备维护通知','<p>5号大棚光照传感器维护中。</p>','张经理',0,NULL,'2026-03-15 14:00:00'),
(6,'4月份生产例会','<p>4月22日下午2点。</p>','超级管理员',0,NULL,'2026-04-15 11:00:00');

-- ============= 环境数据（多大棚多日） =============
-- 为大棚 1,2,3,4,6,8 在过去 14 天每天生成 4 条数据 (每6小时一条)
INSERT INTO t_env_data(greenhouse_id,ts,temperature,humidity,light,co2,soil)
SELECT g.id, t.ts,
       ROUND(20 + RAND()*8 + IF(HOUR(t.ts) BETWEEN 11 AND 15, 4, 0), 2),
       ROUND(60 + RAND()*20, 2),
       FLOOR(IF(HOUR(t.ts) BETWEEN 7 AND 18, 15000 + RAND()*20000, 200 + RAND()*500)),
       FLOOR(400 + RAND()*600),
       ROUND(40 + RAND()*30, 2)
FROM (SELECT 1 id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 6 UNION SELECT 8) g
JOIN (
    SELECT DATE_SUB(NOW(), INTERVAL n HOUR) AS ts FROM (
        SELECT a.N + b.N*10 + c.N*100 AS n FROM
        (SELECT 0 N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
        (SELECT 0 N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
        (SELECT 0 N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3) c
    ) num WHERE n < 336 AND n % 6 = 0
) t;
