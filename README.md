# 📚 图书借阅管理系统

基于 **Spring Boot 4.1.0 + Java 21 + MyBatis-Plus + MySQL** 构建的现代化图书借阅管理平台，集成 **AI 知识库** 与 **RAG 智能问答** 能力。

---

## ✨ 功能特性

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
| **健康检查** | 一键检测 DeepSeek API + Ollama 服务 + 知识库状态 |
| **自动降级** | 向量检索不可用时自动回退到 MySQL LIKE 模糊搜索 |

### 🎨 用户体验
| 功能 | 说明 |
|------|------|
| **深色主题** | 全局深色/浅色切换，localStorage 持久化，6 页面统一适配 |
| **侧边栏布局** | 固定左侧导航，分类清晰（业务管理 / 智能服务） |
| **AI 聊天界面** | 类 ChatGPT 风格，Markdown 渲染（marked.js），历史会话管理 |
| **响应式设计** | 基于 Bootstrap 5，适配不同屏幕尺寸 |

---

## 🛠️ 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot | 4.1.0 |
| **Java** | JDK | 21 |
| **ORM** | MyBatis-Plus | 3.5.9 |
| **数据库** | MySQL | 8.0+ |
| **连接池** | HikariCP | (Spring Boot 内置) |
| **文档解析** | Apache Tika | 2.9.2 |
| **PDF 解析** | Apache PDFBox | 3.0.4 |
| **Office 解析** | Apache POI | 5.4.1 |
| **嵌入模型** | Ollama (nomic-embed-text) | 本地部署 |
| **大模型 API** | DeepSeek Chat API | (云端) |
| **前端** | Bootstrap 5 + Bootstrap Icons | 5.3.3 |
| **Markdown 渲染** | marked.js | 15+ |
| **构建工具** | Maven | (Wrapper 内置) |
| **IDE** | VS Code / IntelliJ IDEA | — |

> ⚠️ **注意**: Spring Boot 4.1.0 为非常新的版本，MyBatis-Plus 的自动配置在 Spring Boot 4.x 上不兼容，项目通过 `MyBatisManualConfig` 手动创建 `SqlSessionFactory` Bean 解决。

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
git clone <your-repo-url>
cd "e:\Spring Boot\PJ"
```

### 2. 创建数据库

在 MySQL 中执行 `src/main/resources/sql/schema.sql`：

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

这将创建 `library_db` 数据库及其全部 5 张表，并插入示例数据。

### 3. 配置参数

编辑 `src/main/resources/application.yml`：

```yaml
# 数据库连接（必改）
spring.datasource.username: root
spring.datasource.password: your-password

# DeepSeek API Key（如需 RAG 功能）
deepseek.api-key: your-deepseek-api-key

# Ollama 地址（如需向量检索，默认 11434 无需修改）
ollama.base-url: http://localhost:11434
```

### 4. 启动 Ollama（可选）

```bash
ollama pull nomic-embed-text
ollama serve
```

### 5. 启动项目

```bash
./mvnw spring-boot:run
```

或直接运行 `PjApplication.java`。

### 6. 访问系统

打开浏览器访问 [http://localhost:8080](http://localhost:8080)

---

## 🗄️ 数据库设计

### ER 图概览

```
book_category 1 ──── * book
library_user  1 ──── * borrow_record
book          1 ──── * borrow_record
```

### 表结构

#### book_category（图书分类）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 分类ID |
| name | VARCHAR(100) | 分类名称 |
| description | VARCHAR(500) | 分类描述 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

#### book（图书）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 图书ID |
| category_id | BIGINT (FK) | 所属分类 |
| title | VARCHAR(200) | 书名 |
| author | VARCHAR(100) | 作者 |
| isbn | VARCHAR(20) | ISBN 编号 |
| publisher | VARCHAR(200) | 出版社 |
| status | TINYINT | 0=可借, 1=已借出 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

#### library_user（读者）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 读者ID |
| name | VARCHAR(100) | 姓名 |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(100) | 邮箱 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

#### borrow_record（借阅记录）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 记录ID |
| book_id | BIGINT (FK) | 借阅图书 |
| user_id | BIGINT (FK) | 借阅读者 |
| borrow_date | DATE | 借阅日期 |
| return_date | DATE | 归还日期 |
| status | TINYINT | 0=借阅中, 1=已归还 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

#### knowledge_base（知识库）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 文档ID |
| title | VARCHAR(255) | 文档标题 |
| content | LONGTEXT | 文档全文 |
| file_name | VARCHAR(255) | 文件名 |
| file_type | VARCHAR(50) | 文件类型 |
| embedding | LONGBLOB | 向量嵌入（float 数组序列化） |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

---

## 📡 API 文档

### 业务 CRUD（统一风格）

所有业务实体遵循以下 RESTful 接口模式：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/{resource}` | 查询全部 |
| GET | `/api/{resource}/page?page=1&size=10` | 分页查询 |
| GET | `/api/{resource}/{id}` | 按 ID 查询 |
| POST | `/api/{resource}` | 新增 |
| PUT | `/api/{resource}` | 修改 |
| DELETE | `/api/{resource}/{id}` | 删除 |

**可用资源**:
- `categories` — 图书分类
- `books` — 图书
- `users` — 读者
- `borrow-records` — 借阅记录

### 仪表盘

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/dashboard/stats` | 获取系统统计数据 |

### 知识库

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/knowledge/upload` | 上传文件（multipart/form-data） |
| GET | `/api/knowledge/search?keyword=...` | 语义搜索（cosine 相似度） |
| GET | `/api/knowledge/dbcheck` | 数据库连接检测 |

### AI 聊天

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/chat` | 直接对话 DeepSeek |
| POST | `/api/rag/chat` | RAG 增强问答（检索 → 生成） |
| GET | `/api/rag/health` | 健康检查（DeepSeek + Ollama + 文档数） |
| POST | `/api/rag/repair-embeddings` | 修复缺失的向量嵌入 |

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
├── PjApplication.java              # 启动类 + @MapperScan
├── common/
│   └── Result.java                  # 统一响应封装
├── config/
│   ├── DeepSeekConfig.java          # DeepSeek 配置
│   ├── MyBatisManualConfig.java     # 手动 SqlSessionFactory
│   ├── MyBatisPlusConfig.java       # 分页插件
│   ├── MyMetaObjectHandler.java     # 自动填充时间
│   └── OllamaConfig.java            # Ollama 配置
├── controller/
│   ├── BookCategoryController.java  # 分类管理 API
│   ├── BookController.java          # 图书管理 API
│   ├── BorrowRecordController.java  # 借阅记录 API
│   ├── ChatController.java          # 直连 DeepSeek
│   ├── DashboardController.java     # 数据看板
│   ├── KnowledgeController.java     # 知识库上传/搜索
│   ├── LibraryUserController.java   # 读者管理 API
│   └── RagController.java           # RAG 问答/健康检查
├── entity/
│   ├── Book.java
│   ├── BookCategory.java
│   ├── BorrowRecord.java
│   ├── KnowledgeBase.java
│   └── LibraryUser.java
├── mapper/
│   ├── BookCategoryMapper.java
│   ├── BookMapper.java
│   ├── BorrowRecordMapper.java
│   ├── KnowledgeBaseMapper.java
│   └── LibraryUserMapper.java
└── service/
    ├── BookCategoryService.java
    ├── BookService.java
    ├── BorrowRecordService.java
    ├── KnowledgeBaseService.java     # 自定义业务逻辑
    ├── LibraryUserService.java
    ├── OllamaEmbeddingService.java   # 向量嵌入 + 相似度
    └── impl/
        ├── BookCategoryServiceImpl.java
        ├── BookServiceImpl.java
        ├── BorrowRecordServiceImpl.java
        ├── KnowledgeBaseServiceImpl.java
        └── LibraryUserServiceImpl.java

src/main/resources/
├── application.yml                   # 主配置
├── banner.txt                        # 启动 Banner
├── sql/schema.sql                    # 建表脚本 + 示例数据
└── static/                           # 前端静态页面
    ├── index.html                    # 首页仪表盘
    ├── category.html                 # 分类管理
    ├── book.html                     # 图书管理
    ├── user.html                     # 读者管理
    ├── record.html                   # 借阅记录
    └── rag_test.html                 # AI 聊天界面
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
返回流式/完整响应给前端
```

### 降级策略

- 若 Ollama 不可用 → 自动回退到 MySQL `LIKE` 模糊搜索
- 若 DeepSeek API 不可用 → 返回知识库检索结果作为参考
- 若知识库无匹配 → 提示"未找到相关知识"

---

## 🎨 前端页面一览

| 页面 | 路由 | 说明 |
|------|------|------|
| 📊 首页 | `/` | 数据看板 + 快捷入口 |
| 📁 分类管理 | `/category.html` | 图书分类 CRUD |
| 📚 图书管理 | `/book.html` | 图书信息 CRUD |
| 👥 读者管理 | `/user.html` | 读者信息 CRUD |
| 📝 借阅记录 | `/record.html` | 借阅/归还操作 |
| 🤖 AI 知识库 | `/rag_test.html` | ChatGPT 风格 RAG 问答 |

所有页面支持 **深色/浅色主题切换**，设置通过 `localStorage` 持久化。

---

## ⚙️ 常见问题

### 启动报错 "SqlSessionFactory" 缺失

Spring Boot 4.1.0 不兼容 MyBatis-Plus 自动配置。解决方案已内置：
`MyBatisManualConfig.java` 手动创建 Bean。如果还有问题，检查该类是否正确注入 `MetaObjectHandler`。

### 向量搜索返回空结果

1. 检查 Ollama 是否运行：`ollama serve`
2. 检查模型是否已拉取：`ollama pull nomic-embed-text`
3. 调用 `POST /api/rag/repair-embeddings` 修复已有记录的嵌入
4. 系统会自动降级到 LIKE 搜索

### DeepSeek API 调用失败

1. 检查 `application.yml` 中 `deepseek.api-key` 是否正确
2. 调用 `GET /api/rag/health` 查看具体错误信息

### 数据库连接失败

1. 确认 MySQL 服务已启动
2. 确认用户名密码正确
3. 执行 `GET /api/knowledge/dbcheck` 快速诊断

> 💡 如有问题或建议，欢迎提交 Issue 或 Pull Request。
