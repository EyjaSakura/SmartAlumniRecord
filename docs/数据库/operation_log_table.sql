-- ----------------------------
-- Table structure for tb_operation_log
-- 操作日志表：记录系统所有危险操作，供管理员审计查看
-- ----------------------------
DROP TABLE IF EXISTS `tb_operation_log`;
CREATE TABLE `tb_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `module` varchar(50) NOT NULL COMMENT '功能模块（如：用户管理、活动管理、权限管理）',
  `action` varchar(50) NOT NULL COMMENT '操作类型（如：新增、删除、修改、导出、登录、审核）',
  `description` varchar(255) DEFAULT NULL COMMENT '操作描述（支持SpEL表达式，如：删除用户：#{#userId}）',
  
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID（0表示系统/匿名）',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名/账号',
  `operator_ip` varchar(50) DEFAULT NULL COMMENT '操作IP地址',
  `operator_location` varchar(100) DEFAULT NULL COMMENT '操作地点（通过IP解析，可选）',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '浏览器/设备信息（User-Agent）',
  `device_type` varchar(20) DEFAULT NULL COMMENT '设备类型（WEB/MOBILE/TABLET）',
  `device_name` varchar(100) DEFAULT NULL COMMENT '设备名称（如：Chrome浏览器）',
  
  `request_url` varchar(255) DEFAULT NULL COMMENT '请求URL',
  `request_method` varchar(10) DEFAULT NULL COMMENT '请求方式（POST/PUT/DELETE/GET）',
  `request_params` text COMMENT '请求参数（JSON格式，注意敏感信息脱敏）',
  `response_result` text COMMENT '响应结果（JSON格式，仅记录关键信息或异常信息）',
  
  `status` tinyint DEFAULT 1 COMMENT '操作状态（1-成功，0-失败）',
  `error_msg` text COMMENT '错误信息（仅失败时记录）',
  `cost_time` bigint DEFAULT 0 COMMENT '耗时（毫秒）',
  
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_operator_id` (`operator_id` ASC) USING BTREE,
  INDEX `idx_module` (`module` ASC) USING BTREE,
  INDEX `idx_create_time` (`create_time` ASC) USING BTREE,
  INDEX `idx_status` (`status` ASC) USING BTREE,
  INDEX `idx_module_action` (`module` ASC, `action` ASC) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

