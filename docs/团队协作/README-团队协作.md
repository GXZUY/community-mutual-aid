# 团队协作包 · 使用说明

本目录是给组员A、组员B的开发协作包。目标：三个人用各自的 AI 写代码，但**字段、接口、包名、返回格式一致**，最后由组长合并。

> 当前状态：仓库已建，公共骨架已推送 `dev` 并打 tag `v0.1-base`。组员先看《组员上手指南》完成环境，再按自己的任务书开发。

## 目录

- `组员上手指南.md`：零基础分阶段上手步骤 + 第一阶段任务单（**新组员先看这个**）
- `环境自检.ps1`：检查 Git / JDK / Maven / MySQL / Tomcat 是否装好
- `schema.sql`：15 张表的建表脚本（先执行，所有 AI 必须以此为准）
- `接口清单.md`：前后台 URL、JSON 格式、Session、角色权限
- `组员任务书-A-任务大厅与抢单.md`：组员A的范围、表、文件、验收、AI 提示词
- `组员任务书-B-门户与评价报表.md`：组员B的范围、表、文件、验收、AI 提示词
- `AI开发提示词模板.md`：通用提示词 + 各人专用提示词
- `README-团队协作.md`：本文件，启动与合并流程

## 一、组长先做的 5 件事

1. **建共享仓库**（GitHub）：`community-mutual-aid`，所有者 `GXZUY`；本机 SSH 地址 `git@github.com:GXZUY/community-mutual-aid.git`。
2. 把 `00-口径与分工`、`02-数据库设计`、`03-团队协作` 推到仓库 `docs/` 目录。
3. 在仓库根目录放 `sql/schema.sql`、`README.md`、`.gitignore`（忽略 `target/`、`.idea/`、`*.iml`、`db.properties`）。
4. **先搭公共骨架**（组长负责，约第 3 周）：
   ```text
   pom.xml（war, Java 8/17, servlet-api, gson, hikari, mysql）
   src/main/java/com/community/
     common/   Result.java  PageResult.java  DBUtil.java  JsonUtil.java
     filter/   EncodingFilter.java  AuthFilter.java
     entity/   User.java Role.java DemandOrder.java ...
     controller/portal/  controller/admin/
     service/  dao/  dto/
   src/main/webapp/
     WEB-INF/web.xml  WEB-INF/views/  static/
   ```
5. 公共骨架合并到 `dev` 并打 tag `v0.1-base`，通知两人从 `dev` 拉分支。

> 公共骨架没稳定前，不要让他们各写一套 `DBUtil`、`Result`、登录 Filter，否则合并必冲突。

## 二、分支与合并流程

- `main`：只放可演示/可提交版本，组长合并。
- `dev`：集成分支，所有人从它拉feature。
- 个人分支：
  - 组员A：`feature/hall-order`
  - 组员B：`feature/portal-review-report`
- 提交信息：`feat: 任务大厅列表与抢单`、`fix: 乐观锁抢单并发`。
- 合并顺序（重要）：
  1. 组长公共基础（登录/DB/Filter/Result）
  2. 组员A：工单发布/大厅/抢单/志愿者认证
  3. 组员B：门户展示/评价/积分展示/报表
  4. 管理端（刘：工单检索批量；朱：积分/报表；组长：审核派单）
  5. 联调修复
- 每次合并前必须：
  ```bash
  mvn clean package -DskipTests
  ```
  并在本地 Tomcat 部署 WAR，跑一遍冒烟流程。

## 三、减少冲突的硬规则

1. **数据库字段只认 `schema.sql`**；任何人不得擅自加/改字段，确需变更先在群里说，由组长改脚本并通知。
2. **公共文件归组长**：`pom.xml`、`web.xml`（Filter 配置）、`common/*`、`filter/*`、`entity/*`。组员需要改，先提交需求，不直接改。
3. **包按人分开**：
   - 组员A：`controller/portal/{Order,Hall,Volunteer}*`、`service/order`、`dao/order`、`dao/volunteer`
   - 组员B：`controller/portal/{Review,Report,Points,Activity}*`、`service/review`、`service/points`、`dao/review`、`dao/points`、`dao/activity`
   - JSP 按页面分：刘负责 `hall/detail/publish/volunteer`，朱负责 `home/list/index/review/report/points`。
4. **接口先写清单再写代码**：`接口清单.md` 里没有的 URL，不要自行新增；需要新增先在群里说。
5. **不要提交** `target/`、`.idea/`、`*.iml`、`db.properties`、任何密码/密钥。
6. 不引入新依赖（尤其 Spring/MyBatis/Struts）；需要加 jar 先问组长。

## 四、给组员的启动步骤

1. 拉取 `dev`，切自己的 feature 分支。
2. 阅读：`00-口径与分工`、`schema.sql`、`接口清单.md`、自己的任务书。
3. 用任务书里的 AI 提示词，把 **schema + 接口清单 + 任务书** 一起发给 AI。
4. 先让 AI 输出“文件清单 + 实现计划”，确认没有改字段/包名后再让它写完整代码。
5. 本地跑通自己的模块：`mvn clean package` → 部署 Tomcat → 浏览器验证。
6. 提交 PR 到 `dev`，附：改了哪些文件、怎么验证、遗留问题。

## 五、合并验收清单

- [ ] `mvn clean package` 成功，WAR 可部署
- [ ] 登录/退出正常，Session 与角色正确
- [ ] 自己的页面 200，接口返回统一 JSON
- [ ] 越权访问被 Filter 拦截
- [ ] 涉及工单状态的，状态机与流水正确
- [ ] 涉及积分的，事务与乐观锁生效
- [ ] 没有新增未约定依赖/字段/URL
- [ ] 没有提交敏感配置或构建产物
