# 孕心导航风格个人媒体平台

一个仿小红书风格的个人媒体平台，支持内容创作、全随机推荐、关键词正则匹配搜索、用户互动、举报等功能。

## 项目结构

```
yunxindaohang/
├── backend/                # 后端 SpringBoot 项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/redbook/
│   │       │   ├── config/         # 配置类
│   │       │   ├── controller/     # 控制器
│   │       │   ├── dto/            # 数据传输对象
│   │       │   ├── entity/         # 实体类
│   │       │   ├── repository/     # 数据访问层
│   │       │   ├── service/        # 业务逻辑层
│   │       │   └── util/           # 工具类
│   │       └── resources/
│   │           └── application.yml # 配置文件
│   └── pom.xml
├── frontend/               # 前端 Vue3 项目
│   ├── src/
│   │   ├── views/         # 页面组件
│   │   ├── stores/        # 状态管理
│   │   ├── router/        # 路由配置
│   │   ├── utils/         # 工具函数
│   │   ├── assets/        # 静态资源
│   │   └── styles/        # 样式文件
│   ├── package.json
│   └── vite.config.js
├── database/               # 数据库脚本
│   └── init.sql
└── README.md
```

## 核心功能

### 1. 全随机推荐
首页"发现页"采用纯随机推荐算法，不依赖用户历史行为、内容热度等因素，从全量有效内容中随机抽取展示，保证内容曝光的公平性。

### 2. 正则匹配搜索
支持关键词输入搜索，采用正则表达式匹配规则，实现精准匹配、模糊匹配、大小写不敏感匹配，可搜索内容标题、正文、话题标签。

### 3. 内容创作
支持图文、短视频两种核心内容形式，支持话题标签添加。

### 4. 用户互动
支持点赞、收藏、评论、关注等互动功能。

### 5. 举报功能
支持笔记举报和评论举报，维护平台内容安全。

### 6. 个人主页背景图
用户可自定义个人主页背景图，展示个性化风格。

### 7. 评论功能增强
- 评论楼层显示
- 评论点赞
- 评论回复

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security
- MySQL 8.0
- JWT

### 前端
- Vue 3
- Vite
- Pinia
- Vue Router
- Vant UI
- Axios
- vue-cropper (图片裁剪)

## 快速启动

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+

### 1. 数据库配置

```bash
# 创建数据库并导入初始数据
mysql -u root -p < database/init.sql
```

### 2. 后端启动

```bash
cd backend

# 修改数据库配置（如需要）
# 编辑 src/main/resources/application.yml

# 编译运行
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev
```

前端服务将在 http://localhost:3000 启动

### 4. 访问应用

打开浏览器访问 http://localhost:3000

## 测试账号

| 手机号 | 密码 | 昵称 |
|--------|------|------|
| 13800138001 | 123456 | 孕心导航达人 |
| 13800138002 | 123456 | 美食博主 |
| 13800138003 | 123456 | 旅行家 |

## API 接口

### 用户相关
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/current` - 获取当前用户信息
- `PUT /api/user/edit` - 编辑个人资料
- `GET /api/user/info/{userId}` - 获取用户信息

### 内容相关
- `GET /api/content/recommend` - 获取随机推荐内容
- `POST /api/content/publish` - 发布内容
- `GET /api/content/my` - 获取我的发布
- `GET /api/content/{id}` - 获取内容详情
- `DELETE /api/content/delete/{id}` - 删除内容
- `PUT /api/content/update/{id}` - 更新内容

### 搜索相关
- `GET /api/search?keyword=xxx` - 正则匹配搜索
- `GET /api/search/history` - 获取搜索历史
- `DELETE /api/search/history/clear` - 清空搜索历史

### 互动相关
- `POST /api/interaction/like` - 点赞/取消点赞
- `POST /api/interaction/collect` - 收藏/取消收藏
- `POST /api/interaction/comment` - 发布评论
- `GET /api/interaction/comments/{contentId}` - 获取评论列表
- `DELETE /api/interaction/comment/{commentId}` - 删除评论
- `POST /api/interaction/follow` - 关注/取消关注
- `GET /api/interaction/following/{userId}` - 获取关注列表
- `GET /api/interaction/followers/{userId}` - 获取粉丝列表
- `GET /api/interaction/liked` - 获取点赞列表
- `GET /api/interaction/collected` - 获取收藏列表
- `POST /api/interaction/comment/like` - 评论点赞
- `POST /api/interaction/comment/reply` - 评论回复

### 举报相关
- `POST /api/report` - 举报内容/评论

### 上传相关
- `POST /api/upload/image` - 上传图片
- `POST /api/upload/video` - 上传视频

## 部署说明

### Docker 部署（推荐）

```bash
# 构建后端镜像
cd backend
docker build -t redbook-backend .

# 构建前端镜像
cd ../frontend
docker build -t redbook-frontend .

# 使用 docker-compose 启动
cd ..
docker-compose up -d
```

### 传统部署

1. **后端部署**
```bash
cd backend
mvn clean package -DskipTests
java -jar target/redbook-backend-1.0.0.jar
```

2. **前端部署**
```bash
cd frontend
npm run build
# 将 dist 目录部署到 Nginx 或其他静态服务器
```

## 配置说明

### 后端配置 (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/redbook
    username: root
    password: root

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000
```

### 前端配置

修改 `vite.config.js` 中的代理配置：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 开发说明

### 项目特点

1. **全随机推荐机制**：确保每条内容都有平等的曝光机会，打破信息茧房
2. **正则匹配搜索**：支持精准、模糊、大小写不敏感匹配
3. **JWT 认证**：无状态认证，支持分布式部署
4. **举报功能**：支持笔记和评论举报，维护平台内容安全
5. **个性化主页**：用户可自定义背景图展示个人风格

### 注意事项

- 内容上传需进行大小、格式校验
- 用户密码采用 MD5 加密存储

## License

MIT License
"# Redbook" 
