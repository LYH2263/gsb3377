SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS student_mgmt CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_mgmt;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    role ENUM('admin', 'user') NOT NULL DEFAULT 'user',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1:启用 0:禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 学生表
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    gender ENUM('男', '女') NOT NULL COMMENT '性别',
    age INT COMMENT '年龄',
    class_name VARCHAR(100) COMMENT '班级',
    major VARCHAR(100) COMMENT '专业',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '地址',
    enrollment_date DATE COMMENT '入学日期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1:在读 0:离校',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 初始管理员账号 (明文密码, 应用启动时自动升级为BCrypt; 首次登录也会自动升级)
INSERT INTO users (username, password, nickname, email, phone, role, status) VALUES
('admin', '123456', '系统管理员', 'admin@studentmgmt.com', '13800000000', 'admin', 1);

-- 初始普通用户
INSERT INTO users (username, password, nickname, email, phone, role, status) VALUES
('zhangsan', '123456', '张三', 'zhangsan@example.com', '13900000001', 'user', 1),
('lisi', '123456', '李四', 'lisi@example.com', '13900000002', 'user', 1);

-- 初始学生数据
INSERT INTO students (student_no, name, gender, age, class_name, major, phone, email, address, enrollment_date, status) VALUES
('2024001', '王小明', '男', 20, '计算机2401班', '计算机科学与技术', '15800000001', 'wxm@stu.edu.cn', '北京市海淀区', '2024-09-01', 1),
('2024002', '李小红', '女', 19, '计算机2401班', '计算机科学与技术', '15800000002', 'lxh@stu.edu.cn', '上海市浦东新区', '2024-09-01', 1),
('2024003', '张小强', '男', 21, '软件工程2401班', '软件工程', '15800000003', 'zxq@stu.edu.cn', '广州市天河区', '2024-09-01', 1),
('2024004', '赵小雪', '女', 20, '软件工程2401班', '软件工程', '15800000004', 'zxx@stu.edu.cn', '深圳市南山区', '2024-09-01', 1),
('2024005', '刘小伟', '男', 22, '信息安全2401班', '信息安全', '15800000005', 'lxw@stu.edu.cn', '成都市武侯区', '2024-09-01', 1),
('2024006', '陈小芳', '女', 19, '信息安全2401班', '信息安全', '15800000006', 'cxf@stu.edu.cn', '杭州市西湖区', '2024-09-01', 1),
('2024007', '杨小龙', '男', 20, '数据科学2401班', '数据科学与大数据技术', '15800000007', 'yxl@stu.edu.cn', '武汉市洪山区', '2024-09-01', 1),
('2024008', '周小丽', '女', 21, '数据科学2401班', '数据科学与大数据技术', '15800000008', 'zxl@stu.edu.cn', '南京市鼓楼区', '2024-09-01', 1),
('2023001', '黄小杰', '男', 22, '计算机2301班', '计算机科学与技术', '15800000009', 'hxj@stu.edu.cn', '重庆市渝北区', '2023-09-01', 1),
('2023002', '吴小燕', '女', 21, '计算机2301班', '计算机科学与技术', '15800000010', 'wxy@stu.edu.cn', '天津市和平区', '2023-09-01', 1);
