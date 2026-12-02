# 社区多元互助与志愿服务匹配平台

Web 应用开发实训期末项目。三个人协作，Servlet 3.1 + JSP + JavaBean + JDBC，不使用 Spring / SpringMVC / MyBatis / Hibernate。

## 团队

| 成员 | 角色 | 负责 |
|---|---|---|
| GXZUY | 组长 | 统筹、数据库、公共基础（连接池/Filter/日志）、工单分流、积分、联调 |
| 组员A | 组员 | 任务大厅/抢单、志愿者认证与身份切换、需求工单、管理端检索/批量 |
| 组员B | 组员 | 门户展示、双向评价、积分展示、志愿活动、统计报表/ECharts |

## 技术栈

- Java 8 语法（JDK 17 下用 Maven `--release 8` 编译）
- Servlet 3.1/4.0（javax.servlet）+ JSP + JavaBean + JDBC
- MySQL 8.0，数据库名 `community_aid`
- Tomcat 9.0.124，上下文 `/community-aid`
- Maven WAR；Gson；HikariCP；mysql-connector-j

## 目录

```text
docs/                 设计文档、数据库文档、原型、团队协作包
sql/schema.sql        15 张表建表脚本（唯一字段依据）
src/main/java/com/community/
  common/             Result/PageResult/DBUtil/JsonUtil（组长维护）
  filter/             EncodingFilter/AuthFilter（组长维护）
  entity/ dto/        实体与传输对象（组长维护）
  dao/ service/       DAO 与业务层（按模块分人）
  controller/portal/  前台 Servlet
  controller/admin/   管理端 Servlet
src/main/webapp/
  WEB-INF/views/      JSP 页面
  static/             Bootstrap/jQuery/ECharts 本地静态资源
```

## 快速开始

1. 安装 JDK 8（或 JDK 17 + `maven.compiler.release=8`）、Maven、Tomcat 9、MySQL 8。
2. 执行建库脚本：
   ```bash
   mysql -uroot -p < sql/schema.sql
   mysql -uroot -p < sql/seed-demo.sql
   ```
   `seed-demo.sql` 会创建 3 个演示账号，密码均为 `123456`：
   `admin`（管理员）、`zhangsan`（需求方）、`lisi`（需求方 + 志愿者）。
3. 复制数据库配置并填写本机密码（`db.properties` 已被 `.gitignore` 忽略，不会提交）：
   ```bash
   copy src\main\resources\db.properties.example src\main\resources\db.properties
   ```
4. IDEA 打开本目录，配置 Tomcat 9：
   - Deployment: `community-aid:war exploded`
   - Application context: `/community-aid`
   - 端口：8082（8080 被 CRM 占用、8081 被演示中心占用）
5. 启动后访问 `http://localhost:8082/community-aid/`，用演示账号登录。

## 文档

- `docs/00-口径与分工.docx`：统一术语、角色、P0/P1、三人分工
- `docs/数据库设计文档.docx`：E-R + 15 张表字段级定义
- `docs/原型参考/原型.html`：12 页 HTML 原型（浏览器直接打开）
- `docs/团队协作/`：接口清单、任务书、AI 提示词、协作与合并规范
- `sql/schema.sql`：建表脚本

## 分支与合并

- `main`：可提交/可演示版本，组长合并
- `dev`：集成分支，所有人从它拉 feature
- 组员A：`feature/hall-order`
- 组员B：`feature/portal-review-report`

合并顺序：公共基础 → 工单/大厅/抢单 → 门户/评价/积分/报表 → 管理端 → 联调。

合并前必须：

```bash
mvn clean package -DskipTests
```

并在本地 Tomcat 部署 WAR，跑一遍登录 → 发布 → 审核 → 抢单 → 服务记录 → 评价 → 积分。

## 远端仓库（GitHub）

仓库已建立：`git@github.com:GXZUY/community-mutual-aid.git`（公开仓库）。本机 SSH 已认证，日常推送直接执行：

```bash
git remote add origin git@github.com:GXZUY/community-mutual-aid.git
git push -u origin main
git push origin dev
git push origin v0.1-docs
```

在 GitHub 仓库 `Settings → Collaborators` 里邀请组员A、组员B（用 GitHub 用户名）。
