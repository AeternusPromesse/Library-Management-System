# 图书馆管理系统（MySQL 版）运行演示与录屏指南

本项目已从 JSON 文件存储升级为 **MySQL + JDBC** 持久化存储。本文档说明如何运行发布的 Jar 包，并演示数据库中表的数据变化，供录制运行视频使用。

## 一、环境说明

| 项目 | 说明 |
|------|------|
| MySQL | 8.0.46（ZIP 免安装版，位于 `D:\MySQL`，root 空密码） |
| 数据库 | `Library`，含 `book`、`bookcopy`、`user`、`loan` 4 张表 |
| 发布包 | `target/dist/library-management-system-1.0.0.jar` + `target/dist/lib/` 依赖 |
| 连接配置 | `data/mysql.properties`（host=localhost，port=3306，user=root，password=空） |

首次运行时程序会**自动建库建表**并写入演示数据（5 个用户、10 本图书 × 5 副本、5 条借阅记录）。

## 二、录制前准备（建议 5 分钟）

1. **重置演示数据**（可选，让视频里数据从零开始）：打开 cmd 执行

   ```
   D:\MySQL\bin\mysql.exe -u root -e "DROP DATABASE IF EXISTS Library;"
   ```

2. **启动 MySQL**：双击 `D:\MySQL\start-mysql.bat`，窗口保持打开（关闭窗口即停止 MySQL）。

3. **准备两个 cmd 窗口**（方便视频里同时展示操作与数据变化）：
   - 窗口 A：运行系统（cd 到项目目录）
   - 窗口 B：查看数据库，先执行

   ```
   D:\MySQL\bin\mysql.exe -u root --default-character-set=utf8mb4 -t Library
   ```

4. **录屏工具**：按 `Win + G` 打开 Xbox Game Bar，点击录制按钮即可录屏；也可用 OBS 等工具。

## 三、演示脚本（建议按此顺序录制）

### 1. 首次运行：自动建库建表

窗口 A 中执行（在项目根目录）：

```
chcp 65001
java -jar target\dist\library-management-system-1.0.0.jar
```

程序启动即自动创建 Library 数据库与 4 张表并写入种子数据。

窗口 B 中依次执行，展示自动生成的表和数据：

```
SHOW TABLES;
SELECT * FROM user;
SELECT * FROM book;
SELECT * FROM bookcopy;
SELECT * FROM loan;
```

> 可见 5 个用户、10 本图书、50 个副本、5 条借阅记录（含 1 条超期罚款 2.5 元）。

### 2. 用户注册 → user 表新增一行

窗口 A：主菜单输入 `1` 注册新用户（示例：zhangsan / 学生 / 计算机）。注册成功后窗口 B 执行：

```
SELECT id,username,role,phone,major FROM user;
```

> user 表多了一行 zhangsan。

### 3. 登录并借书 → loan 新增、bookcopy 变化

窗口 A：主菜单输入 `2` 登录（student1 / student123 / 角色 student），进入 `1.借书`，输入图书 ID（如 `5` 金刚经）。借阅成功后窗口 B 执行：

```
SELECT * FROM loan ORDER BY id DESC LIMIT 1;
SELECT copy_id,book_id,borrowed,status FROM bookcopy WHERE book_id=5;
SELECT username,login_time FROM user WHERE username='student1';
```

> loan 表新增一条借阅记录；对应副本 `borrowed` 变为 1；user 表 student1 的 `login_time` 已更新。

### 4. 还书 → loan 更新、罚款计算

窗口 A：选择 `2.还书`，输入要归还的副本 ID（如 `1`，演示数据中超期未还，应产生罚款）。归还成功后窗口 B 执行：

```
SELECT id,copy_id,return_date,fine FROM loan WHERE id=1;
SELECT copy_id,borrowed FROM bookcopy WHERE copy_id=1;
```

> loan 表该记录 `return_date` 已写入、`fine` 按每天 0.5 元计算；副本 `borrowed` 变回 0。

### 5. 数据持久性验证：重启程序数据仍在

窗口 A：输入 `0` 退出程序，然后重新运行 `java -jar ...`，登录后选择"个人借阅查询"。

> 上一步借阅/归还的记录依然存在——数据保存在 MySQL 中，不随程序退出丢失。

### 6. 停止 MySQL（收尾）

双击 `D:\MySQL\stop-mysql.bat` 或在窗口 B 执行 `exit` 后运行：

```
D:\MySQL\bin\mysqladmin.exe -u root shutdown
```

## 四、jar + lib 打包结构说明

```
target/dist/
├── library-management-system-1.0.0.jar   # 主程序（MANIFEST 已配置 Class-Path: lib/...）
└── lib/                                   # 全部依赖
    ├── gson-2.11.0.jar
    ├── mysql-connector-j-8.4.0.jar
    ├── protobuf-java-3.25.1.jar
    └── error_prone_annotations-2.27.0.jar
```

重新打包命令：`mvn clean package`（maven-jar-plugin + maven-dependency-plugin 自动完成）。
