# 组员任务书 · 组员A

- 角色：组员（30%）
- 分支：`feature/hall-order`（从 `dev` 拉）
- 合并目标：`dev`，由组长评审后合并

## 1. 你负责什么

| 模块 | 内容 |
|---|---|
| 需求工单 | 发布需求、我的需求列表、工单详情、取消、确认完成 |
| 任务大厅 | 大厅列表（筛选/分页）、抢单（乐观锁） |
| 志愿者 | 志愿者认证申请、认证状态、身份切换 |
| 服务记录 | 志愿者填写服务起止时间与内容 |
| 管理端工单 | 工单条件检索、跨分页勾选、批量派单（与组长确认接口） |

## 2. 你负责的表

**可写：**
- `demand_order`：发布、查询、抢单、状态流转、version
- `resident_profile`：identity_status / certification_status
- `volunteer_qualification`：申请、审核状态（审核动作由 staff 调接口）
- `order_status_log`：每次状态变更写一条
- `service_record`：服务记录

**只读：** `sys_user`、`sys_role`、`sys_user_role`、`community`、`points_account`（抢单成功后由积分模块处理，不直接改）
**不要动：** `review`、`points_transaction`、`operation_log`（评价/积分/日志由组员B或组长负责）。

## 3. 你负责的接口

见 `接口清单.md`：
- POST `/portal/orders`
- GET `/portal/orders`、GET `/portal/orders/{id}`
- POST `/portal/orders/{id}/cancel`、POST `/portal/orders/{id}/confirm`
- GET `/portal/hall`、POST `/portal/hall/{id}/claim`
- POST `/portal/volunteer/apply`、GET `/portal/volunteer/status`、POST `/portal/identity/switch`
- POST `/portal/orders/{id}/service-record`
- GET `/admin/orders`、POST `/admin/orders/batch-dispatch`

## 4. 你负责的文件（建议）

```text
com.community.controller.portal:
  OrderServlet.java        /portal/orders
  HallServlet.java         /portal/hall
  VolunteerServlet.java    /portal/volunteer
  ServiceRecordServlet.java /portal/orders/*/service-record
com.community.controller.admin:
  AdminOrderServlet.java   /admin/orders（检索 + 批量）
com.community.service:
  OrderService.java
  HallService.java
  VolunteerService.java
com.community.dao:
  DemandOrderDao.java
  OrderStatusLogDao.java
  VolunteerQualificationDao.java
  ResidentProfileDao.java
  ServiceRecordDao.java
JSP:
  webapp/WEB-INF/views/portal/hall.jsp
  webapp/WEB-INF/views/portal/order-detail.jsp
  webapp/WEB-INF/views/portal/publish.jsp
  webapp/WEB-INF/views/portal/volunteer.jsp
  webapp/WEB-INF/views/admin/order-list.jsp
```

## 5. 关键实现要求

1. **发布分流**：`demand_type=1` 或 `urgency=2` → `dispatch_channel=1`（官方派单）；否则 `=2`（任务大厅）。审核通过后状态 1 → 2。
2. **抢单乐观锁**：
   ```sql
   UPDATE demand_order
   SET volunteer_id=?, status=3, accepted_at=NOW(), version=version+1
   WHERE id=? AND status=2 AND volunteer_id IS NULL AND version=?
   ```
   受影响行数 = 1 才算成功，否则返回 409。
3. **状态流水**：每次状态变更写 `order_status_log`，与主表同事务。
4. **权限**：只允许本人或 staff/admin 查看工单详情；抢单必须 volunteer 角色。
5. **分页**：使用 `LIMIT ?, ?`；列表返回 `PageResult`。

## 6. 验收标准

- [ ] 发布普通需求 → status=0，dispatch_channel=2；发布紧急/助老 → channel=1
- [ ] 审核通过后状态 1 → 2，大厅能看到
- [ ] 两个志愿者同时抢同一单，只有一个成功，另一个 409
- [ ] 我的需求只显示本人数据
- [ ] 服务记录只能由接单志愿者填写
- [ ] 管理端检索/批量派单可用
- [ ] `mvn clean package` 通过，Tomcat 部署后页面/接口正常

## 7. 不要碰

- `pom.xml`、`web.xml`（Filter 配置）、`common/*`、`filter/*`、`entity/*`
- 登录/注册、AuthFilter、DBUtil、Result、PageResult、JsonUtil
- 评价、积分结算、统计报表（组员B）
- 不要新增数据库字段或接口 URL

## 8. 给 AI 的提示词

使用 `AI开发提示词模板.md`：
1. 先发「通用系统提示词」
2. 再发「组员A专用提示词」
3. 附上 `schema.sql`、`接口清单.md`、本任务书
4. 先让 AI 出计划，确认后再写代码
