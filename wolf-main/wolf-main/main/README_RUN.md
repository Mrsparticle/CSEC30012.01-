# 狼人杀对局信息系统运行说明

## 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.0

## 数据库准备

```sql
CREATE DATABASE IF NOT EXISTS werewolf DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

默认连接配置为：

- URL: `jdbc:mysql://localhost:3306/werewolf`
- 用户名: `root`
- 密码: `root`

本机已通过 Homebrew 安装并启动 `mysql@8.4`，该 MySQL 初始化为 root 空密码。若使用本机当前配置，请启动时传入 `DB_PASSWORD=` 覆盖默认密码。

可以通过环境变量覆盖：

```bash
export DB_URL='jdbc:mysql://localhost:3306/werewolf?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true'
export DB_USERNAME='root'
export DB_PASSWORD='your_password'
```

## 启动

```bash
DB_PASSWORD= mvn -s .mvn/settings.xml -Dmaven.repo.local=.m2/repository spring-boot:run
```

浏览器访问：

```text
http://localhost:8080/
```

初始化管理员账号：

- 用户名：`admin`
- 密码：`admin123`

普通用户注册时可选择玩家或法官；管理员可以在后台调整用户角色和状态。
