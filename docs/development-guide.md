# 开发启动说明

## 环境要求

- JDK 17
- Maven 3.8+
- Node.js 18+
- MySQL 8+
- Redis 6+

## 初始化数据库

1. 启动 MySQL。
2. 执行 `database/schema.sql`。
3. 根据本机账号修改 `zhongchou-server/src/main/resources/application.yml` 中的数据库用户名和密码。

## 启动后端

```bash
cd zhongchou-server
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080/api
```

## 启动前端

```bash
cd zhongchou-web
npm install
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

## 演示账号

当前后端登录接口是演示实现，便于先跑通前端页面。

```text
普通用户：user / 任意密码
管理员：admin / 任意密码
```

## 下一步开发建议

1. 接入真实用户表，完成密码加密和注册。
2. 为项目、回报档位、订单、支付记录创建实体、Mapper、Service。
3. 完成项目发布和后台审核接口。
4. 完成订单查询和我的项目页面。
5. 将模拟支付改为统一 `PaymentService` 接口实现。

