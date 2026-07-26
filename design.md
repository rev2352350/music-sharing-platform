# 音乐共享平台 - 系统设计文档

## 一、需求补全与优先级分析

### 1.1 原始需求补全

| 补全项 | 说明 | 优先级 |
|--------|------|--------|
| **权限控制** | RBAC模型：普通用户/管理员，接口级权限校验，资源级权限（歌单私密/公开、下载歌曲仅自己可见） | P0 |
| **隐私控制** | 歌单公开/私密、下载记录仅自己可见、个人资料可设置公开范围、评论可匿名 | P0 |
| **文件上传限制** | 音频≤50MB，封面≤5MB；音频格式：MP3/WAV/FLAC/AAC；图片格式：JPG/PNG/WEBP | P0 |
| **分页与搜索优化** | 全局分页（默认20条/页），搜索支持ES/MySQL FULLTEXT，热门搜索缓存 | P1 |
| **内容审核与举报** | 音乐上传需审核、举报类型（色情/暴力/侵权/其他）、举报状态流转 | P0 |
| **异常处理与空状态** | 统一错误码、全局异常捕获、前端空状态占位、加载骨架屏 | P1 |
| **移动端适配** | 响应式布局，底部播放器，触摸友好交互 | P2 |
| **测试数据** | 内置10首测试音频元数据 + 5个测试用户 + 3个歌单 + 若干评论/动态 | P1 |
| **版权声明** | 教学演示项目，使用测试音频或用户自上传资源，平台不提供盗版音乐 | P0 |
| **通知系统** | 评论/点赞/关注通知、系统公告 | P2 |
| **关注系统** | 用户可关注其他用户，动态流基于关注关系 | P2 |
| **分享功能** | 歌曲/歌单/动态可生成分享链接 | P2 |
| **音频转码** | 上传后自动转码为MP3 128kbps用于流式播放 | P2 |

### 1.2 MVP 功能清单（P0 - 必须实现）

| 模块 | 功能 |
|------|------|
| 用户 | 注册、登录（JWT）、退出、个人资料编辑、个人主页 |
| 音乐 | 上传（OSS）、播放、搜索、详情、收藏、评分、评论 |
| 歌单 | 创建、编辑、删除、添加/移除歌曲、公开/私密设置 |
| 搜索 | 按名称/演唱者/类型/标签搜索、模糊搜索、排序 |
| 社区 | 发布动态（可附带歌曲/歌单）、评论、点赞 |
| 举报 | 举报评论/动态、管理员处理 |
| 管理 | 用户管理、音乐审核、内容删除、基础统计 |
| 推荐 | 热门推荐、最新上传、按类型推荐、基于标签的简单推荐 |
| 隐私 | 歌单公开/私密、下载记录仅自己可见 |

### 1.3 二期增强功能清单（P1-P2）

| 模块 | 功能 | 优先级 |
|------|------|--------|
| 推荐 | 基于评分的协同过滤、猜你喜欢 | P1 |
| 通知 | 站内通知、消息中心 | P2 |
| 关注 | 关注/粉丝、关注动态流 | P2 |
| 分享 | 生成分享链接、社交分享 | P2 |
| 音频 | 自动转码、波形图、歌词同步 | P2 |
| 移动端 | PWA支持、底部播放器优化 | P2 |
| 搜索 | Elasticsearch全文检索 | P1 |
| 社交 | @提及、话题标签 | P2 |

---

## 二、系统架构设计

### 2.1 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | React 18 + TypeScript + Vite + Ant Design 5 + Zustand + React Router 6 |
| 后端 | Spring Boot 3 + MyBatis-Plus + JWT + Swagger |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis（会话、热门数据缓存） |
| 存储 | 云OSS（音频、封面图片） |
| 构建 | Maven |

### 2.2 架构图

```
┌─────────────────────────────────────────────────┐
│                   React SPA                      │
│  (Vite + Ant Design + Zustand + React Router)   │
└──────────────────────┬──────────────────────────┘
                       │ HTTP/REST API
┌──────────────────────▼──────────────────────────┐
│              Spring Boot 应用层                   │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐ │
│  │Controller│ │ Service  │ │  Interceptor     │ │
│  └────┬─────┘ └────┬─────┘ │ (JWT认证/权限)   │ │
│       │            │        └──────────────────┘ │
│  ┌────▼─────┐ ┌────▼─────┐                      │
│  │  Mapper  │ │ OSS SDK  │                      │
│  └────┬─────┘ └────┬─────┘                      │
└───────┼────────────┼────────────────────────────┘
        │            │
   ┌────▼────┐  ┌────▼────┐
   │ MySQL   │  │  云OSS  │
   └─────────┘  └─────────┘
```

### 2.3 核心设计原则

- **前后端分离**：后端仅提供RESTful API，前端SPA独立部署
- **JWT无状态认证**：Access Token(30min) + Refresh Token(7d)
- **统一响应格式**：`{code, message, data}`
- **分页统一**：`{pageNum, pageSize, total, list}`
- **软删除**：所有业务表使用逻辑删除（deleted字段）
- **审计字段**：所有表包含 created_at, updated_at

---

## 三、数据库表设计

### 3.1 ER关系概览

```
User ──1:N──> Playlist ──M:N──> Music (via playlist_music)
User ──1:N──> Collection ──N:1──> Music
User ──1:N──> Rating ──N:1──> Music
User ──1:N──> Comment ──N:1──> Music
User ──1:N──> Post ──1:N──> PostComment
User ──1:N──> Like (polymorphic: post/comment)
User ──1:N──> Report (polymorphic: comment/post/music)
User ──1:N──> PlayRecord ──N:1──> Music
Music ──M:N──> Tag (via music_tag)
Music ──N:1──> Category
```

### 3.2 表结构

#### user 用户表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| username | VARCHAR(50) | UNIQUE, NOT NULL | 用户名 |
| password | VARCHAR(255) | NOT NULL | BCrypt加密 |
| nickname | VARCHAR(50) | NOT NULL | 昵称 |
| avatar | VARCHAR(500) | | 头像URL |
| bio | VARCHAR(500) | | 个人简介 |
| role | TINYINT | NOT NULL, DEFAULT 0 | 0=普通用户, 1=管理员 |
| status | TINYINT | NOT NULL, DEFAULT 1 | 0=禁用, 1=正常 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |
| deleted | TINYINT | NOT NULL, DEFAULT 0 | 逻辑删除 |

#### music 音乐表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| title | VARCHAR(200) | NOT NULL | 歌曲名称 |
| artist | VARCHAR(200) | NOT NULL | 演唱者/演奏者 |
| album | VARCHAR(200) | | 专辑 |
| category_id | BIGINT | FK | 音乐类型 |
| language | VARCHAR(50) | | 语种 |
| release_date | DATE | | 发布时间 |
| duration | INT | | 时长(秒) |
| cover_url | VARCHAR(500) | | 封面图URL |
| file_url | VARCHAR(500) | NOT NULL | 音频文件URL |
| description | TEXT | | 简介 |
| lyrics | TEXT | | 歌词 |
| uploader_id | BIGINT | FK, NOT NULL | 上传者 |
| recommender | VARCHAR(200) | | 推荐者 |
| play_count | INT | DEFAULT 0 | 播放次数 |
| collect_count | INT | DEFAULT 0 | 收藏次数 |
| avg_score | DECIMAL(3,1) | DEFAULT 0 | 平均评分 |
| score_count | INT | DEFAULT 0 | 评分人数 |
| status | TINYINT | DEFAULT 0 | 0=待审核, 1=已通过, 2=已拒绝 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |
| deleted | TINYINT | DEFAULT 0 | |

#### category 音乐类型表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| name | VARCHAR(50) | UNIQUE, NOT NULL | 类型名(流行/摇滚/古典...) |
| sort_order | INT | DEFAULT 0 | 排序 |

#### tag 标签表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| name | VARCHAR(50) | UNIQUE, NOT NULL | 标签名 |

#### music_tag 音乐标签关联表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| music_id | BIGINT | FK, NOT NULL | |
| tag_id | BIGINT | FK, NOT NULL | |
| UNIQUE(music_id, tag_id) | | | |

#### playlist 歌单表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | 创建者 |
| name | VARCHAR(100) | NOT NULL | 歌单名 |
| description | VARCHAR(500) | | 简介 |
| cover_url | VARCHAR(500) | | 封面 |
| is_public | TINYINT | DEFAULT 1 | 1=公开, 0=私密 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |
| deleted | TINYINT | DEFAULT 0 | |

#### playlist_music 歌单音乐关联表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| playlist_id | BIGINT | FK, NOT NULL | |
| music_id | BIGINT | FK, NOT NULL | |
| sort_order | INT | DEFAULT 0 | 排序 |
| created_at | DATETIME | NOT NULL | |
| UNIQUE(playlist_id, music_id) | | | |

#### collection 收藏表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | |
| music_id | BIGINT | FK, NOT NULL | |
| created_at | DATETIME | NOT NULL | |
| UNIQUE(user_id, music_id) | | | |

#### rating 评分表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | |
| music_id | BIGINT | FK, NOT NULL | |
| score | TINYINT | NOT NULL, 1-5 | 评分 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |
| UNIQUE(user_id, music_id) | | | |

#### comment 评论表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | |
| music_id | BIGINT | FK, NOT NULL | |
| content | TEXT | NOT NULL | 评论内容 |
| parent_id | BIGINT | | 父评论ID(支持回复) |
| like_count | INT | DEFAULT 0 | 点赞数 |
| status | TINYINT | DEFAULT 1 | 0=隐藏, 1=正常 |
| created_at | DATETIME | NOT NULL | |
| deleted | TINYINT | DEFAULT 0 | |

#### post 动态表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | 发布者 |
| content | TEXT | NOT NULL | 动态内容 |
| music_id | BIGINT | FK | 关联歌曲 |
| playlist_id | BIGINT | FK | 关联歌单 |
| like_count | INT | DEFAULT 0 | |
| comment_count | INT | DEFAULT 0 | |
| status | TINYINT | DEFAULT 1 | 0=隐藏, 1=正常 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |
| deleted | TINYINT | DEFAULT 0 | |

#### post_comment 动态评论表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| post_id | BIGINT | FK, NOT NULL | |
| user_id | BIGINT | FK, NOT NULL | |
| content | TEXT | NOT NULL | |
| parent_id | BIGINT | | 父评论 |
| like_count | INT | DEFAULT 0 | |
| status | TINYINT | DEFAULT 1 | |
| created_at | DATETIME | NOT NULL | |
| deleted | TINYINT | DEFAULT 0 | |

#### like_record 点赞记录表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | |
| target_id | BIGINT | NOT NULL | 目标ID |
| target_type | TINYINT | NOT NULL | 1=动态, 2=评论 |
| created_at | DATETIME | NOT NULL | |
| UNIQUE(user_id, target_id, target_type) | | | |

#### report 举报表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| reporter_id | BIGINT | FK, NOT NULL | 举报人 |
| target_id | BIGINT | NOT NULL | 目标ID |
| target_type | TINYINT | NOT NULL | 1=评论, 2=动态, 3=音乐 |
| reason | TINYINT | NOT NULL | 1=色情, 2=暴力, 3=侵权, 4=其他 |
| description | VARCHAR(500) | | 补充说明 |
| status | TINYINT | DEFAULT 0 | 0=待处理, 1=已处理-有效, 2=已处理-无效 |
| handler_id | BIGINT | FK | 处理人 |
| handle_remark | VARCHAR(500) | | 处理备注 |
| created_at | DATETIME | NOT NULL | |
| updated_at | DATETIME | NOT NULL | |

#### play_record 播放记录表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK, NOT NULL | |
| music_id | BIGINT | FK, NOT NULL | |
| play_duration | INT | | 实际播放时长(秒) |
| created_at | DATETIME | NOT NULL | |

---

## 四、页面结构设计

### 4.1 页面清单

| 页面 | 路由 | 说明 |
|------|------|------|
| 首页 | / | 推荐轮播 + 热门/最新/分类推荐 |
| 登录 | /login | 登录表单 |
| 注册 | /register | 注册表单 |
| 搜索结果 | /search?q=&type=&sort= | 搜索结果列表 |
| 音乐详情 | /music/:id | 播放器 + 信息 + 评论 |
| 上传音乐 | /upload | 上传表单 |
| 歌单详情 | /playlist/:id | 歌单信息 + 歌曲列表 |
| 创建/编辑歌单 | /playlist/edit/:id? | 歌单编辑 |
| 个人主页 | /user/:id | 公开歌单/收藏/评论/动态 |
| 我的音乐 | /my | 下载的歌/私密歌单 |
| 社区 | /community | 动态流 |
| 管理后台 | /admin/* | 管理功能 |

### 4.2 全局组件

- **顶部导航栏**：Logo、搜索框、用户头像/登录按钮
- **底部播放器**：当前播放歌曲信息、进度条、控制按钮、音量
- **播放列表抽屉**：当前播放队列

---

## 五、REST API 设计

### 5.1 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 5.2 API 列表

#### 认证模块 /api/auth

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/auth/register | 注册 | 公开 |
| POST | /api/auth/login | 登录 | 公开 |
| POST | /api/auth/logout | 退出 | 登录 |
| POST | /api/auth/refresh | 刷新Token | 登录 |

#### 用户模块 /api/users

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/users/:id | 获取用户公开信息 | 公开 |
| PUT | /api/users/profile | 更新个人资料 | 登录 |
| POST | /api/users/avatar | 上传头像 | 登录 |
| GET | /api/users/:id/playlists | 获取用户公开歌单 | 公开 |
| GET | /api/users/:id/collections | 获取用户收藏 | 公开 |
| GET | /api/users/:id/comments | 获取用户评论 | 公开 |
| GET | /api/users/:id/posts | 获取用户动态 | 公开 |
| GET | /api/users/:id/ratings | 获取用户评分 | 公开 |
| GET | /api/users/me/downloads | 获取我下载的歌 | 仅自己 |

#### 音乐模块 /api/music

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/music | 上传音乐 | 登录 |
| GET | /api/music/:id | 获取音乐详情 | 公开 |
| GET | /api/music | 搜索音乐(分页+排序) | 公开 |
| PUT | /api/music/:id | 更新音乐信息 | 上传者/管理员 |
| DELETE | /api/music/:id | 删除音乐 | 上传者/管理员 |
| GET | /api/music/:id/comments | 获取音乐评论 | 公开 |
| GET | /api/music/:id/related | 获取相关推荐 | 公开 |

#### 收藏 /api/collections

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/collections | 收藏歌曲 | 登录 |
| DELETE | /api/collections/:musicId | 取消收藏 | 登录 |
| GET | /api/collections/check/:musicId | 检查是否已收藏 | 登录 |

#### 评分 /api/ratings

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/ratings | 评分(1-5) | 登录 |
| PUT | /api/ratings/:musicId | 修改评分 | 登录 |
| GET | /api/ratings/:musicId | 获取我的评分 | 登录 |

#### 评论 /api/comments

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/comments | 发表评论 | 登录 |
| DELETE | /api/comments/:id | 删除评论 | 作者/管理员 |
| POST | /api/comments/:id/like | 点赞评论 | 登录 |

#### 歌单 /api/playlists

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/playlists | 创建歌单 | 登录 |
| GET | /api/playlists/:id | 获取歌单详情 | 公开/私密仅自己 |
| PUT | /api/playlists/:id | 更新歌单 | 创建者 |
| DELETE | /api/playlists/:id | 删除歌单 | 创建者 |
| POST | /api/playlists/:id/music | 添加歌曲到歌单 | 创建者 |
| DELETE | /api/playlists/:id/music/:musicId | 从歌单移除歌曲 | 创建者 |

#### 动态 /api/posts

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/posts | 发布动态 | 登录 |
| GET | /api/posts | 获取动态列表(分页) | 公开 |
| GET | /api/posts/:id | 获取动态详情 | 公开 |
| DELETE | /api/posts/:id | 删除动态 | 作者/管理员 |
| POST | /api/posts/:id/like | 点赞动态 | 登录 |
| GET | /api/posts/:id/comments | 获取动态评论 | 公开 |
| POST | /api/posts/:id/comments | 评论动态 | 登录 |

#### 举报 /api/reports

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/reports | 提交举报 | 登录 |

#### 推荐 /api/recommend

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/recommend/hot | 热门推荐 | 公开 |
| GET | /api/recommend/new | 最新上传 | 公开 |
| GET | /api/recommend/by-category/:categoryId | 按类型推荐 | 公开 |
| GET | /api/recommend/personal | 个性化推荐 | 登录 |

#### 管理后台 /api/admin

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/admin/stats | 平台统计 | 管理员 |
| GET | /api/admin/users | 用户列表 | 管理员 |
| PUT | /api/admin/users/:id/status | 修改用户状态 | 管理员 |
| GET | /api/admin/music/pending | 待审核音乐 | 管理员 |
| PUT | /api/admin/music/:id/audit | 审核音乐 | 管理员 |
| GET | /api/admin/reports | 举报列表 | 管理员 |
| PUT | /api/admin/reports/:id | 处理举报 | 管理员 |
| GET | /api/admin/categories | 类型管理 | 管理员 |
| POST | /api/admin/categories | 创建类型 | 管理员 |
| PUT | /api/admin/categories/:id | 更新类型 | 管理员 |
| DELETE | /api/admin/categories/:id | 删除类型 | 管理员 |
| GET | /api/admin/tags | 标签管理 | 管理员 |
| POST | /api/admin/tags | 创建标签 | 管理员 |
| DELETE | /api/admin/tags/:id | 删除标签 | 管理员 |

---

## 六、推荐系统设计

### 6.1 MVP版推荐策略

| 推荐类型 | 算法 | 数据源 | 冷启动 |
|----------|------|--------|--------|
| 热门推荐 | 按播放量+收藏量加权排序 | music.play_count, collect_count | 无需用户数据 |
| 最新上传 | 按created_at降序 | music.created_at | 无需用户数据 |
| 按类型推荐 | 按category_id分组排序 | music.category_id | 无需用户数据 |
| 个性化推荐 | 基于标签相似度 | 用户收藏/评分的音乐标签分布 | 退化为热门推荐 |

### 6.2 个性化推荐算法（标签相似度）

```
1. 获取用户最近收藏/高评分(≥4)的音乐集合 M
2. 统计 M 中所有标签的出现频次，得到用户标签偏好向量 V_user
3. 对候选音乐集合 C（未收藏的已审核音乐），计算每首音乐的标签向量 V_music
4. 计算 V_user 与 V_music 的余弦相似度
5. 按相似度降序返回 Top-N
```

### 6.3 二期增强

- 基于用户的协同过滤（User-CF）
- 基于物品的协同过滤（Item-CF）
- 基于播放记录的隐式反馈推荐
- 热度衰减因子（时间越近权重越高）

---

## 七、管理后台设计

### 7.1 功能模块

| 模块 | 功能 |
|------|------|
| 仪表盘 | 用户数、歌曲数、播放量、收藏量、评论量、待审核数 |
| 用户管理 | 列表、搜索、禁用/启用 |
| 音乐管理 | 列表、搜索、审核(通过/拒绝)、删除 |
| 类型管理 | CRUD |
| 标签管理 | CRUD |
| 评论管理 | 列表、搜索、隐藏/显示 |
| 动态管理 | 列表、搜索、隐藏/显示 |
| 举报管理 | 列表、处理(有效/无效) |

---

## 八、项目目录结构

```
music-platform/
├── music-platform-server/          # 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/music/platform/
│       │   ├── MusicPlatformApplication.java
│       │   ├── config/             # 配置类
│       │   ├── controller/         # 控制器
│       │   ├── service/            # 服务接口
│       │   │   └── impl/           # 服务实现
│       │   ├── mapper/             # MyBatis Mapper
│       │   ├── entity/             # 数据库实体
│       │   ├── dto/                # 请求DTO
│       │   ├── vo/                 # 响应VO
│       │   ├── common/             # 通用
│       │   │   ├── result/         # 统一响应
│       │   │   ├── exception/      # 异常处理
│       │   │   └── utils/          # 工具类
│       │   └── interceptor/        # 拦截器
│       └── resources/
│           ├── application.yml
│           ├── mapper/             # XML映射
│           └── db/init.sql         # 初始化脚本
│
├── music-platform-web/             # 前端
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── src/
│       ├── api/                    # API调用
│       ├── components/             # 通用组件
│       │   ├── Player/             # 播放器组件
│       │   └── Common/             # 公共组件
│       ├── pages/                  # 页面
│       ├── store/                  # 状态管理
│       ├── router/                 # 路由
│       ├── utils/                  # 工具
│       ├── hooks/                  # 自定义Hooks
│       ├── styles/                 # 样式
│       ├── layouts/                # 布局
│       ├── App.tsx
│       └── main.tsx
│
└── design.md                       # 设计文档
```

---

## 九、关键实现难点与解决方案

| 难点 | 解决方案 |
|------|----------|
| 音频流式播放 | OSS直接返回URL，前端使用HTML5 Audio API，支持Range请求 |
| 大文件上传 | 前端分片上传 + 后端合并，或使用OSS STS临时凭证客户端直传 |
| 搜索性能 | MySQL FULLTEXT索引 + 查询缓存，二期迁移ES |
| 评分聚合 | 评分变更时异步更新music.avg_score和score_count，避免实时聚合 |
| 播放量统计 | Redis计数器定时批量写入DB，避免高频写入 |
| 推荐冷启动 | 新用户展示热门+最新+分类推荐，有行为后启用个性化推荐 |
| 隐私控制 | 查询层强制过滤：私密歌单仅owner可见，下载记录仅自己可查 |
| 并发收藏/评分 | 数据库UNIQUE约束 + 乐观锁，防止重复操作 |
| JWT安全 | Access Token短期 + Refresh Token长期，Redis黑名单实现主动失效 |
