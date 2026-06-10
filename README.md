# 学生管理系统

基于 **Servlet + JSP + MySQL** 构建的学生信息管理系统，提供用户认证、学生信息 CRUD、角色权限管理等功能。

---

## 系统架构

```
用户浏览器 -->|:8000| Tomcat (Servlet + JSP) -->|JDBC| MySQL 8.0
```

| 层级 | 技术 | 职责 |
|------|------|------|
| **JSP 视图层** | JSP + JSTL + CSS + JavaScript | 页面渲染、用户交互、表单校验 |
| **Filter 层** | Java Servlet Filter | 统一编码处理、登录鉴权 |
| **Servlet 层** | Java Servlet | RESTful API、请求校验、业务逻辑 |
| **DAO 层** | JDBC + HikariCP | 数据持久化、PreparedStatement 防注入 |
| **工具层** | Java | 密码哈希(BCrypt)、JSON 序列化、连接池管理 |

---

## 数据设计

- **数据库**: MySQL 8.0，字符集 utf8mb4
- **连接池**: HikariCP

### users 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT PK | 自增主键 |
| username | VARCHAR(50) UK | 用户名 |
| password | VARCHAR(255) | 密码(BCrypt) |
| nickname | VARCHAR(100) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| role | ENUM('admin','user') | 角色 |
| status | TINYINT | 1:启用 0:禁用 |

### students 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT PK | 自增主键 |
| student_no | VARCHAR(20) UK | 学号 |
| name | VARCHAR(100) | 姓名 |
| gender | ENUM('男','女') | 性别 |
| age | INT | 年龄 |
| class_name | VARCHAR(100) | 班级 |
| major | VARCHAR(100) | 专业 |
| phone | VARCHAR(20) | 联系电话 |
| email | VARCHAR(100) | 邮箱 |
| address | VARCHAR(255) | 地址 |
| enrollment_date | DATE | 入学日期 |
| status | TINYINT | 1:在读 0:离校 |

---

## 技术栈

- **后端**: Java 17 + Servlet 4.0 + JSP 2.3 + JSTL + Tomcat 9
- **前端**: JSP + CSS3 + JavaScript + Font Awesome 6
- **数据库**: MySQL 8.0
- **安全**: BCrypt 密码哈希 (jBCrypt)
- **日志**: SLF4J + Logback
- **部署**: Docker + Docker Compose

---

## 启动指南

1. 确保 Docker Desktop 已启动
2. 在项目根目录执行：
   ```bash
   docker compose up --build
   ```
3. 等待容器启动完成（首次构建约 3-5 分钟）
4. 浏览器访问 **http://localhost:8000**

---

## 服务地址

| 服务 | 地址 |
|------|------|
| **系统入口** | http://localhost:8000 |
| **数据库** | localhost:3306 (user: root / pass: root) |

---

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | zhangsan | 123456 |
| 普通用户 | lisi | 123456 |

> 密码安全机制：init.sql 存储明文种子密码 → AppInitListener 启动时自动升级为 BCrypt 哈希 → LoginServlet 登录时兜底升级。

---

## 功能介绍

1. **用户认证** — 登录 / 注册 / 退出，Session 鉴权，未登录自动跳转
2. **学生管理** — 学生信息增删改查，支持按学号/姓名/班级/专业搜索，分页浏览
3. **用户管理** (管理员) — 用户增删改查，角色分配，账号启用/禁用
4. **个人中心** — 查看/编辑个人信息，修改密码
5. **仪表盘** — 系统概览统计（用户总数、学生总数、在读/离校统计）

### 权限控制

| 功能 | 管理员 | 普通用户 |
|------|--------|----------|
| 仪表盘 | ✅ | ✅ |
| 学生管理 | ✅ | ✅ |
| 用户管理 | ✅ | ❌ |
| 个人中心 | ✅ | ✅ |

### 业务规则

- 管理员不能修改自己的角色、不能禁用/删除自己的账号
- 新注册用户默认为普通用户角色
- 邮箱/手机号选填，填写时自动校验格式
- 删除操作二次确认，防止误操作

---

## 项目结构

```
label-3377/
├── README.md                          # 项目文档
├── docker-compose.yml                 # Docker 编排配置
├── db/
│   └── init.sql                       # 数据库初始化脚本 (建表+种子数据)
└── backend/                           # 后端工程 (Servlet + JSP)
    ├── Dockerfile                     # Maven 多阶段构建 + Tomcat 运行
    ├── pom.xml                        # Maven 依赖管理
    ├── settings.xml                   # Maven 阿里云镜像加速
    └── src/main/
        ├── java/com/studentmgmt/
        │   ├── model/                 # 数据模型 (User, Student, Result)
        │   ├── dao/                   # 数据访问层 (UserDao, StudentDao)
        │   ├── servlet/               # Servlet 控制器 (页面路由 + RESTful API)
        │   ├── filter/                # 过滤器 (编码, 鉴权)
        │   ├── listener/              # 监听器 (启动初始化)
        │   └── util/                  # 工具类 (DB, Password, JSON)
        ├── resources/
        │   └── logback.xml            # 日志配置
        └── webapp/
            ├── index.jsp              # 入口重定向
            ├── static/
            │   ├── css/style.css      # 全局样式
            │   └── js/common.js       # 通用JS工具
            └── WEB-INF/
                ├── web.xml            # Servlet/Filter 配置
                └── views/             # JSP 页面
                    ├── login.jsp      # 登录页
                    ├── register.jsp   # 注册页
                    ├── dashboard.jsp  # 仪表盘
                    ├── students.jsp   # 学生管理
                    ├── users.jsp      # 用户管理
                    ├── profile.jsp    # 个人中心
                    ├── layout/        # 布局组件 (header/sidebar/footer)
                    └── error/         # 错误页 (404/500)
```

---

## 常见问题

**Q: 首次启动很慢？**
A: Maven 首次构建需要下载依赖，约 3-5 分钟，后续构建会使用缓存。

**Q: 数据库连接失败？**
A: 确保 MySQL 容器健康检查通过后才启动后端（已通过 `depends_on + healthcheck` 配置）。

**Q: 端口冲突？**
A: 默认使用 8000(应用)、3306(数据库)，如有冲突请修改 `docker-compose.yml` 端口映射。

**Q: 密码无法登录？**
A: 执行 `docker compose down -v && docker compose up --build` 清除旧数据重新初始化。

**Q: 需要重置数据？**
A: `docker compose down -v` 删除数据卷后重新 `docker compose up --build`。
