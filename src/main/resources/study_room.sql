-- 创建数据库
CREATE DATABASE IF NOT EXISTS study_room DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE study_room;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role` tinyint(1) NOT NULL DEFAULT '0' COMMENT '角色 0:普通用户 1:管理员',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除 0:未删除 1:已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 座位表
CREATE TABLE IF NOT EXISTS `seat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `seat_code` varchar(20) NOT NULL COMMENT '座位编号',
  `row_num` int(11) NOT NULL COMMENT '行坐标',
  `col_num` int(11) NOT NULL COMMENT '列坐标',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '状态 0:可用 1:维修中 2:已停用',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除 0:未删除 1:已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_seat_code` (`seat_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位表';

-- 预约表
CREATE TABLE IF NOT EXISTS `reservation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `seat_id` bigint(20) NOT NULL COMMENT '座位ID',
  `seat_code` varchar(20) NOT NULL COMMENT '座位编号',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '状态 0:预约中 1:已完成 2:已取消',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除 0:未删除 1:已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_seat_id` (`seat_id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_end_time` (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 初始数据
-- 添加管理员账号
INSERT INTO `user` (`username`, `password`, `name`, `email`, `phone`, `role`, `create_time`, `update_time`, `is_deleted`)
VALUES ('admin', 'admin123', '管理员', 'admin@example.com', '13800000000', 1, NOW(), NOW(), 0);

-- 添加普通用户账号
INSERT INTO `user` (`username`, `password`, `name`, `email`, `phone`, `role`, `create_time`, `update_time`, `is_deleted`)
VALUES ('user1', 'user123', '张三', 'user1@example.com', '13900000001', 0, NOW(), NOW(), 0);

-- 添加座位数据
INSERT INTO `seat` (`seat_code`, `row_num`, `col_num`, `status`, `is_deleted`) VALUES 
('A1', 0, 0, 0, 0),
('A2', 0, 1, 0, 0),
('A3', 0, 2, 0, 0),
('A4', 0, 3, 0, 0),
('A5', 0, 4, 0, 0),
('A6', 0, 5, 0, 0),
('A7', 0, 6, 0, 0),
('A8', 0, 7, 0, 0),
('B1', 1, 0, 0, 0),
('B2', 1, 1, 0, 0),
('B3', 1, 2, 0, 0),
('B4', 1, 3, 0, 0),
('B5', 1, 4, 0, 0),
('B6', 1, 5, 0, 0),
('B7', 1, 6, 0, 0),
('B8', 1, 7, 0, 0),
('C1', 2, 0, 0, 0),
('C2', 2, 1, 0, 0),
('C3', 2, 2, 0, 0),
('C4', 2, 3, 0, 0),
('C5', 2, 4, 0, 0),
('C6', 2, 5, 0, 0),
('C7', 2, 6, 0, 0),
('C8', 2, 7, 0, 0),
('D1', 3, 0, 0, 0),
('D2', 3, 1, 0, 0),
('D3', 3, 2, 0, 0),
('D4', 3, 3, 0, 0),
('D5', 3, 4, 0, 0),
('D6', 3, 5, 0, 0),
('D7', 3, 6, 0, 0),
('D8', 3, 7, 0, 0),
('E1', 4, 0, 0, 0),
('E2', 4, 1, 0, 0),
('E3', 4, 2, 0, 0),
('E4', 4, 3, 0, 0),
('E5', 4, 4, 0, 0),
('E6', 4, 5, 0, 0),
('E7', 4, 6, 0, 0),
('E8', 4, 7, 0, 0),
('F1', 5, 0, 0, 0),
('F2', 5, 1, 0, 0),
('F3', 5, 2, 0, 0),
('F4', 5, 3, 0, 0),
('F5', 5, 4, 0, 0),
('F6', 5, 5, 0, 0),
('F7', 5, 6, 0, 0),
('F8', 5, 7, 0, 0),
('G1', 6, 0, 0, 0),
('G2', 6, 1, 0, 0),
('G3', 6, 2, 0, 0),
('G4', 6, 3, 0, 0),
('G5', 6, 4, 0, 0),
('G6', 6, 5, 0, 0),
('G7', 6, 6, 0, 0),
('G8', 6, 7, 0, 0),
('H1', 7, 0, 0, 0),
('H2', 7, 1, 0, 0),
('H3', 7, 2, 0, 0),
('H4', 7, 3, 0, 0),
('H5', 7, 4, 0, 0),
('H6', 7, 5, 0, 0),
('H7', 7, 6, 0, 0),
('H8', 7, 7, 0, 0); 