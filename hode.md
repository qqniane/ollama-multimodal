# 基于SpringAI的Ollama多模态图文系统 — 实施计划

## Context
从零搭建一个前后端分离的多模态图文生成系统。前端 Vue3 + Element Plus，后端 Spring Boot 3 + MyBatis-Plus，集成 Ollama(llava:7b) 做图像描述、Stable Diffusion WebUI API 做文本生图，JWT 认证，本地文件存储。

---

## 1. 项目结构

```
stu/
├── backend/                          # Spring Boot 3 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/stu/
│       │   ├── StuApplication.java
│       │   ├── config/               # SecurityConfig, JwtConfig, MyBatisPlusConfig, WebConfig, OllamaConfig, SdConfig
│       │   ├── controller/           # AuthController, UserController, GenerationController, RecordController, FavoriteController
│       │   ├── service/              # 接口 + impl/
│       │   ├── mapper/               # MyBatis-Plus Mapper
│       │   ├── entity/               # User, GenerationRecord, Favorite
│       │   ├── dto/                  # 请求体
│       │   ├── vo/                   # Result<T> 统一返回
│       │   ├── utils/                # JwtUtils, FileUtils
│       │   └── exception/            # GlobalExceptionHandler, BusinessException
│       └── resources/
│           ├── application.yml
│           └── db/init.sql
├── frontend/                         # Vue3 + Element Plus
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/index.js
│       ├── api/                      # request.js, auth.js, generation.js, record.js, favorite.js
│       ├── views/                    # Login, Home, TextToImage, ImageToText, Multimodal, History, Profile
│       ├── components/               # AppHeader, ImageCard, UploadWidget
│       ├── stores/user.js            # Pinia
│       └── utils/
└── uploads/                          # 本地文件存储目录
    ├── avatars/
    ├── inputs/
    └── outputs/
```

---

## 2. 数据库设计（OllamaDB）

### user
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 用户ID |
| username | VARCHAR(50) UNIQUE NOT NULL | 用户名 |
| password | VARCHAR(255) NOT NULL | BCrypt加密 |
| phone | VARCHAR(20) | 手机号 |
| avatar | VARCHAR(500) | 头像URL |
| deleted | TINYINT DEFAULT 0 | 逻辑删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### generation_record
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 记录ID |
| user_id | BIGINT NOT NULL | 用户ID |
| type | VARCHAR(20) NOT NULL | IMAGE_GEN / TEXT_DESC / MIXED |
| input_text | TEXT | 输入文本 |
| input_image_url | VARCHAR(500) | 输入图片URL |
| output_content | TEXT | 输出文本内容 |
| output_image_urls | JSON | 输出图片URL列表 |
| style | VARCHAR(50) | 风格 |
| size | VARCHAR(20) | 图片尺寸 |
| deleted | TINYINT DEFAULT 0 | 逻辑删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### favorite
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 收藏ID |
| user_id | BIGINT NOT NULL | 用户ID |
| record_id | BIGINT NOT NULL | 关联记录ID |
| deleted | TINYINT DEFAULT 0 | 逻辑删除 |
| create_time | DATETIME | 创建时间 |

---

## 3. API 端点设计

| Method | Path | 说明 | 认证 |
|--------|------|------|------|
| POST | /api/auth/register | 注册 | N |
| POST | /api/auth/login | 登录 | N |
| GET | /api/user/profile | 获取个人信息 | Y |
| PUT | /api/user/profile | 修改个人信息 | Y |
| PUT | /api/user/password | 修改密码 | Y |
| POST | /api/generation/text-to-image | 文本生图 | Y |
| POST | /api/generation/image-to-text | 图像描述 | Y |
| POST | /api/generation/multimodal | 图文混合 | Y |
| GET | /api/records | 历史记录列表(分页+筛选) | Y |
| GET | /api/records/{id} | 记录详情 | Y |
| DELETE | /api/records/{id} | 删除记录 | Y |
| POST | /api/favorites/{recordId} | 收藏 | Y |
| DELETE | /api/favorites/{recordId} | 取消收藏 | Y |
| GET | /api/favorites | 收藏列表 | Y |
| GET | /api/user/stats | 使用统计 | Y |

统一返回格式：
```json
{ "code": 200, "message": "success", "data": {} }
```

---

## 4. 后端实现步骤

### Step 1 — 初始化 Spring Boot 项目
- pom.xml: spring-boot-starter-web, mybatis-plus-boot-starter, mysql-connector, spring-ai-ollama, jjwt, bcrypt
- application.yml: 数据库连接(OllamaDB)、Ollama地址、SD地址、JWT密钥、文件上传路径、端口8080

### Step 2 — 数据库初始化
- db/init.sql 完整建表语句
- MyBatis-Plus 配置：逻辑删除、分页插件、自动填充

### Step 3 — 基础配置类
- SecurityConfig: 放行 /api/auth/**, 其余需认证
- JwtConfig + JwtUtils: token 生成/验证
- WebConfig: CORS 允许前端跨域
- OllamaConfig: SpringAI Ollama ChatClient Bean
- SdConfig: RestTemplate Bean 调用 SD WebUI API

### Step 4 — 统一返回 & 异常处理
- Result<T> 类
- GlobalExceptionHandler
- BusinessException

### Step 5 — 认证模块
- entity/User, mapper/UserMapper
- dto/LoginRequest, RegisterRequest
- service/UserService: register(BCrypt), login(JWT)
- controller/AuthController

### Step 6 — 用户模块
- controller/UserController: profile CRUD, changePassword, stats
- 头像上传 + FileUtils

### Step 7 — 生成模块（核心）
- entity/GenerationRecord, mapper/GenerationRecordMapper
- service/GenerationService:
  - textToImage: 调 SD WebUI txt2img API，参数组装(style→prompt前缀, size→width/height)
  - imageToText: 读图片→base64 → 调 Ollama llava:7b，返回描述文本
  - multimodal: 图片+文本 → Ollama llava 生成融合内容
- controller/GenerationController

### Step 8 — 记录 & 收藏模块
- RecordController: 列表分页、详情、删除
- FavoriteController: 收藏/取消/列表

### Step 9 — 使用统计
- GET /api/user/stats: 统计各类型生成数量、总生成数

---

## 5. 前端实现步骤

### Step 1 — 初始化 Vite + Vue3 项目
- npm create vite@latest frontend -- --template vue
- 安装依赖: element-plus, vue-router, pinia, axios, @element-plus/icons-vue

### Step 2 — 基础框架
- main.js: 注册 Element Plus、Router、Pinia
- App.vue: 全局布局 + <router-view>
- router/index.js: 路由表 + 导航守卫(beforeEach 检查 token)
- api/request.js: axios 实例 + 请求拦截器(加token) + 响应拦截器(统一错误处理)
- stores/user.js: Pinia user store

### Step 3 — 登录/注册页
- Login.vue: 登录表单 + 注册表单切换
- 登录成功后存 token + 跳转首页

### Step 4 — 首页
- Home.vue: 欢迎语 + 功能入口卡片(grid 布局)
- AppHeader.vue: 顶部导航栏(logo + 菜单 + 用户头像下拉)

### Step 5 — 文本生图页
- TextToImage.vue: 提示词输入 + 风格选择(下拉) + 尺寸选择 + 数量 + 生成按钮
- 生成中 loading 状态
- 结果展示(ImageCard.vue): 图片+操作按钮(下载/复制/重新生成/收藏/删除)
- 调用 POST /api/generation/text-to-image

### Step 6 — 图像描述页
- ImageToText.vue: UploadWidget 上传组件 + 图片预览
- 自动触发 Ollama 描述生成
- 结果文本展示 + 编辑/复制/导出

### Step 7 — 图文创作页
- Multimodal.vue: 文本输入 + 图片上传 + 生成
- 结果一体化展示

### Step 8 — 历史记录页
- History.vue: 搜索栏 + 筛选(类型/时间) + 分页列表 + 批量操作

### Step 9 — 个人中心页
- Profile.vue: 信息编辑 + 密码修改 + 收藏管理 + 使用统计

---

## 6. 关键默认值

| 配置项 | 值 |
|--------|-----|
| Ollama 地址 | http://localhost:11434 |
| llava 模型 | llava:7b |
| SD WebUI 地址 | http://localhost:7860 |
| 文件存储 | ./uploads/ |
| 文件大小限制 | 10MB |
| 图片格式 | jpg/png/webp |
| 风格选项 | 无/写实/动漫/油画/素描/水彩/赛博朋克/像素风 |
| 尺寸选项 | 512x512 / 768x512 / 768x768 / 1024x768 |
| 后端端口 | 8080 |
| 前端端口 | 5173 |

---

## 7. 验证方式

1. 启动 MySQL，执行 init.sql 建库建表
2. 启动后端 `mvn spring-boot:run`，确认 8080 端口无报错
3. 启动前端 `npm run dev`，确认 5173 可访问
4. 测试注册/登录流程 → 首页 → 文本生图 → 图像描述 → 图文创作 → 历史记录 → 收藏 → 个人中心
5. 用 Postman 验证各 API 返回格式 `{code, message, data}`

---

## 8. 前端路由（完整）

```
/login          → Login.vue
/               → Home.vue          (需认证)
/text-to-image  → TextToImage.vue   (需认证)
/image-to-text  → ImageToText.vue   (需认证)
/multimodal     → Multimodal.vue    (需认证)
/history        → History.vue       (需认证)
/profile        → Profile.vue       (需认证)
```

## 9. 实现顺序（共约 50+ 文件）

优先顺序：数据库 → 后端配置 → 认证 → 生成核心 → 记录/收藏 → 前端框架 → 页面
