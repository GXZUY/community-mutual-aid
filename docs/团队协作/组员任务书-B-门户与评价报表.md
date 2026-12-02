# 组员任务书 · 组员B

- 角色：组员（30%）
- 分支：`feature/portal-review-report`（从 `dev` 拉）
- 合并目标：`dev`，由组长评审后合并

## 1. 你负责什么

| 模块 | 内容 |
|---|---|
| 门户展示端 | 首页、任务大厅列表、需求详情（只读展示） |
| 双向评价 | D2V / V2D 评价、评价列表、回访展示 |
| 积分展示 | 我的积分、积分流水、兑换记录（展示与 P1 兑换） |
| 志愿活动 | 活动列表、报名/签到（P1） |
| 统计报表 | 管理端 KPI、社区工单量、分流比例、ECharts 图表 |

## 2. 你负责的表

**可写：**
- `review`：D2V/V2D 评价
- `points_transaction`：兑换/冻结/解冻流水（通过积分服务，不直接改余额）
- `volunteer_activity`、`activity_signup`：活动与报名（P1）

**只读：**
- `demand_order`（列表/详情/统计）
- `service_record`（展示/确认状态）
- `points_account`（余额/累计）
- `sys_user`、`community`（展示用户名/社区名）

**不要动：** `demand_order` 的状态机、抢单、派单、`order_status_log`、`volunteer_qualification` 审核、`operation_log`。

## 3. 你负责的接口

见 `接口清单.md`：
- GET `/portal/hall`（只读列表，与组员A共用）
- POST `/portal/orders/{id}/reviews`、GET `/portal/orders/{id}/reviews`
- GET `/portal/points`、GET `/portal/points/transactions`
- POST `/portal/points/exchange`（P1）
- GET `/portal/activities`、POST `/portal/activities/{id}/signup`（P1）
- GET `/admin/reports/overview`
- GET `/admin/points/redemptions`、POST `/admin/points/redemptions/{id}/audit`（P1）

## 4. 你负责的文件（建议）

```text
com.community.controller.portal:
  ReviewServlet.java       /portal/orders/*/reviews
  PointsServlet.java       /portal/points
  ActivityServlet.java     /portal/activities
com.community.controller.admin:
  ReportServlet.java       /admin/reports
  AdminPointsServlet.java  /admin/points
com.community.service:
  ReviewService.java
  PointsQueryService.java
  ReportService.java
  ActivityService.java
com.community.dao:
  ReviewDao.java
  PointsTransactionDao.java
  ReportDao.java
  VolunteerActivityDao.java
  ActivitySignupDao.java
JSP:
  webapp/WEB-INF/views/portal/home.jsp
  webapp/WEB-INF/views/portal/hall-list.jsp
  webapp/WEB-INF/views/portal/review.jsp
  webapp/WEB-INF/views/portal/points.jsp
  webapp/WEB-INF/views/admin/report.jsp
  webapp/WEB-INF/views/admin/points.jsp
静态资源:
  webapp/static/css、js、echarts.min.js（本地，不要 CDN）
```

## 5. 关键实现要求

1. **评价约束**：工单状态为 5/6 才能评价；同一 `(order_id, direction, reviewer_id)` 只能一条；D2V 由需求方评志愿者，V2D 由志愿者评需求方。
2. **积分只读展示**：`balance / total_earned / total_spent` 从 `points_account` 查；流水按时间倒序分页。
3. **兑换**：必须走事务 + `version` 乐观锁，先校验余额，写 `points_transaction`（change_type=2）再扣减；不允许直接 `UPDATE balance=balance-?` 不加锁。
4. **报表**：`/admin/reports/overview` 返回 KPI、社区工单量、分流比例；前端 ECharts 使用本地 `echarts.min.js`。
5. **权限**：报表/积分审核仅 staff/admin；普通用户只能看自己的积分与评价。

## 6. 验收标准

- [ ] 首页/大厅/详情页可访问，游客可浏览
- [ ] D2V/V2D 评价各一条，重复评价被拒
- [ ] 积分余额与流水一致，兑换不超扣
- [ ] 报表 KPI 与数据库统计一致，图表可显示
- [ ] 活动报名不重复（P1）
- [ ] `mvn clean package` 通过，Tomcat 部署后页面/接口正常

## 7. 不要碰

- `pom.xml`、`web.xml`（Filter 配置）、`common/*`、`filter/*`、`entity/*`
- 登录/注册、AuthFilter、DBUtil、Result、PageResult、JsonUtil
- 工单发布/审核/派单/抢单/状态机（组员A + 组长）
- 不要新增数据库字段或接口 URL

## 8. 给 AI 的提示词

使用 `AI开发提示词模板.md`：
1. 先发「通用系统提示词」
2. 再发「组员B专用提示词」
3. 附上 `schema.sql`、`接口清单.md`、本任务书
4. 先让 AI 出计划，确认后再写代码
