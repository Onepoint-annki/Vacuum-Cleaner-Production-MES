# 吸尘器生产 MES 系统前端

这是一个只包含前端代码的 Vue 3 + Vite + Element Plus 单页后台管理系统，用于对接已经存在的 Spring Boot 后端。

## 后端地址

统一请求基础路径配置在：

~~~js
src/api/request.js
export const BASE_URL = 'http://localhost:8088'
~~~

所有业务请求都会通过 Axios 自动携带：

~~~text
Authorization: Bearer token
~~~

本项目没有生成后端代码，也没有使用 Mock 数据。

## 安装依赖

~~~bash
npm.cmd install
~~~

## 启动前端

~~~bash
npm.cmd run dev
~~~

默认访问：

~~~text
http://localhost:5173
~~~

## 构建

~~~bash
npm.cmd run build
~~~

## 登录说明

前端登录页只提供用户名、密码和登录按钮，不在页面上展示默认账号或测试入口。登录账号由后端员工管理维护，不同账号登录后会根据角色展示对应菜单。
## 支持的演示流程

1. 管理员登录，维护员工、设备、物料、工序、工单。
2. 操作工登录，查看工单，开始生产并结束生产。
3. 质检员登录，查看待检任务并登记质检结果。
4. 仓管员登录，将合格产品入库。
5. 管理员再次登录，查看数据看板、生产记录、质检记录、入库记录。
