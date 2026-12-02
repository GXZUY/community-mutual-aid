-- 社区多元互助与志愿服务匹配平台 · 数据库建表脚本
-- MySQL 8.0 / utf8mb4
-- 说明：数据库名 community_aid 可按课程要求修改；本脚本只建表，不删除已有表。
-- 开发环境如需重建，请手动按依赖逆序 DROP。

CREATE DATABASE IF NOT EXISTS community_aid DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE community_aid;
SET NAMES utf8mb4;

-- 1. 社区
CREATE TABLE IF NOT EXISTS community (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '社区主键',
  name VARCHAR(64) NOT NULL COMMENT '社区名称',
  address VARCHAR(255) DEFAULT NULL COMMENT '社区地址',
  contact_name VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  contact_phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_community_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区';

-- 2. 用户
CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键',
  username VARCHAR(50) NOT NULL COMMENT '登录账号',
  password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
  salt VARCHAR(64) NOT NULL COMMENT '密码盐值',
  real_name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username),
  UNIQUE KEY uk_user_phone (phone),
  CONSTRAINT chk_user_status CHECK (status IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 3. 角色
CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色主键',
  role_code VARCHAR(32) NOT NULL COMMENT 'resident/volunteer/staff/admin',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  description VARCHAR(255) DEFAULT NULL COMMENT '角色说明',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

-- 4. 用户角色关联
CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
  PRIMARY KEY (user_id, role_id),
  KEY idx_user_role_role (role_id),
  CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

-- 5. 居民档案
CREATE TABLE IF NOT EXISTS resident_profile (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '档案主键',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  community_id BIGINT NOT NULL COMMENT '所属社区',
  identity_status TINYINT NOT NULL DEFAULT 1 COMMENT '1需求方 2志愿者 3双重',
  certification_status TINYINT NOT NULL DEFAULT 0 COMMENT '0未认证 1审核中 2已认证 3驳回',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_profile_user (user_id),
  KEY idx_profile_community (community_id),
  CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_profile_community FOREIGN KEY (community_id) REFERENCES community(id) ON DELETE RESTRICT,
  CONSTRAINT chk_profile_identity CHECK (identity_status IN (1,2,3)),
  CONSTRAINT chk_profile_cert CHECK (certification_status IN (0,1,2,3))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='居民档案';

-- 6. 志愿者资质
CREATE TABLE IF NOT EXISTS volunteer_qualification (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资质主键',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  skills VARCHAR(255) DEFAULT NULL COMMENT '技能标签',
  service_area VARCHAR(255) DEFAULT NULL COMMENT '可服务区域',
  available_time VARCHAR(255) DEFAULT NULL COMMENT '可服务时间',
  audit_status TINYINT NOT NULL DEFAULT 1 COMMENT '0未提交 1待审核 2通过 3驳回',
  credit_score INT NOT NULL DEFAULT 100 COMMENT '信用分',
  audited_by BIGINT DEFAULT NULL COMMENT '审核人',
  audited_at DATETIME DEFAULT NULL COMMENT '审核时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_volunteer_user (user_id),
  KEY idx_volunteer_audit (audit_status),
  CONSTRAINT fk_volunteer_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_volunteer_auditor FOREIGN KEY (audited_by) REFERENCES sys_user(id) ON DELETE SET NULL,
  CONSTRAINT chk_volunteer_audit CHECK (audit_status IN (0,1,2,3)),
  CONSTRAINT chk_volunteer_credit CHECK (credit_score BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者资质';

-- 7. 需求工单
CREATE TABLE IF NOT EXISTS demand_order (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单主键',
  order_no VARCHAR(32) NOT NULL COMMENT '工单编号',
  requester_id BIGINT NOT NULL COMMENT '需求方ID',
  community_id BIGINT NOT NULL COMMENT '归属社区',
  demand_type TINYINT NOT NULL COMMENT '1助老助残 2技能互换 3跑腿代办',
  sub_type VARCHAR(50) DEFAULT NULL COMMENT '业务子类',
  urgency TINYINT NOT NULL DEFAULT 1 COMMENT '1普通 2紧急',
  title VARCHAR(120) NOT NULL COMMENT '需求标题',
  description TEXT NOT NULL COMMENT '需求描述',
  address VARCHAR(255) DEFAULT NULL COMMENT '服务地址',
  expected_time VARCHAR(100) DEFAULT NULL COMMENT '期望时间',
  points_reward INT NOT NULL DEFAULT 0 COMMENT '积分奖励',
  dispatch_channel TINYINT DEFAULT NULL COMMENT '1官方派单 2任务大厅 3回退派单',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0待审核 1审核通过 2已分流 3已接单 4服务中 5待评价 6待回访 7已完成 8已取消',
  volunteer_id BIGINT DEFAULT NULL COMMENT '接单志愿者',
  accepted_at DATETIME DEFAULT NULL COMMENT '接单时间',
  timeout_at DATETIME DEFAULT NULL COMMENT '大厅超时时间',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_status_community (status, community_id, urgency),
  KEY idx_order_requester (requester_id),
  KEY idx_order_volunteer (volunteer_id),
  CONSTRAINT fk_order_requester FOREIGN KEY (requester_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT fk_order_community FOREIGN KEY (community_id) REFERENCES community(id) ON DELETE RESTRICT,
  CONSTRAINT fk_order_volunteer FOREIGN KEY (volunteer_id) REFERENCES sys_user(id) ON DELETE SET NULL,
  CONSTRAINT chk_order_type CHECK (demand_type IN (1,2,3)),
  CONSTRAINT chk_order_urgency CHECK (urgency IN (1,2)),
  CONSTRAINT chk_order_channel CHECK (dispatch_channel IS NULL OR dispatch_channel IN (1,2,3)),
  CONSTRAINT chk_order_status CHECK (status BETWEEN 0 AND 8),
  CONSTRAINT chk_order_points CHECK (points_reward >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求工单';

-- 8. 工单状态流水
CREATE TABLE IF NOT EXISTS order_status_log (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水主键',
  order_id BIGINT NOT NULL COMMENT '工单ID',
  from_status TINYINT DEFAULT NULL COMMENT '原状态',
  to_status TINYINT NOT NULL COMMENT '新状态',
  operator_id BIGINT DEFAULT NULL COMMENT '操作人',
  action VARCHAR(32) NOT NULL COMMENT '动作',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  PRIMARY KEY (id),
  KEY idx_status_log_order_time (order_id, created_at),
  CONSTRAINT fk_status_log_order FOREIGN KEY (order_id) REFERENCES demand_order(id) ON DELETE CASCADE,
  CONSTRAINT fk_status_log_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单状态流水';

-- 9. 服务记录
CREATE TABLE IF NOT EXISTS service_record (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录主键',
  order_id BIGINT NOT NULL COMMENT '工单ID',
  volunteer_id BIGINT NOT NULL COMMENT '志愿者ID',
  start_time DATETIME NOT NULL COMMENT '服务开始',
  end_time DATETIME DEFAULT NULL COMMENT '服务结束',
  content VARCHAR(1000) DEFAULT NULL COMMENT '服务内容摘要',
  confirmed TINYINT NOT NULL DEFAULT 0 COMMENT '0未确认 1已确认',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_service_order (order_id),
  KEY idx_service_volunteer (volunteer_id),
  CONSTRAINT fk_service_order FOREIGN KEY (order_id) REFERENCES demand_order(id) ON DELETE CASCADE,
  CONSTRAINT fk_service_volunteer FOREIGN KEY (volunteer_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT chk_service_time CHECK (end_time IS NULL OR end_time >= start_time),
  CONSTRAINT chk_service_confirmed CHECK (confirmed IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务记录';

-- 10. 双向评价
CREATE TABLE IF NOT EXISTS review (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价主键',
  order_id BIGINT NOT NULL COMMENT '工单ID',
  reviewer_id BIGINT NOT NULL COMMENT '评价人',
  reviewee_id BIGINT NOT NULL COMMENT '被评价人',
  direction VARCHAR(3) NOT NULL COMMENT 'D2V/V2D',
  score TINYINT NOT NULL COMMENT '1-5分',
  content VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_review_order_direction_reviewer (order_id, direction, reviewer_id),
  KEY idx_review_reviewee (reviewee_id),
  CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES demand_order(id) ON DELETE CASCADE,
  CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT chk_review_direction CHECK (direction IN ('D2V','V2D')),
  CONSTRAINT chk_review_score CHECK (score BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='双向评价';

-- 11. 积分账户
CREATE TABLE IF NOT EXISTS points_account (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '账户主键',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  balance INT NOT NULL DEFAULT 0 COMMENT '可用积分',
  total_earned INT NOT NULL DEFAULT 0 COMMENT '累计获得',
  total_spent INT NOT NULL DEFAULT 0 COMMENT '累计消耗',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_points_user (user_id),
  CONSTRAINT fk_points_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT chk_points_balance CHECK (balance >= 0),
  CONSTRAINT chk_points_earned CHECK (total_earned >= 0),
  CONSTRAINT chk_points_spent CHECK (total_spent >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分账户';

-- 12. 积分流水
CREATE TABLE IF NOT EXISTS points_transaction (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水主键',
  account_id BIGINT NOT NULL COMMENT '账户ID',
  change_type TINYINT NOT NULL COMMENT '1获得 2消耗 3冻结 4解冻',
  amount INT NOT NULL COMMENT '变动数量',
  order_id BIGINT DEFAULT NULL COMMENT '关联工单',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  PRIMARY KEY (id),
  KEY idx_points_tx_account_time (account_id, created_at),
  KEY idx_points_tx_order (order_id),
  CONSTRAINT fk_points_tx_account FOREIGN KEY (account_id) REFERENCES points_account(id) ON DELETE CASCADE,
  CONSTRAINT fk_points_tx_order FOREIGN KEY (order_id) REFERENCES demand_order(id) ON DELETE SET NULL,
  CONSTRAINT chk_points_tx_type CHECK (change_type IN (1,2,3,4)),
  CONSTRAINT chk_points_tx_amount CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水';

-- 13. 志愿活动
CREATE TABLE IF NOT EXISTS volunteer_activity (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动主键',
  community_id BIGINT NOT NULL COMMENT '所属社区',
  title VARCHAR(120) NOT NULL COMMENT '活动名称',
  start_time DATETIME NOT NULL COMMENT '开始时间',
  end_time DATETIME DEFAULT NULL COMMENT '结束时间',
  location VARCHAR(255) DEFAULT NULL COMMENT '活动地点',
  recruit_count INT NOT NULL DEFAULT 0 COMMENT '招募人数',
  content TEXT COMMENT '活动内容',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0草稿 1报名中 2进行中 3已结束',
  publisher_id BIGINT NOT NULL COMMENT '发布人',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_activity_community_time (community_id, start_time),
  CONSTRAINT fk_activity_community FOREIGN KEY (community_id) REFERENCES community(id) ON DELETE RESTRICT,
  CONSTRAINT fk_activity_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT chk_activity_time CHECK (end_time IS NULL OR end_time >= start_time),
  CONSTRAINT chk_activity_status CHECK (status IN (0,1,2,3)),
  CONSTRAINT chk_activity_recruit CHECK (recruit_count >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动';

-- 14. 活动报名
CREATE TABLE IF NOT EXISTS activity_signup (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '报名主键',
  activity_id BIGINT NOT NULL COMMENT '活动ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1已报名 2已签到 3已取消',
  signup_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  checkin_at DATETIME DEFAULT NULL COMMENT '签到时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_signup_activity_user (activity_id, user_id),
  KEY idx_signup_user (user_id),
  CONSTRAINT fk_signup_activity FOREIGN KEY (activity_id) REFERENCES volunteer_activity(id) ON DELETE CASCADE,
  CONSTRAINT fk_signup_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT chk_signup_status CHECK (status IN (1,2,3))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名';

-- 15. 操作日志
CREATE TABLE IF NOT EXISTS operation_log (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  user_id BIGINT DEFAULT NULL COMMENT '操作人',
  role_code VARCHAR(32) DEFAULT NULL COMMENT '操作时角色',
  action VARCHAR(64) NOT NULL COMMENT '动作',
  target_type VARCHAR(32) DEFAULT NULL COMMENT '对象类型',
  target_id BIGINT DEFAULT NULL COMMENT '对象ID',
  detail TEXT COMMENT '详情（JSON，脱敏）',
  ip VARCHAR(45) DEFAULT NULL COMMENT '客户端IP',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (id),
  KEY idx_oplog_user_time (user_id, created_at),
  CONSTRAINT fk_oplog_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- 基础数据：4 个持久化角色（游客不落库）
INSERT INTO sys_role (role_code, role_name, description) VALUES
  ('resident', '需求方', '注册后默认身份，可发布需求、评价、查看积分'),
  ('volunteer', '志愿者', '认证后获得，可抢单/接派单、填写服务记录'),
  ('staff', '社区工作人员', '审核需求、分流派单、审核志愿者、回访、统计'),
  ('admin', '管理员', '用户/角色/权限、基础数据、操作日志、系统配置')
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), description = VALUES(description);

-- 可选示例社区
INSERT INTO community (name, address, contact_name, contact_phone)
VALUES ('阳光社区', '阳光路 1 号', '王芳', '010-00000000')
ON DUPLICATE KEY UPDATE address = VALUES(address);
