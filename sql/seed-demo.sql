-- 演示数据：3 个账号，密码均为 123456（PBKDF2-HMAC-SHA256 加盐）
-- 需先执行 sql/schema.sql（会插入 4 个角色和“阳光社区”）
USE community_aid;

INSERT INTO sys_user (username, password_hash, salt, real_name, phone, status) VALUES
  ('admin',    'Ko/XP24WmavVtPyfRwdgZ7A61vwYm8+S6XLJvEa5+ks=', 'JgOteXo4OkvkhmQeWwiI6A==', '管理员', '13800000000', 1),
  ('zhangsan', '2TfsXU04F5MOd40VQ90AW9lXBzr+qqxFPTwK6DG3OdM=', 'w8IQCatoX1/b3+88K5CjCw==', '张三',   '13800001024', 1),
  ('lisi',     '2D5Bsm9iNGy9JakD7uMTolHsAqCoLzmL1P6j/nQ5wsM=', 'hm+slQwpVP9zoXJ5cVm1AA==', '李四',   '13900002048', 1)
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  salt = VALUES(salt),
  real_name = VALUES(real_name),
  phone = VALUES(phone),
  status = VALUES(status);

-- 角色：admin → admin；zhangsan → resident；lisi → resident + volunteer
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'admin'
WHERE u.username = 'admin'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'resident'
WHERE u.username IN ('zhangsan', 'lisi')
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'volunteer'
WHERE u.username = 'lisi'
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 居民档案
INSERT INTO resident_profile (user_id, community_id, identity_status, certification_status)
SELECT u.id, c.id, 1, 0
FROM sys_user u JOIN community c ON c.name = '阳光社区'
WHERE u.username = 'zhangsan'
ON DUPLICATE KEY UPDATE community_id = VALUES(community_id);

INSERT INTO resident_profile (user_id, community_id, identity_status, certification_status)
SELECT u.id, c.id, 3, 2
FROM sys_user u JOIN community c ON c.name = '阳光社区'
WHERE u.username = 'lisi'
ON DUPLICATE KEY UPDATE community_id = VALUES(community_id), identity_status = VALUES(identity_status);

-- 李四的志愿者资质（已通过）
INSERT INTO volunteer_qualification (user_id, skills, service_area, available_time, audit_status, credit_score)
SELECT u.id, 'IT维修,课业辅导', '阳光社区', '周末', 2, 100
FROM sys_user u WHERE u.username = 'lisi'
ON DUPLICATE KEY UPDATE skills = VALUES(skills), audit_status = VALUES(audit_status);

-- 积分账户
INSERT INTO points_account (user_id, balance, total_earned, total_spent)
SELECT u.id, 100, 100, 0 FROM sys_user u
WHERE u.username IN ('admin', 'zhangsan', 'lisi')
ON DUPLICATE KEY UPDATE user_id = user_id;
