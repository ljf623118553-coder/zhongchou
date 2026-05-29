# 产品众筹平台

这是一个前后端分离的产品众筹平台初始化项目。平台面向产品众筹场景，第一阶段先实现用户端、后台管理端、项目发布审核、支持下单和模拟支付闭环，后续可以替换为微信支付、支付宝等真实支付渠道。

## 技术栈

- 前端：Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios
- 后端：Spring Boot 3、MyBatis-Plus、MySQL、Redis、Sa-Token
- 文档：Markdown
- 数据库脚本：MySQL

## 项目结构

```text
zhongchou
├─ docs                 项目说明与技术架构文档
├─ database             数据库初始化脚本
├─ zhongchou-server     Spring Boot 后端接口服务
└─ zhongchou-web        Vue 3 前端项目
```

## 第一阶段核心功能

- 用户注册登录
- 登录页选择普通用户或管理员角色
- 前台项目列表、项目详情
- 用户发布产品众筹项目
- 管理员审核项目
- 用户选择回报档位并创建订单
- 模拟支付成功
- 我的订单、我的项目
- 后台用户、项目、订单基础管理

## 本地启动

### 后端

```bash
cd zhongchou-server
mvn spring-boot:run
```

默认接口地址：

```text
http://localhost:8080/api
```

### 前端

```bash
cd zhongchou-web
npm install
npm run dev
```

默认页面地址：

```text
http://localhost:5173
```

## 数据库

先创建 MySQL 数据库并执行：

```text
database/schema.sql
```

开发环境默认数据库名：

```text
zhongchou
```

