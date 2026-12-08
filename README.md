吸尘器生产 MES 系统

面向吸尘器装配车间的制造执行系统（Manufacturing Execution System）。系统以生产计划和工单组织车间作业，覆盖物料采购入库、领料、生产报工、质量检验、返工复检和成品出入库。管理人员可在运营看板查看生产进度、质量指标、库存预警和待办事项。

## 核心功能

| 模块 | 功能 |
| --- | --- |
| 生产执行 | 制订和发布生产计划，创建关联工单，记录工序报工和生产异常 |
| 质量管理 | 登记初检和复检结果，处理返工任务，查看质量统计 |
| 仓储管理 | 管理采购入库、工单领料、线边库存和库存流水，按 SN 管理成品出入库 |
| 基础资料 | 维护物料、BOM、工序、设备、车间、班次、供应商和客户等资料 |
| 运营看板 | 查看计划完成率、工单进度、报工趋势、初检合格率和库存预警，支持筛选演示数据 |
| 知识助手与登录 | 上传资料建立知识库，检索原文并按配置生成回答，支持登记人脸后使用摄像头登录 |

## 技术栈

- 前端采用 Vue 3、Vite、Element Plus、Vue Router、Axios 和 ECharts。
- 后端采用 Java 17、Spring Boot 3.5、MyBatis 和 Maven，使用 JWT 认证，通过 Springdoc 提供接口文档。
- 业务数据存储在 MySQL 中。后端包含 Redis 配置，向量检索模式接入 Neo4j 和嵌入模型服务。

## 本地快速启动

### 1. 准备环境和数据库

安装 JDK 17、Node.js 22.12 或更新的 LTS 版本，以及 MySQL 8.0。后端可通过仓库里的 Maven Wrapper 启动。

1. 在 MySQL 中新建一个字符集为 `utf8mb4` 的空库，例如 `vacuum_mes`。选中该库，以 UTF-8 导入 [MES_final.sql](database/MES_final.sql)。该脚本包含表结构和演示数据，适用于首次导入空库。
2. 在同一个库中执行 [20261129-operations-plan-link.sql](database/migrations/20261129-operations-plan-link.sql)，补齐运营看板所需的工单计划关联字段和索引。
3. 打开 [application.yaml](src/main/resources/application.yaml)，在 `spring.datasource` 下填写本机 MySQL 地址、库名、用户名和密码。默认连接地址为 `localhost:3306/vacuum_mes`。

使用已有业务库时，先备份并按下方的旧库升级说明核对结构。需要演示运营看板时，可以额外导入 [运营演示数据](database/demo/20261129-operations-demo.sql)，再用 [核对脚本](database/demo/20261129-operations-audit.sql) 检查结果。

### 2. 启动后端

在项目根目录打开 PowerShell。

```powershell
.\mvnw.cmd spring-boot:run
```

macOS 和 Linux 可运行 `sh ./mvnw spring-boot:run`。在 IntelliJ IDEA 中也可以直接运行 [MesApplication.java](src/main/java/com/shiyou/mes/MesApplication.java)。

### 3. 启动前端

另开一个 PowerShell 窗口，从项目根目录运行以下命令。macOS 和 Linux 使用 `npm`。

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

- 前端页面 [http://127.0.0.1:5173](http://127.0.0.1:5173)
- 后端接口文档 [Swagger UI](http://localhost:8088/swagger-ui/index.html)
- 本地演示库的管理员工号为 `EMP-ADMIN`，密码为 `Mes12345`。

Windows 下也可以在配置好数据库后双击 [启动项目.bat](启动项目.bat)。后端默认使用 `8088` 端口。后端地址变更时，可通过前端的 `VITE_API_BASE_URL` 指定接口地址。

## 知识助手与人脸登录

- 在「知识库」上传文档，等索引就绪后，在「智能助手」选中知识库并提问。默认模式使用 MySQL 检索和展示原文。设置 `DEEPSEEK_API_KEY` 后重启后端，可启用模型回答。
- 向量检索模式需要配置 `mes.knowledge.embedding` 和 `mes.knowledge.neo4j`，并设置 `MES_KNOWLEDGE_HTTP_ENABLED=true`。两种检索模式分别保存索引与文档。
- 在「人脸信息」使用当前密码完成人脸登记，随后可在登录页选择「人脸识别登录」并授权浏览器使用摄像头。

## 项目结构

| 路径 | 内容 |
| --- | --- |
| [src/main/java](src/main/java) | 后端接口、业务逻辑与数据访问 |
| [src/main/resources](src/main/resources) | Spring Boot 配置与 MyBatis 映射 |
| [src/test](src/test) | 后端测试 |
| [frontend](frontend) | Vue 页面、路由、接口与前端测试 |
| [database](database) | 数据库初始化、旧库迁移及运营演示数据 |
| [scripts](scripts) | 本地启动辅助脚本 |
| [docs](docs) | 使用说明、接口说明和功能改造记录 |

## 测试与构建

后端命令在仓库根目录执行，前端命令在 `frontend` 下执行。

| 任务 | Windows 命令 |
| --- | --- |
| 后端测试 | `.\mvnw.cmd test` |
| 后端打包 | `.\mvnw.cmd package` |
| 前端测试 | `npm.cmd test` |
| 前端构建 | `npm.cmd run build` |

## 项目文档

- [使用说明](docs/使用说明.md)
- [前端接口说明](docs/前端接口说明.md)
- [运营看板与演示数据升级](docs/运营看板与演示数据升级.md)
- [前端视觉规范](docs/前端视觉规范.md)
- [阶段 2 接口草案与人员分工](docs/阶段2接口草案与人员分工.md)

## 升级现有数据库

先备份并在数据库副本上验证，再检查现有表、字段、索引和数据，按缺失项选用 [迁移脚本](database/migrations)。项目没有为这些历史脚本定义统一的版本链或全量执行顺序，不能直接对所有旧库套用同一套脚本。

执行前必须核对脚本内的目标库：

- 部分脚本使用 `USE vacuum_mes`，部分使用 `USE vacuum_mes_merged_review`，还有脚本使用当前会话数据库；这些名称不一定与实际 `spring.datasource.url` 一致。
- 仅在 Navicat 中选中目标库不够，脚本中的 `USE` 仍会切换数据库。在待执行副本中，将 `USE`、`ALTER DATABASE` 以及元数据查询中的硬编码库名一并调整为实际库名，执行前用 `SELECT DATABASE();` 核对。
- `storage-out-customer.sql` 的两处 `TABLE_SCHEMA` 和 `fix-charset-utf8mb4.sql` 的库名检查也需要同步核对，不能只改 `USE`。

| 脚本 | 用途与执行前提 |
| --- | --- |
| `alter-role-extensions.sql` | 为旧库补建生产异常、返工、成品出库和库存流水表；`CREATE TABLE IF NOT EXISTS` 不会修正已存在表的字段差异。 |
| `fix-quality-check-columns.sql` | 补齐质检数量、初检/复检关联字段及索引，并回填部分历史数据；先确认现有质检表结构与数据。 |
| `alter-quality-recheck.sql` | 补齐复检字段与索引；与上一脚本功能部分重叠，按实际缺失项选用，不机械重复执行。 |
| `alter-sn-unique-indexes.sql` | 检查并补充成品入库、出库 SN 唯一索引；发现非空重复 SN 时会提示并跳过对应表，需要先人工核实数据再重试。 |
| `material-inbound-loop.sql` | 补建采购入库主单、明细和物料库存流水表。 |
| `pick-order-loop.sql` | 补建领料单、明细和线边库存表；其业务依赖上一脚本中的物料库存流水表。 |
| `storage-out-customer.sql` | 给已有 `mes_storage_out` 表补充 `customer_id` 及索引；关联查询还需要 `mes_customer` 表。 |
| `seed-supplier-customer.sql` | 为已有供应商、客户表补充演示档案，不是业务运行必需的数据迁移；按名称唯一键去重。 |
| `fix-charset-utf8mb4.sql` | 修改指定库及脚本列出的表的字符集，并非自动转换所有表；只在确认字符集问题后使用。 |
| `plain-password-migration.sql` | 删除旧登录字段和索引，将匹配历史 SHA-256 格式的密码重置为 `Mes12345`，并补充默认账号；涉及凭据和字段删除，必须单独确认，不能作为常规初始化步骤。 |

新版后端需要工单表的 `plan_id` 字段和关联索引。升级时请在目标库执行 [工单计划关联迁移](database/migrations/20261129-operations-plan-link.sql)，再启动后端。

后端的 `Stage2SchemaInitializer` 启动时检查并补建人脸登记与阶段 2 知识库相关表。MES 业务表初始化及 `database/migrations` 中的迁移脚本需按上述步骤执行。
