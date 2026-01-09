# 📚 图书借阅管理系统 (Book Management System)

> 一个基于 Java Swing 的图书馆借阅管理系统，采用 C/S 架构，支持高并发访问。

![Java](https://img.shields.io/badge/Java-8+-orange?style=flat-square&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-5.7+-blue?style=flat-square&logo=mysql)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

---

## ✨ 功能特性

### 🔐 用户管理
- **用户注册**：支持用户名、密码、昵称、角色选择、自我介绍
- **安全登录**：密码 MD5 加密存储，角色权限验证
- **信息管理**：用户信息的增删改查（管理员专属）

### 📖 图书管理
- **图书录入**：完整的图书信息录入（书名、作者、价格、ISBN、出版社、数量等）
- **图书查询**：支持按书名、作者等条件模糊搜索
- **图书编辑**：管理员可修改和删除图书信息

### 🔄 借阅流程
- **图书借阅**：库存检查、借阅记录生成
- **图书归还**：归还处理、库存恢复

### ⚡ 高性能设计
- **线程池管理**：50 核心线程 / 200 最大线程，支持 500+ 并发用户
- **数据库连接池**：20 初始连接 / 100 最大连接
- **读写锁机制**：分表锁设计，读写分离提升性能
- **异步 UI**：数据库操作在后台线程执行，UI 保持流畅响应

---

## 🏗️ 项目结构

```
bookManage/
├── src/com/bookmanage/
│   ├── Main.java                    # 程序入口
│   ├── model/                       # 数据模型层
│   │   ├── UserInfo.java           # 用户实体类
│   │   └── Book.java               # 图书实体类
│   ├── dao/                         # 数据访问层
│   │   ├── UserDao.java            # 用户 DAO
│   │   └── BookDao.java            # 图书 DAO
│   ├── view/                        # 视图层（UI）
│   │   ├── LoginFrame.java         # 登录界面
│   │   ├── RegisterFrame.java      # 注册界面
│   │   ├── AdminMainFrame.java     # 管理员主界面
│   │   ├── UserMainFrame.java      # 用户主界面
│   │   ├── BookListPanel.java      # 图书列表面板
│   │   ├── BookEditDialog.java     # 图书编辑对话框
│   │   ├── UserListPanel.java      # 用户列表面板
│   │   └── UserEditDialog.java     # 用户编辑对话框
│   ├── util/                        # 工具类
│   │   ├── DBUtil.java             # 数据库连接工具
│   │   ├── MD5Util.java            # MD5 加密工具
│   │   ├── Theme.java              # UI 主题样式
│   │   ├── ThreadPoolManager.java  # 线程池管理器
│   │   ├── ConnectionPool.java     # 数据库连接池
│   │   └── ReadWriteLockManager.java # 读写锁管理器
│   └── test/                        # 测试代码
│       └── ConcurrencyTest.java    # 并发测试
├── lib/
│   └── mysql-connector-java-5.1.49.jar  # MySQL JDBC 驱动
├── sql/
│   └── init_db.sql                 # 数据库初始化脚本
├── out/                            # 编译输出目录
├── requirements.md                 # 需求文档
└── README.md                       # 项目说明文档
```

---

## 🚀 快速开始

### 环境要求

| 组件 | 版本要求 |
|------|---------|
| JDK | 8 或更高版本 |
| MySQL | 5.7 或更高版本 |

### 安装步骤

#### 1. 克隆项目

```bash
git clone <repository-url>
cd bookManage
```

#### 2. 配置数据库

1. 确保 MySQL 服务已启动
2. 使用以下默认连接配置（可在 `DBUtil.java` 中修改）：
   - **主机**: `localhost`
   - **端口**: `3306`
   - **用户名**: `root`
   - **密码**: `123456`

3. 执行数据库初始化脚本：

```bash
mysql -u root -p < sql/init_db.sql
```

这将自动创建：
- 数据库 `book_manage`
- 用户表 `userinfo`（含 100 条测试数据）
- 图书表 `books`（含 500 条测试数据）
- 默认管理员账户：`admin` / `123456`

#### 3. 编译项目

```bash
# Windows
javac -encoding UTF-8 -cp "lib/*" -d out src/com/bookmanage/**/*.java src/com/bookmanage/*.java

# 或使用 IDE (如 IntelliJ IDEA / Eclipse) 直接导入项目
```

#### 4. 运行程序

```bash
# Windows
java -cp "out;lib/*" com.bookmanage.Main

# Linux/Mac
java -cp "out:lib/*" com.bookmanage.Main
```

---

## 🔑 默认账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user1 ~ user99 | 123456 |

> 💡 **提示**: 所有测试账户的默认密码均为 `123456`

---

## 📊 数据库设计

### 用户表 (userinfo)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT(11) | 主键，自增 |
| username | VARCHAR(30) | 用户名，非空 |
| pwd | VARCHAR(40) | MD5 加密密码 |
| role | VARCHAR(20) | 角色（用户/管理员） |
| nickname | VARCHAR(30) | 昵称 |
| introduce | VARCHAR(50) | 自我介绍（可选） |

### 图书表 (books)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT(11) | 主键，自增 |
| bookname | VARCHAR(100) | 书名 |
| author | VARCHAR(100) | 作者 |
| price | DECIMAL(8,2) | 价格 |
| isbn | VARCHAR(20) | ISBN 编号 |
| company | VARCHAR(100) | 出版社 |
| num | INT(11) | 库存数量 |
| comment | VARCHAR(200) | 图书介绍 |

---

## ⚙️ 技术架构

### 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                      View Layer                          │
│  (LoginFrame, AdminMainFrame, UserMainFrame, Dialogs)   │
├─────────────────────────────────────────────────────────┤
│                      DAO Layer                           │
│              (UserDao, BookDao)                          │
├─────────────────────────────────────────────────────────┤
│                     Util Layer                           │
│  ┌─────────────┐ ┌─────────────┐ ┌───────────────────┐  │
│  │ThreadPool   │ │Connection   │ │ReadWriteLock      │  │
│  │Manager      │ │Pool         │ │Manager            │  │
│  │(50/200线程) │ │(20/100连接) │ │(读写锁)           │  │
│  └─────────────┘ └─────────────┘ └───────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                    MySQL Database                        │
│                    (book_manage)                         │
└─────────────────────────────────────────────────────────┘
```

### 核心技术点

| 技术 | 说明 |
|------|------|
| **Java Swing** | 构建桌面 GUI 界面 |
| **JDBC** | 数据库连接与操作 |
| **线程池** | `ThreadPoolExecutor` 管理并发任务 |
| **连接池** | 自定义连接池，复用数据库连接 |
| **读写锁** | `ReentrantReadWriteLock` 保证线程安全 |
| **MD5 加密** | 用户密码安全存储 |

### 性能指标

| 指标 | 目标值 |
|------|--------|
| 响应时间 | ≤ 2 秒 |
| 并发用户 | ≥ 500 |
| 系统可用性 | 7×24 小时 |

---

## 🖥️ 界面预览

### 主要功能模块

- **登录界面**：用户登录与角色验证
- **注册界面**：新用户注册
- **管理员界面**：图书管理 + 用户管理
- **用户界面**：图书浏览与借阅

---

## 🧪 测试

### 运行并发测试

```bash
java -cp "out;lib/*" com.bookmanage.test.ConcurrencyTest
```

测试内容：
- 模拟 500 并发用户
- 每用户执行 5 次随机操作
- 验证线程安全与数据一致性

---

## 📝 开发说明

### 代码规范

- 所有数据库操作通过 DAO 层进行
- UI 操作在 EDT (Event Dispatch Thread) 中执行
- 耗时操作（如数据库查询）在线程池中异步执行
- 使用读写锁保护共享数据

### 异步 UI 模式示例

```java
// 1. 禁用按钮防止重复操作
button.setEnabled(false);

// 2. 在线程池中执行耗时操作
ThreadPoolManager.getInstance().execute(() -> {
    List<Data> result = dao.findAll();
    
    // 3. 回到 EDT 更新 UI
    SwingUtilities.invokeLater(() -> {
        updateTable(result);
        button.setEnabled(true);
    });
});
```

---

## 📄 许可证

本项目仅供学习交流使用。

---


---

## 🙏 致谢

感谢指导老师的悉心指导和帮助！
