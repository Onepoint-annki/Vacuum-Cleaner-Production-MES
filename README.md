# 吸尘器生产 MES 系统

面向吸尘器装配车间的制造执行系统（Manufacturing Execution System）。系统以生产工单组织车间作业，以产品序列号（SN）关联报工、质检和成品入库记录。管理员可通过数据看板查看现场进度，操作工、质检员和仓管员在各自的工作界面完成业务登记。

## 业务流程

**维护基础资料 → 下达工单 → 工序报工 → 质量检验 → 合格品入库**

质检不合格时，可记录缺陷并办理返工和复检。仓管员按产品 SN 核对质检结果，为合格品登记库位和入库记录。

## 功能模块

| 模块 | 主要功能 |
| --- | --- |
| 基础资料 | 维护员工、设备、物料和生产工序 |
| 生产执行 | 创建和管理工单，按工序记录开工、完工和生产异常 |
| 质量管理 | 查看待检任务，登记质检结果，处理返工和复检，查看质检统计 |
| 成品仓储 | 按 SN 办理成品入库，查询库存和入库记录 |
| 数据看板 | 查看工单、生产、质检和入库相关数据 |
| 账号与权限 | 使用工号登录，按管理员、操作工、质检员和仓管员展示业务入口 |

## 技术栈

- **前端** Vue 3、Vite、Element Plus、Vue Router、Axios、ECharts
- **后端** Java 17、Spring Boot 3.5、MyBatis、Maven
- **数据库与接口** MySQL、JWT、Springdoc OpenAPI

## 本地运行

准备 Git、JDK 17、Node.js 22.12 或更新的 LTS 版本，以及 MySQL 8.0。

### 1. 获取项目

```bash
git clone https://github.com/Onepoint-annki/Vacuum-Cleaner-Production-MES.git
cd Vacuum-Cleaner-Production-MES
```

### 2. 初始化数据库

在本地 MySQL 实例中运行 [schema.sql](src/main/resources/sql/schema.sql)。脚本创建并选中 `vacuum_mes` 数据库，初始化基础表和示例员工。使用已有数据库时，先备份，再按实际表结构核对 [SQL 目录](src/main/resources/sql)中的升级脚本。

在 [application.yaml](src/main/resources/application.yaml) 的 `spring.datasource` 下填写本机 MySQL 连接信息。默认地址为 `localhost:3306/vacuum_mes`。

### 3. 启动后端

在仓库根目录打开 PowerShell。

```powershell
.\mvnw.cmd spring-boot:run
```

macOS 和 Linux 可运行 `sh ./mvnw spring-boot:run`。后端默认监听 `8088` 端口。

### 4. 启动前端

另开一个终端，从仓库根目录执行以下命令。macOS 和 Linux 使用 `npm`。

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

- 登录页面 [http://127.0.0.1:5173](http://127.0.0.1:5173)
- 接口文档 [Swagger UI](http://localhost:8088/swagger-ui/index.html)
- Windows 一键启动可使用 [START_ALL.bat](START_ALL.bat)，详见 [一键启动说明](START_ALL_README.md)。

## 目录与文档

| 路径 | 内容 |
| --- | --- |
| [frontend](frontend) | Vue 前端与页面接口 |
| [src/main/java](src/main/java) | 后端接口、业务服务和数据访问 |
| [src/main/resources](src/main/resources) | 服务配置和数据库脚本 |
| [docs](docs) | 项目说明、源码讲解和答辩文档 |
| [USER_MANUAL.md](USER_MANUAL.md) | 各岗位的操作指南 |
