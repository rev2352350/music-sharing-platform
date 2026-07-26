# 🎵 音乐共享平台 Music Sharing Platform

基于 Spring Boot 3 + React 18 的全栈音乐共享社区平台，支持音乐上传/播放/搜索、社区动态、好友私聊、智能推荐等功能。

> 同济大学计算机科学与技术专业小学期课程实践项目，使用华为云码道（CodeArts）代码智能体辅助开发。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | React 18 + TypeScript + Vite + Ant Design 5 + Zustand + React Router 6 |
| 后端 | Spring Boot 3 + MyBatis-Plus + JWT |
| 数据库 | MySQL 8.0 |
| 存储 | 本地文件系统 |

## 功能模块

| 模块 | 功能 |
|------|------|
| 用户 | 注册、登录（JWT双Token）、退出、个人资料编辑、头像上传 |
| 音乐 | 上传、播放、搜索、详情、收藏、评分、评论、歌词显示、分享到社区 |
| 歌单 | 创建、编辑、删除、添加/移除歌曲、公开/私密设置 |
| 社区 | 发布动态、搜索选歌分享、评论、点赞（切换模式） |
| 好友 | 加好友、同意/拒绝、好友列表、状态查询 |
| 私聊 | 发送消息、聊天列表、聊天窗口 |
| 通知 | 评论通知、好友请求通知、私聊消息通知、全部已读 |
| 推荐 | 热门推荐、最新上传、分类推荐、标签相似度个性化推荐 |
| 管理 | 用户管理、音乐审核、统计仪表盘 |
| 播放器 | 进度条、时间显示、音量控制、单曲循环 |

## 项目结构

```
├── design.md                       # 系统设计文档
├── music-platform-server/          # 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/music/platform/
│       │   ├── config/             # 配置类（JWT、CORS、Security、上传）
│       │   ├── controller/         # REST控制器
│       │   ├── service/impl/       # 业务逻辑实现
│       │   ├── mapper/             # MyBatis-Plus Mapper
│       │   ├── entity/             # 数据库实体
│       │   ├── dto/                # 请求DTO
│       │   ├── vo/                 # 响应VO
│       │   └── common/             # 统一响应、异常处理、工具类
│       └── resources/
│           ├── application.yml
│           └── db/init.sql         # 数据库初始化脚本
│
└── music-platform-web/             # 前端
    ├── package.json
    ├── vite.config.ts
    └── src/
        ├── api/                    # API调用封装
        ├── components/Player/      # 底部播放器组件
        ├── layouts/                # 主布局（导航栏+播放器）
        ├── pages/                  # 页面组件
        ├── store/                  # Zustand状态管理
        └── utils/                  # 工具函数（axios封装、Token刷新）
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0+

### 1. 初始化数据库

```sql
CREATE DATABASE music_platform DEFAULT CHARACTER SET utf8mb4;
```

执行初始化脚本：

```bash
mysql -u root -p music_platform < music-platform-server/src/main/resources/db/init.sql
mysql -u root -p music_platform < music-platform-server/src/main/resources/db/social_tables.sql
```

### 2. 配置后端

编辑 `music-platform-server/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/music_platform?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: root
    password: your_password
```

创建本地存储目录：

```bash
mkdir -p D:/music-platform-uploads/music
mkdir -p D:/music-platform-uploads/covers
mkdir -p D:/music-platform-uploads/avatars
mkdir -p D:/music-platform-uploads/lyrics
```

### 3. 启动后端

```bash
cd music-platform-server
mvn spring-boot:run
```

后端运行在 `http://localhost:8080/api`

### 4. 启动前端

```bash
cd music-platform-web
npm install
npm run dev
```

前端运行在 `http://localhost:3000`

### 5. 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| zhangsan | 123456 | 普通用户 |
| lisi | 123456 | 普通用户 |

## API 概览

| 模块 | 路径前缀 | 主要接口 |
|------|---------|---------|
| 认证 | /api/auth | register, login, refresh |
| 用户 | /api/users | profile, avatar, playlists, uploaded |
| 音乐 | /api/music | upload, detail, search, related |
| 收藏 | /api/collections | collect, check |
| 评分 | /api/ratings | rate, myRating |
| 评论 | /api/comments | add, list |
| 歌单 | /api/playlists | create, detail, addMusic |
| 动态 | /api/posts | create, list, like, comment |
| 好友 | /api/friends | request, accept, list |
| 私聊 | /api/messages | send, chatList |
| 通知 | /api/notifications | list, readAll |

## 核心设计

- **JWT双Token认证**：Access Token（30min）+ Refresh Token（7天），前端自动刷新
- **统一响应格式**：`{code, message, data}`
- **软删除**：所有业务表使用逻辑删除
- **收藏/评分切换模式**：重复操作自动取消
- **多态点赞**：like_record 通过 target_type 支持动态和评论

## License

本项目为教学演示项目，仅供学习参考。
