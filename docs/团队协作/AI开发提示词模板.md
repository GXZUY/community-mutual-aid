# AI 开发提示词模板

> 用法：每次把 **`schema.sql` + `接口清单.md` + 自己的任务书** 一起发给 AI，再粘贴下面的提示词。
> 先让 AI 输出「实现计划 + 文件清单」，确认没改字段/包名/接口后，再让它写完整代码。
> AI 生成的代码必须自己编译、部署、点页面验证，不能直接提交。

## 一、通用系统提示词（每次先发这段）

```text
你是 Java Web 开发助手。请严格遵守以下约束，不要自行发挥：

【技术栈】
- Java 8 语法（本机可能是 JDK 17，Maven 使用 <release>8</release> 编译）
- Servlet 3.1/4.0 + JSP + JavaBean + JDBC；Maven WAR；Tomcat 9；MySQL 8
- 禁止使用 Spring、SpringMVC、Spring Boot、MyBatis、Hibernate、Struts 等任何后端框架
- 允许的依赖：javax.servlet-api（provided）、gson、HikariCP、mysql-connector-j
- 前端：JSP + 原生 JS/jQuery + Bootstrap 5；不要引入前端框架工程

【数据库】
- 只能使用我提供的 schema.sql 中的表名、字段名、类型；不得新增/改名/删字段
- 所有 SQL 使用 PreparedStatement，禁止字符串拼接
- 写操作使用事务；抢单与积分使用乐观锁（version 字段）

【接口】
- 前台 URL 前缀 /portal/，管理端 /admin/
- 统一返回 JSON：{"code":0,"message":"success","data":...}
- 未登录 code=401，无权限 code=403，并发冲突 code=409
- Session 属性：LOGIN_USER（含 id/username/realName/roleCodes），不要自创别的登录态

【代码规范】
- 包名统一 com.community；公共类 Result/PageResult/DBUtil/JsonUtil 由组长提供，不要重复造
- 不要修改 pom.xml、web.xml、common/*、filter/*、entity/*；如需改动，先告诉我理由
- 密码使用 PBKDF2 加盐哈希；日志不打印密码
- 输出完整文件内容（文件路径 + 代码），不要伪代码；最后列出需要新增的依赖和验证步骤

【工作方式】
1. 先阅读我给的 schema.sql、接口清单、任务书；
2. 先输出：实现计划、要新增/修改的文件清单、用到的表与接口；
3. 我确认后，再按文件逐个输出完整代码；
4. 不要修改不属于我负责范围的文件。
```

## 二、第一次对话：只出计划（不要写代码）

```text
请先不要写代码。阅读我发的 schema.sql、接口清单和任务书，输出：
1. 你理解的模块范围（3–5 条）；
2. 要新增/修改的文件清单（按包路径列出）；
3. 每个接口对应的表、SQL 思路、事务/乐观锁点；
4. 你认为需要组长确认的接口或字段问题。
确认无误后我再让你写代码。
```

## 三、第二次对话：分文件写代码

```text
按刚才确认的计划开始写代码。要求：
- 一次只写 1–2 个文件，写完等我确认再继续；
- 每个文件给完整路径和完整内容；
- 使用已约定的 Result/PageResult/DBUtil/JsonUtil，不要重复实现；
- 所有 SQL 用 PreparedStatement；写操作加事务；
- 写完一个模块后，给出 mvn 编译命令和浏览器验证步骤。
```

## 四、组员A专用提示词

```text
我的模块：任务大厅与抢单、志愿者认证与身份切换、需求工单前后台、管理端工单检索与批量操作。

负责的表：
- demand_order（发布/查询/抢单/状态）
- resident_profile（身份状态）
- volunteer_qualification（认证）
- order_status_log（状态流水）
- sys_user / sys_role / sys_user_role（只读，不修改结构）

负责的接口：
- POST /portal/orders、GET /portal/orders、GET /portal/orders/{id}
- GET /portal/hall、POST /portal/hall/{id}/claim
- POST /portal/volunteer/apply、GET /portal/volunteer/status、POST /portal/identity/switch
- GET /admin/orders、POST /admin/orders/batch-dispatch（查询与批量部分）
- POST /portal/orders/{id}/service-record

负责的 JSP：hall.jsp、order-detail.jsp、publish.jsp、volunteer.jsp
不要动：登录/注册、AuthFilter、DBUtil、Result、积分结算、评价、统计报表。

重点：
- 抢单用乐观锁：UPDATE demand_order SET volunteer_id=?, status=3, version=version+1
  WHERE id=? AND status=2 AND volunteer_id IS NULL AND version=?；受影响行数=1 才算成功。
- 发布需求时按 demand_type/urgency 计算 dispatch_channel（紧急/助老=1，其他=2）。
- 状态变更必须写 order_status_log，且与主表更新同事务。
```

## 五、组员B专用提示词

```text
我的模块：门户展示端（首页/任务大厅列表/详情）、双向评价与回访、统计报表与 ECharts、积分流水展示与兑换。

负责的表：
- review（D2V/V2D）
- service_record（只读/确认）
- points_account / points_transaction（查询与展示）
- volunteer_activity / activity_signup（活动与报名）
- demand_order（只读，用于列表/详情/统计）

负责的接口：
- GET /portal/hall（列表展示，与组员A共用，只读）
- POST /portal/orders/{id}/reviews、GET /portal/orders/{id}/reviews
- GET /portal/points、GET /portal/points/transactions、POST /portal/points/exchange
- GET /portal/activities、POST /portal/activities/{id}/signup
- GET /admin/reports/overview
- GET /admin/points/redemptions、POST /admin/points/redemptions/{id}/audit

负责的 JSP：home.jsp、hall-list.jsp、order-detail.jsp（只读部分）、review.jsp、points.jsp、report.jsp
不要动：登录/注册、AuthFilter、DBUtil、Result、工单状态机、派单、抢单。

重点：
- 评价只能对状态 5/6 的工单；D2V/V2D 各一条，唯一约束。
- 积分查询只读；兑换走事务 + 乐观锁，不能直接改 balance。
- 报表使用 ECharts 本地静态文件，不要依赖 CDN；数据来自 /admin/reports/overview。
```

## 六、调试提示词

```text
这是我的错误日志和当前文件（粘贴）。请：
1. 先判断根因（不要直接改代码）；
2. 给出最小修复方案；
3. 说明会影响哪些文件/接口；
4. 修复后我该如何验证。
不要引入新框架或新依赖。
```

## 七、禁止事项（发给 AI 时强调）

- 不要使用 Spring / MyBatis / Hibernate / Struts；
- 不要改表结构、字段名、URL、JSON 格式；
- 不要伪造登录态或绕过 Filter；
- 不要在代码/配置里写死数据库密码或密钥；
- 不要提交 `target/`、`.idea/`、`*.iml`；
- 不要一次生成整个项目后不编译就交付。
