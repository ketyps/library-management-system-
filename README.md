# 📚 图书借阅管理系统

基于 **Spring Boot 4.1.0 + Java 21 + MyBatis-Plus + MySQL** 构建的现代化图书借阅管理平台，集成 **用户权限管理**、**AI 知识库** 与 **RAG 智能问答** 能力。

---

## ✨ 功能特性

### 🔐 用户与权限管理
| 模块 | 功能 |
|------|------|
| **登录/注册** | 用户可自行注册账户，管理员预置 `admin / 123456` |
| **权限控制** | 按用户角色（ADMIN/USER）控制菜单显示与 API 访问 |
| **权限开关** | 管理员可独立开关每个用户的权限（图书/分类/读者/借阅/AI） |
| **用户管理** | 管理员可创建/编辑/禁用/删除系统用户，支持修改密码 |

### 📖 业务管理
| 模块 | 功能 |
|------|------|
| **分类管理** | 图书分类的增、删、改、查 |
| **图书管理** | 图书信息维护（书名、作者、分类、ISBN、出版社、状态） |
| **读者管理** | 读者信息维护（姓名、手机号、邮箱） |
| **借阅记录** | 新增借阅、归还图书、快速归还、借阅状态跟踪 |
| **数据看板** | 首页汇总统计（分类数、图书数、读者数、借阅记录数） |

### 🤖 AI 智能
| 模块 | 功能 |
|------|------|
| **知识库上传** | 支持 TXT / Markdown / PDF / DOCX 文件上传与全文解析 |
| **向量语义检索** | 基于 Ollama 本地嵌入模型（nomic-embed-text）的向量相似度搜索 |
| **RAG 智能问答** | 检索知识库 Top-3 → 构建提示词 → 调用 DeepSeek API 生成回答 |
| **直连对话** | 直接与 DeepSeek 对话（不依赖知识库） |
| **自动降级** | 向量检索不可用时自动回退到 MySQL LIKE 模糊搜索 |

### 🎨 用户体验
| 功能 | 说明 |
|------|------|
| **深色主题** | 全局深色/浅色切换，localStorage 持久化，6 页面统一适配 |
| **侧边栏布局** | 固定左侧导航，分类清晰（业务管理/系统管理/智能服务） |
| **AI 聊天界面** | 类 ChatGPT 风格，Markdown 渲染（marked.js），历史会话管理 |
| **响应式设计** | 基于 Bootstrap 5，适配不同屏幕尺寸 |

---

## 🛠️ 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot | 4.1.0 |
| **Java** | JDK | 21+ |
| **ORM** | MyBatis-Plus | 3.5.9 |
| **安全性** | Spring Security Crypto (BCrypt) | 7.1.0 |
| **数据库** | MySQL | 8.0+ |
| **连接池** | HikariCP | (Spring Boot 内置) |
| **文档解析** | Apache Tika | 2.9.2 |
| **嵌入模型** | Ollama (nomic-embed-text) | 本地部署 |
| **大模型 API** | DeepSeek Chat API | (云端) |
| **前端** | Bootstrap 5 + Bootstrap Icons | 5.3.3 |
| **Markdown 渲染** | marked.js | 15+ |
| **构建工具** | Maven | (Wrapper 内置) |

---

## 📋 系统要求

- **JDK 21** 或更高版本
- **Maven 3.8+**（或使用项目内 `mvnw`）
- **MySQL 8.0+**
- **Ollama**（可选，用于向量检索，[下载地址](https://ollama.com/)）
- **DeepSeek API Key**（可选，用于 RAG 问答）

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/ketyps/library-management-system-.git
cd library-management-system
```

### 2. 创建数据库

在 MySQL 中执行建表脚本：

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

这将创建 `library_db` 数据库及其全部 6 张表（含 `sys_user` 系统用户表），并插入示例数据。

> 如果已有旧表，也可以单独创建 `sys_user` 表：
> ```bash
> mysql -u root -p library_db < src/main/resources/sql/migrate-sys-user.sql
> ```

### 3. 配置参数

方式一（推荐）：复制本地配置模板并填入真实值

```bash
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
```

编辑 `application-local.yml`：

```yaml
spring:
  datasource:
    password: your-mysql-password-here    # 数据库密码（必填）

deepseek:
  api-key: your-deepseek-api-key-here     # DeepSeek API Key（如需 RAG 功能）
```

然后以 `local` profile 启动：

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

方式二：直接设置环境变量（适用于 CI/CD）

```bash
export DB_PASSWORD=your-mysql-password
export DEEPSEEK_API_KEY=your-deepseek-api-key
./mvnw spring-boot:run
```

> 仓库中的 `application.yml` 仅包含占位符（`${DB_PASSWORD:}`），不包含任何真实凭据。
> 如需查看 SQL 日志，本地开发时可加 `--spring.profiles.active=dev` 启用 `log-impl`。

### 4. 启动项目

```bash
./mvnw spring-boot:run
```

或直接在 IDE 中运行 `PjApplication.java`。

启动后会自动创建管理员账户：**`admin`** / **`123456`**

### 5. 访问系统

打开浏览器访问 [http://localhost:8080/login.html](http://localhost:8080/login.html)

---

## 🔐 登录与权限说明

| 账户 | 密码 | 角色 | 说明 |
|------|------|------|------|
| `admin` | `123456` | **ADMIN** | 系统管理员，拥有全部权限 |
| 自行注册 | 自行设置 | **USER** | 默认拥有图书、借阅、AI 三项权限 |

### 权限矩阵

| 权限 | 说明 | 普通用户默认 | 管理员 |
|------|------|:---:|:---:|
| `book` | 图书管理（查看+操作） | ✅ | ✅ |
| `category` | 分类管理 | ❌ | ✅ |
| `user` | 读者管理 | ❌ | ✅ |
| `borrow` | 借阅记录 | ✅ | ✅ |
| `ai` | AI 知识库 | ✅ | ✅ |
| 系统用户管理 | 管理登录账户 | ❌ | ✅ |

管理员登录后可在侧边栏 **「系统用户」** 页面，通过可视化开关随时调整普通用户的权限。

---

## 🗄️ 数据库设计

### ER 图概览

```
sys_user              # 系统登录用户（新增）
book_category 1 ──── * book
library_user  1 ──── * borrow_record
book          1 ──── * borrow_record
```

### 表清单

| 表名 | 说明 | 新增/已有 |
|------|------|:-------:|
| `sys_user` | 系统用户（登录账户、角色、权限） | **🆕 新增** |
| `book_category` | 图书分类 | 已有 |
| `book` | 图书信息 | 已有 |
| `library_user` | 读者（借书人） | 已有 |
| `borrow_record` | 借阅记录 | 已有 |
| `knowledge_base` | 知识库文档 | 已有 |

---

## 📡 API 文档

### 认证接口

| 方法 | 路径 | 说明 | 需登录 |
|:----:|------|:----:|:-----:|
| POST | `/api/auth/login` | 登录 | ❌ |
| POST | `/api/auth/register` | 注册新账户 | ❌ |
| POST | `/api/auth/logout` | 登出 | ✅ |
| GET | `/api/auth/me` | 获取当前用户信息 | ✅ |

### 系统用户管理（仅 ADMIN）

| 方法 | 路径 | 说明 |
|:----:|------|:----:|
| GET | `/api/sys-users` | 查询全部用户 |
| GET | `/api/sys-users/page` | 分页查询 |
| GET | `/api/sys-users/{id}` | 按 ID 查询 |
| POST | `/api/sys-users` | 新增用户 |
| PUT | `/api/sys-users` | 修改用户信息 |
| PUT | `/api/sys-users/password` | 修改用户密码 |
| PUT | `/api/sys-users/permissions` | 开关用户权限 |
| DELETE | `/api/sys-users/{id}` | 删除用户 |

### 业务 CRUD（统一风格）

| 方法 | 路径 | 说明 |
|:----:|------|:----:|
| GET | `/api/{resource}` | 查询全部 |
| GET | `/api/{resource}/page?page=1&size=10` | 分页查询 |
| GET | `/api/{resource}/{id}` | 按 ID 查询 |
| POST | `/api/{resource}` | 新增 |
| PUT | `/api/{resource}` | 修改 |
| DELETE | `/api/{resource}/{id}` | 删除 |

**可用资源**: `categories`(分类)、`books`(图书)、`users`(读者)、`borrow-records`(借阅记录)

### 仪表盘

| 方法 | 路径 | 说明 |
|:----:|------|:----:|
| GET | `/api/dashboard/stats` | 获取系统统计数据 |

### 知识库 & AI

| 方法 | 路径 | 说明 |
|:----:|------|:----:|
| POST | `/api/knowledge/upload` | 上传文件（multipart/form-data） |
| GET | `/api/knowledge/search?keyword=...` | 语义搜索 |
| POST | `/api/rag/chat` | RAG 增强问答 |
| POST | `/api/config/deepseek-key` | 动态更新 API Key |

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

---

## 🏗️ 项目结构

```
src/main/java/com/example/pj/
├── PjApplication.java                  # 启动类
├── common/
│   ├── AuthContext.java                # 当前用户上下文（ThreadLocal）
│   ├── GlobalExceptionHandler.java     # 全局异常处理
│   ├── Result.java                     # 统一响应封装
│   └── SessionManager.java             # Token 会话管理
├── config/
│   ├── AdminInitializer.java           # 自动创建 admin 管理员
│   ├── AuthInterceptor.java            # 登录拦截器
│   ├── DeepSeekConfig.java             # DeepSeek 配置
│   ├── MyBatisManualConfig.java        # 手动 SqlSessionFactory
│   ├── MyBatisPlusConfig.java          # 分页插件
│   ├── MyMetaObjectHandler.java        # 自动填充时间
│   ├── OllamaConfig.java               # Ollama 配置
│   └── WebConfig.java                  # 拦截器注册 + CORS
├── controller/
│   ├── AuthController.java             # 登录/注册/登出
│   ├── BookCategoryController.java     # 分类管理
│   ├── BookController.java             # 图书管理
│   ├── BorrowRecordController.java     # 借阅记录
│   ├── ChatController.java             # 直连 DeepSeek
│   ├── ConfigController.java           # 动态 API Key
│   ├── DashboardController.java        # 数据看板
│   ├── KnowledgeController.java        # 知识库上传/搜索
│   ├── LibraryUserController.java      # 读者管理
│   ├── RagController.java              # RAG 问答
│   └── SysUserController.java          # 系统用户管理
├── entity/
│   ├── Book.java / BookCategory.java
│   ├── BorrowRecord.java / KnowledgeBase.java
│   ├── LibraryUser.java
│   └── SysUser.java                    # 系统用户实体
├── mapper/                             # MyBatis-Plus Mapper
└── service/                            # 业务服务层

src/main/resources/
├── application.yml                     # 主配置（数据库/API密钥/自动建表）
├── banner.txt                          # 启动 Banner
├── sql/
│   ├── schema.sql                      # 完整建表脚本
│   ├── migrate-sys-user.sql            # sys_user 表迁移
│   └── migrate-sys-user-fields.sql     # email/phone 字段迁移
└── static/
    ├── login.html                      # 登录/注册页
    ├── index.html                      # 首页仪表盘
    ├── category.html / book.html
    ├── user.html / record.html
    ├── rag_test.html                   # AI 聊天界面
    ├── admin/users.html                # 系统用户管理（管理员）
    └── js/auth.js                      # 前端认证工具库
```

---

## 🔄 RAG 工作流程

```
用户提问
    │
    ▼
Ollama 将问题转为向量 (embedding)
    │
    ▼
与知识库中所有文档计算余弦相似度
    │
    ▼
选取 Top-3 最相关文档
    │
    ▼
构建 RAG 提示词 (知识上下文 + 问题)
    │
    ▼
调用 DeepSeek API 生成回答
    │
    ▼
返回响应给前端
```

### 降级策略

- 若 Ollama 不可用 → 自动回退到 MySQL `LIKE` 模糊搜索
- 若 DeepSeek API 不可用 → 返回知识库检索结果作为参考
- 若知识库无匹配 → 提示"未找到相关知识"

---

## 🎨 前端页面一览

| 页面 | 路由 | 说明 |
|:----:|------|:----:|
| 🔐 登录/注册 | `/login.html` | 用户登录与账户注册 |
| 📊 首页 | `/` | 数据看板 + 快捷入口 |
| 📁 分类管理 | `/category.html` | 图书分类 CRUD |
| 📚 图书管理 | `/book.html` | 图书信息 CRUD |
| 👥 读者管理 | `/user.html` | 读者信息 CRUD |
| 📝 借阅记录 | `/record.html` | 借阅/归还操作 |
| 🤖 AI 知识库 | `/rag_test.html` | ChatGPT 风格 RAG 问答 |
| 🔒 系统用户 | `/admin/users.html` | 用户管理与权限开关（管理员） |

所有页面支持 **深色/浅色主题切换**，设置通过 `localStorage` 持久化。

---

## ⚙️ 常见问题

### 启动后访问被重定向到登录页

系统默认为所有 `/api/**` 接口开启登录校验。直接访问 `http://localhost:8080` 可正常查看首页，操作数据时会自动跳转登录。

### 如何创建新用户？

1. 管理员登录后 → 侧边栏 **「系统用户」** → 点击 **「新增用户」**
2. 或直接在登录页点击 **「注册新账号」** 自行注册（默认获得 book、borrow、ai 权限）

### 向量搜索返回空结果

1. 检查 Ollama 是否运行：`ollama serve`
2. 检查模型是否已拉取：`ollama pull nomic-embed-text`
3. 调用 `POST /api/rag/repair-embeddings` 修复已有记录的嵌入
4. 系统会自动降级到 LIKE 搜索

### DeepSeek API 调用失败

1. 检查 `application.yml` 中 `deepseek.api-key` 是否正确
2. 在前端 AI 页面点击齿轮图标可动态更新 API Key

### 数据库连接失败

1. 确认 MySQL 服务已启动
2. 确认用户名密码正确
3. 执行 `GET /api/knowledge/dbcheck` 快速诊断

---

> 💡 如有问题或建议，欢迎提交 Issue 或 Pull Request。
