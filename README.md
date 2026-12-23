# EMall 网上商城后端

[前端仓库](https://github.com/Zincoid/emall-frontend) · [接口实现](src/main/java/com/dlut/emall/controller) · [数据库脚本](src/main/resources/SQL)

EMall 是 2024 年 7 月至 8 月完成的校内实习项目。后端为商城提供商品检索、账号认证、购物车、收货地址和订单接口，支持卖家管理店铺、商品和销售订单。

项目使用 **Java 17** 和 **Spring Boot 3**，通过 MyBatis-Plus 访问 MySQL，使用 PageHelper 分页、JWT 验证登录状态。图片上传使用阿里云 OSS。

## 本地启动

准备 JDK 17、Maven 和 MySQL 8。运行 `mvn -v` 确认 Maven 使用的 Java 版本。项目默认连接本机 `3306` 端口的 `emall` 数据库，HTTP 服务默认监听 `8080` 端口。

### 1. 初始化数据库

> [!WARNING]
> [SQL 脚本](src/main/resources/SQL)包含 `DROP TABLE IF EXISTS`，会删除并重建同名表。仅在新建的空库中导入一次。已有可用的 `emall` 库时，直接进入下一步。

在后端仓库根目录打开 MySQL 命令行客户端，连接到本地实例，执行以下语句创建数据库。

```sql
CREATE DATABASE emall CHARACTER SET utf8mb4;
```

如果提示数据库已存在，请停止操作并检查已有数据。只有建库成功后，才在同一客户端选择新库并依次导入 8 个文件。

```sql
USE emall;
SOURCE src/main/resources/SQL/user.sql
SOURCE src/main/resources/SQL/shop.sql
SOURCE src/main/resources/SQL/item.sql
SOURCE src/main/resources/SQL/spec.sql
SOURCE src/main/resources/SQL/address.sql
SOURCE src/main/resources/SQL/cart.sql
SOURCE src/main/resources/SQL/order.sql
SOURCE src/main/resources/SQL/order_detail.sql
```

运行 `SHOW TABLES;` 应列出 8 张表。导入示例数据后，`SELECT COUNT(*) FROM item;` 应返回 `21`。

### 2. 配置本地连接

在仓库根目录创建 `config/application-local.yml`，将下面的用户名和密码换成本机 MySQL 账号。该文件已被 Git 忽略，放在源码目录外也能避免将本地配置打包进 JAR。

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/emall
    username: "你的数据库用户名"
    password: "你的数据库密码"
```

如需测试图片上传，请在本地单独配置 `aliyun.oss` 下的 `endpoint`、`bucketName`、`accessKeyId` 和 `accessKeySecret`。请勿将个人凭据提交到仓库。

### 3. 启动服务

在仓库根目录启用 `local` 配置并启动 Spring Boot。

```sh
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

也可以在 IDE 中运行 [EMallApplication](src/main/java/com/dlut/emall/EMallApplication.java)，将工作目录设为仓库根目录，并启用 `local` 配置。

### 4. 验证商品接口

打开[商品查询接口](http://127.0.0.1:8080/item/itemSearch?currentPage=1&pageSize=5)，或在另一个终端执行以下命令。

```sh
curl "http://127.0.0.1:8080/item/itemSearch?currentPage=1&pageSize=5"
```

该接口无需登录。使用示例数据时，响应中的 `code` 为 `200`，`data.itemPages.total` 为 `21`，`data.itemPages.rows` 包含第一页的 5 件商品。接下来可以[启动前端](https://github.com/Zincoid/emall-frontend#本地启动)。

## 常用接口

以下路径可直接请求后端。通过前端的 Vite 代理访问时，在路径前加上 `/api`。

| 功能 | 方法 | 路径 | 需要登录 |
| --- | --- | --- | --- |
| 注册账号 | `POST` | `/user/register` | 否 |
| 登录 | `POST` | `/user/login` | 否 |
| 搜索商品 | `GET` | `/item/itemSearch` | 否 |
| 商品详情 | `GET` | `/item/getItem/{itemId}` | 否 |
| 收货地址 | `GET` | `/address/getAddress` | 是 |
| 购物车 | `GET` | `/cart/getCart` | 是 |
| 买家订单 | `GET` | `/order/getOrder` | 是 |
| 卖家店铺 | `GET` | `/shop/getShop` | 是 |
| 卖家订单 | `GET` | `/order/getSellerOrder` | 是 |

登录成功后，将响应中的 `data.token` 原样放入名为 `token` 的请求头。若响应体中的 `code` 为 `401`，请重新登录并更新令牌。

## 打包运行

在后端仓库根目录执行以下命令。若已开启开发服务，请先停止该服务，避免端口冲突。

```sh
mvn clean package "-Dspring.profiles.active=local"
java -jar target/emall-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```
