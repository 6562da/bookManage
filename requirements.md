# 图书借阅管理系统需求文档

## 1. 引言 (Introduction)
//大数据24-本1班廖志成5241917140
### 1.1 系统简介
本系统是一个采用 C/S 架构（Client/Server）的图书借阅管理系统，旨在通过数字化手段管理图书馆的图书信息、用户信息及借阅流程。前端使用 Java Swing 开发，后端逻辑集成在客户端或通过本地服务处理，后端使用Java开发，数据库采用 MySQL 
1.实现图书信息的全面数字化管理，包括图书的录入、修改、删除、查询等操作。完成
2.提供便捷的在线借阅、续借、归还等功能，提升读者借阅体验。完成
3.线程池实现高并发异步。数据库操作并发执行,优化数据库操作
4.强化数据安全，确保图书信息和借阅记录的安全性和完整性。完成，通过密码MD5加密类，通过锁保护数据库。
5.数据库连接池管理。难度太大，不做了
6.优化前端。完成

项目结构：
d:\Program Files\bookManage\
├── src\com\bookmanage\
│   ├── util\
│   │   ├── DBUtil.java              # 数据库连接工具
│   │   ├── MD5Util.java             # MD5加密工具
│   │   ├── Theme.java               # 主题样式工具类
│   │   ├── ThreadPoolManager.java   # 线程池管理器（50核心/200最大）
│   │   ├── ConnectionPool.java      # 数据库连接池（20初始/100最大）
│   │   └── ReadWriteLockManager.java # 读写锁管理器
│   ├── model\
│   │   ├── UserInfo.java        # 用户实体类
│   │   └── Book.java            # 图书实体类
│   ├── dao\
│   │   ├── UserDao.java         # 用户数据访问层
│   │   └── BookDao.java         # 图书数据访问层
│   ├── view\
│   │   ├── LoginFrame.java      # 登录界面
│   │   ├── RegisterFrame.java   # 注册界面
│   │   ├── AdminMainFrame.java  # 管理员主界面
│   │   ├── UserMainFrame.java   # 用户主界面
│   │   ├── BookListPanel.java   # 图书列表面板
│   │   ├── BookEditDialog.java  # 图书编辑对话框
│   │   ├── UserListPanel.java   # 用户列表面板
│   │   └── UserEditDialog.java  # 用户编辑对话框
│   └── Main.java                # 程序入口
├── lib\
│   └── mysql-connector-java-5.1.49.jar  # MySQL驱动
└── out\                         # 编译输出目录

### 1.2 设计目的
- **提升效率**：自动化处理借阅、归还流程。
- **优化体验**：提供便捷的图书查询和借阅服务。
- **数据安全**：确保用户和图书数据的安全存储。

---

## 2. 系统功能模块 (System Modules)

系统主要包含以下核心模块：用户管理、图书管理、借阅管理、归还管理、统计分析。

### 2.1 用户管理模块 (User Management)

#### 2.1.1 用户注册 (User Registration)
- **输入 (Input)**:
    - 用户名 (`username`)
    - 密码 (`pwd`)
    - 确认密码
    - 昵称 (`nickname`)
    - 角色 (`role`: "用户" 或 "管理员")
    - 自我介绍 (`introduce`, 选填)
- **执行流程 (Execution Flow)**:
    1. 用户在注册界面输入上述信息。
    2. 系统校验用户名是否已存在。
    3. 系统校验两次密码是否一致。
    4. 校验通过后，密码经 MD5 加密。
    5. 将用户信息存入 `userinfo` 表。
- **输出 (Output)**:
    - 成功：提示“注册成功”，跳转至登录界面。
    - 失败：提示具体错误信息（如“用户名已存在”）。

#### 2.1.2 用户登录 (User Login)
- **输入 (Input)**:
    - 用户名
    - 密码
    - 角色选择
- **执行流程 (Execution Flow)**:
    1. 用户输入用户名、密码并选择角色。
    2. 系统查询 `userinfo` 表，匹配用户名和加密后的密码。
    3. 验证角色权限是否一致。
- **输出 (Output)**:
    - 成功：跳转至对应角色的系统主界面。
    - 失败：提示“用户名或密码错误”。

#### 2.1.3 用户信息管理 (User Info Management)
- **输入 (Input)**:
    - 修改后的昵称、自我介绍等。
    - 管理员可输入用户ID进行删除操作。
- **执行流程 (Execution Flow)**:
    1. 用户/管理员在列表或详情页修改信息。
    2. 点击“保存”或“删除”。
    3. 系统更新或删除 `userinfo` 表中对应记录。
- **输出 (Output)**:
    - 列表刷新，显示最新数据。

### 2.2 图书管理模块 (Book Management)

#### 2.2.1 图书录入 (Add Book)
- **输入 (Input)**:
    - 书名 (`bookname`)
    - 作者 (`author`)
    - 价格 (`price`)
    - ISBN编号 (`isbn`)
    - 出版社 (`company`)
    - 数量 (`num`)
    - 图书介绍 (`comment`)
- **执行流程 (Execution Flow)**:
    1. 管理员在录入界面填写图书详情。
    2. 系统校验必填项（书名、作者、价格等）是否为空。
    3. 将图书信息存入 `books` 表。
- **输出 (Output)**:
    - 提示“图书录入成功”，图书列表更新。

#### 2.2.2 图书查询与修改 (Search & Modify Book)
- **输入 (Input)**:
    - 查询条件（书名、作者等）。
    - 修改后的图书属性。
- **执行流程 (Execution Flow)**:
    1. 系统根据条件在 `books` 表中检索。
    2. 选中特定图书进行编辑，提交修改。
    3. 数据库更新对应记录。
- **输出 (Output)**:
    - 展示查询结果列表；提示修改成功。

### 2.3 借阅管理模块 (Borrowing Management)

#### 2.3.1 图书借阅 (Borrow Book)
- **输入 (Input)**:
    - 用户ID
    - 图书ID
- **执行流程 (Execution Flow)**:
    1. 校验库存数量 (`books.num`) 是否大于 0。
    2. 校验用户是否达到最大借阅限制。
    3. 创建借阅记录（记录借阅时间）。
    4. `books` 表中该图书库存减 1。
- **输出 (Output)**:
    - 提示“借阅成功”。

### 2.4 归还管理模块 (Return Management)

#### 2.4.1 图书归还 (Return Book)
- **输入 (Input)**:
    - 借阅记录ID
- **执行流程 (Execution Flow)**:
    1. 用户或管理员发起归还操作。
    2. 系统更新借阅记录（记录归还时间）。
    3. 计算是否逾期（如有罚款逻辑）。
    4. `books` 表中该图书库存加 1。
- **输出 (Output)**:
    - 提示“归还成功”。

---

## 3. 数据库设计 (Database Design)

### 3.1 用户表 (`userinfo`)
| 字段名 | 类型 | 描述 | 备注 |
| :--- | :--- | :--- | :--- |
| `id` | int(11) | 主键 | 自增 |
| `username` | varchar(30) | 用户名 | 非空 |
| `pwd` | varchar(40) | 密码 | 非空，MD5加密 |
| `role` | varchar(20) | 角色 | 非空 (用户/管理员) |
| `nickname` | varchar(30) | 昵称 | 非空 |
| `introduce` | varchar(50) | 自我介绍 | 可空 |

### 3.2 图书表 (`books`)
| 字段名 | 类型 | 描述 | 备注 |
| :--- | :--- | :--- | :--- |
| `id` | int(11) | 主键 | 自增 |
| `bookname` | varchar(100) | 书名 | 非空 |
| `author` | varchar(100) | 作者 | 非空 |
| `price` | decimal(8,2) | 价格 | 非空 |
| `isbn` | varchar(20) | ISBN | 非空 |
| `company` | varchar(100) | 出版社 | 非空 |
| `num` | int(11) | 数量 | 非空 |
| `comment` | varchar(200) | 图书介绍 | 非空 |

---

## 4. 系统性能需求 (Performance Requirements)
- **响应时间**: ≤ 2秒。
- **并发能力**: 支持 ≥ 500 并发用户。
- **稳定性**: 7x24小时运行，故障恢复 ≤ 1小时。
- **安全性**: 密码加密存储，防止数据泄露。

---

## 5. 高并发与线程安全实现 (Concurrency & Thread Safety)

### 5.1 线程池 (Thread Pool)

使用 `ThreadPoolManager` 管理系统线程，支持高并发访问：

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 核心线程数 | 50 | 常驻线程处理日常请求 |
| 最大线程数 | 200 | 峰值时动态扩展 |
| 队列容量 | 1000 | 缓冲突发请求 |
| 空闲存活时间 | 60秒 | 超时回收空闲线程 |

### 5.2 数据库连接池 (Connection Pool)

使用 `ConnectionPool` 管理数据库连接，避免频繁创建/销毁：

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 初始连接数 | 20 | 启动时预创建 |
| 最大连接数 | 100 | 支持高并发查询 |
| 获取超时 | 30秒 | 连接耗尽时等待时间 |

### 5.3 读写锁 (Read-Write Lock)

使用 `ReadWriteLockManager` 实现线程安全的数据访问：

- **读锁**：允许多线程并发读取，提升查询性能
- **写锁**：独占锁，写入时阻塞其他读/写操作
- **分表锁**：`books` 表和 `userinfo` 表使用独立锁，互不影响

**DAO层锁策略：**
| 操作类型 | 锁类型 | 方法示例 |
|----------|--------|----------|
| 查询 | 读锁 | `findAll()`, `search()`, `findById()` |
| 新增/更新/删除 | 写锁 | `add()`, `update()`, `delete()` |

### 5.4 并发测试

使用 `ConcurrencyTest.java` 验证系统并发能力：
- 模拟 500 并发用户同时访问
- 每用户执行 5 次随机操作
- 验证无数据竞争和线程安全问题

### 5.5 异步UI模式 (Async UI Pattern)

为避免数据库操作阻塞 Swing 事件调度线程 (EDT)，所有 UI 组件的数据库操作均在线程池中异步执行：

**实现模式**：
```java
// 1. 禁用按钮防止重复点击
button.setEnabled(false);

// 2. 在线程池中执行耗时操作
ThreadPoolManager.getInstance().execute(() -> {
    List<Data> result = dao.findAll();  // 数据库操作
    
    // 3. 回到EDT更新UI
    SwingUtilities.invokeLater(() -> {
        updateTable(result);
        button.setEnabled(true);  // 恢复按钮
    });
});
```

**已应用的组件**：
| 组件 | 异步操作 |
|------|----------|
| `LoginFrame` | 登录验证 |
| `RegisterFrame` | 用户注册 |
| `BookListPanel` | 加载、搜索、删除、编辑 |
| `UserListPanel` | 加载、搜索、删除、编辑 |
| `BookEditDialog` | 保存图书 |
| `UserEditDialog` | 保存用户 |


                     ┌─────────────────────┐
                     │    DAO 层代码       │
                     │ (UserDao, BookDao)  │
                     └─────────┬───────────┘
                               │ 调用
                               ▼
                     ┌─────────────────────┐
                     │     DBUtil.java     │
                     │    (工具类封装)      │
                     └─────────┬───────────┘
                               │ 调用
                               ▼
                     ┌─────────────────────┐
                     │  ConnectionPool.java│
                     │   (连接池管理)       │
                     │  ├─ 创建连接         │
                     │  ├─ 管理连接         │
                     │  └─ 归还连接         │
                     └─────────┬───────────┘
                               │ JDBC
                               ▼
                     ┌─────────────────────┐
                     │    MySQL 数据库     │
                     │   book_manage       │
                     └─────────────────────┘