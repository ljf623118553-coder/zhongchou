# 技术架构文档

## 总体架构

系统采用前后端分离架构。

```text
Vue 3 前端
  ↓ HTTP JSON
Spring Boot 后端
  ↓
MySQL / Redis
```

## 前端架构

技术栈：

- Vue 3：页面与组件开发
- Vite：前端构建工具
- Element Plus：UI 组件库
- Pinia：状态管理
- Vue Router：前端路由
- Axios：接口请求

目录规划：

```text
src
├─ api          接口封装
├─ layouts      页面布局
├─ router       路由配置
├─ stores       状态管理
├─ styles       全局样式
└─ views        页面
```

## 后端架构

技术栈：

- Spring Boot 3：后端应用框架
- MyBatis-Plus：数据库访问
- MySQL：业务数据存储
- Redis：登录状态、验证码、热点缓存
- Sa-Token：登录认证与权限控制
- Knife4j/OpenAPI：接口文档预留

后端按业务领域组织代码：

```text
com.zhongchou
├─ common        通用响应、异常、基础配置
├─ user          用户与认证
├─ project       众筹项目
├─ reward        回报档位
├─ order         订单
├─ payment       模拟支付与支付抽象
├─ admin         后台管理
└─ file          文件上传预留
```

## 权限设计

登录时选择角色：

- USER：普通用户
- ADMIN：管理员

普通用户可以浏览项目、发布项目、支持项目、查看自己的订单和项目。

管理员可以进入后台，管理用户、审核项目、管理订单和维护基础数据。

## 支付设计

当前使用模拟支付服务。

```text
PaymentService
├─ MockPaymentServiceImpl
├─ AliPayPaymentServiceImpl       后续扩展
└─ WeChatPaymentServiceImpl       后续扩展
```

模拟支付流程：

```text
创建订单：待支付
→ 创建模拟支付记录
→ 用户点击确认支付
→ 订单改为已支付
→ 项目已筹金额增加
→ 回报档位剩余数量减少
```

## 数据库设计

核心表：

- sys_user：用户表
- crowdfunding_project：项目表
- project_reward：回报档位表
- support_order：支持订单表
- payment_record：支付记录表
- user_address：收货地址表
- project_audit_record：项目审核记录表
- project_update：项目动态表
- project_category：项目分类表

## 部署建议

开发环境：

- 前端 Vite 开发服务器
- 后端 Spring Boot 本地启动
- MySQL 本地数据库
- Redis 本地服务

生产环境可使用：

- Nginx 部署前端静态资源
- Spring Boot Jar 包部署后端
- MySQL 主库
- Redis 独立实例

