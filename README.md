# 电商数据管理系统 - 技术文档

## 目录
1. 项目架构说明（包括架构图）
2. Dockerfile编写说明
3. 部署和运行指南
4. 故障排查文档
5. API接口文档
6. 数据库设计文档
7.其他

---

## 一、项目架构说明

### 1. 系统架构概述

电商数据管理系统采用前后端分离的微服务架构，使用Docker容器化部署。系统由以下三个核心服务组成：

```
┌─────────────────────────────────────────────────────────────┐
│                     电商数据管理系统架构                        │
└─────────────────────────────────────────────────────────────┘

┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   Frontend   │────────▶│   Backend    │────────▶│    MySQL     │
│  (Vue.js 3)  │  HTTP   │ (Spring Boot)│   JDBC  │   Database   │
│   Port: 80   │         │  Port: 8080  │         │  Port: 3306  │
└──────────────┘         └──────────────┘         └──────────────┘
      │                         │                         │
      │                         │                         │
      └─────────────────────────┴─────────────────────────┘
                    Docker Network: ecommerce-network
```

### 2. 技术栈

#### 前端技术栈
- **框架**: Vue.js 3.3.4
- **UI组件库**: Element Plus 2.4.4
- **路由**: Vue Router 4.2.5
- **HTTP客户端**: Axios 1.6.2
- **构建工具**: Vite 5.0.8
- **Web服务器**: Nginx Alpine

#### 后端技术栈
- **框架**: Spring Boot 3.2.0
- **Java版本**: Java 21
- **ORM**: Spring Data JPA
- **数据库**: MySQL 8.0
- **安全**: Spring Security + BCrypt
- **构建工具**: Maven 3.9

#### 基础设施
- **容器化**: Docker & Docker Compose
- **CI/CD**: Jenkins Pipeline
- **镜像仓库**: Harbor（可选）

### 3. 项目结构

```
work/
├── frontend/                 # 前端项目
│   ├── src/
│   │   ├── api/             # API接口封装
│   │   │   ├── auth.js      # 认证相关API
│   │   │   ├── product.js   # 商品相关API
│   │   │   ├── user.js      # 用户相关API
│   │   │   └── request.js    # Axios请求封装
│   │   ├── views/           # 页面组件
│   │   │   ├── Login.vue    # 登录页面
│   │   │   ├── Register.vue # 注册页面
│   │   │   ├── ProductList.vue    # 商品列表
│   │   │   ├── ProductDetail.vue  # 商品详情
│   │   │   ├── UserManagement.vue # 用户管理
│   │   │   └── Dashboard.vue      # 数据统计面板
│   │   ├── layouts/         # 布局组件
│   │   │   └── Layout.vue   # 主布局
│   │   ├── router/          # 路由配置
│   │   │   └── index.js
│   │   ├── App.vue          # 根组件
│   │   ├── main.js          # 入口文件
│   │   └── style.css        # 全局样式
│   ├── Dockerfile           # 前端Dockerfile
│   ├── nginx.conf           # Nginx配置
│   ├── package.json         # 依赖配置
│   ├── vite.config.js       # Vite配置
│   └── index.html           # HTML模板
│
├── backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ecommerce/
│   │   │   │   ├── config/      # 配置类
│   │   │   │   │   ├── CorsConfig.java      # CORS配置
│   │   │   │   │   └── SecurityConfig.java # 安全配置
│   │   │   │   ├── controller/  # 控制器
│   │   │   │   │   ├── AuthController.java  # 认证控制器
│   │   │   │   │   ├── ProductController.java # 商品控制器
│   │   │   │   │   └── UserController.java  # 用户控制器
│   │   │   │   ├── service/     # 服务层
│   │   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── ProductService.java
│   │   │   │   │   └── UserService.java
│   │   │   │   ├── repository/  # 数据访问层
│   │   │   │   │   ├── ProductRepository.java
│   │   │   │   │   └── UserRepository.java
│   │   │   │   ├── entity/      # 实体类
│   │   │   │   │   ├── Product.java
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Order.java
│   │   │   │   │   └── OrderItem.java
│   │   │   │   ├── dto/         # 数据传输对象
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   └── RegisterRequest.java
│   │   │   │   └── EcommerceApplication.java # 启动类
│   │   │   └── resources/
│   │   │       └── application.yml # 应用配置
│   │   └── test/            # 测试代码
│   │       └── java/com/ecommerce/service/
│   │           └── ProductServiceTest.java
│   ├── Dockerfile           # 后端Dockerfile
│   └── pom.xml             # Maven配置
│
├── database/               # 数据库脚本
│   └── init.sql           # 初始化SQL脚本
│
├── docker-compose.yml      # Docker Compose配置
├── Jenkinsfile            # Jenkins Pipeline配置
└── 技术文档-*.md          # 技术文档（分三部分）
```

### 4. 系统架构图

#### 4.1 整体架构

```
                    ┌─────────────────┐
                    │   User Browser  │
                    └────────┬────────┘
                             │ HTTP
                             ▼
                    ┌─────────────────┐
                    │   Frontend       │
                    │   (Nginx:80)    │
                    │   Vue.js 3       │
                    └────────┬────────┘
                             │ /api/*
                             ▼
                    ┌─────────────────┐
                    │   Backend       │
                    │   (Spring Boot) │
                    │   Port: 8080    │
                    └────────┬────────┘
                             │ JDBC
                             ▼
                    ┌─────────────────┐
                    │   MySQL          │
                    │   Port: 3306     │
                    └─────────────────┘
```

#### 4.2 数据流图

```
用户请求流程：
1. 用户访问前端页面 (http://localhost)
2. 前端通过Axios发送API请求到 /api/*
3. Nginx将 /api/* 请求代理到后端服务 (http://backend:8080)
4. 后端处理请求，通过JPA访问MySQL数据库
5. 返回JSON响应给前端
6. 前端渲染数据到页面
```

#### 4.3 网络架构

```
Docker Network: ecommerce-network
├── frontend (容器名: ecommerce-frontend)
│   └── 端口映射: 80:80
├── backend (容器名: ecommerce-backend)
│   └── 端口映射: 8080:8080
└── mysql (容器名: ecommerce-mysql)
    └── 端口映射: 3306:3306
```

### 5. 核心功能模块

#### 5.1 认证模块
- 用户注册
- 用户登录
- JWT Token管理（简化版）

#### 5.2 商品管理模块
- 商品列表查询（支持分页、搜索、排序）
- 商品详情查看
- 商品创建
- 商品更新
- 商品删除

#### 5.3 用户管理模块
- 用户列表查询（支持分页、排序）
- 用户详情查看
- 用户创建
- 用户更新
- 用户删除

#### 5.4 数据统计模块
- 商品统计
- 用户统计
- 订单统计（预留）

---

# 二、Dockerfile编写说明

### 1. 前端Dockerfile详解

**文件位置**: `frontend/Dockerfile`

#### 1.1 多阶段构建说明

前端Dockerfile采用多阶段构建，分为两个阶段：

**阶段1: 构建阶段 (builder)**
```dockerfile
FROM node:18-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build
```

- **基础镜像**: `node:18-alpine` - 轻量级Node.js环境
- **工作目录**: `/app`
- **依赖安装**: 使用`npm ci`确保依赖版本一致性
- **构建**: 执行`npm run build`生成生产环境代码

**阶段2: 生产阶段**
```dockerfile
FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost/ || exit 1
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

- **基础镜像**: `nginx:alpine` - 轻量级Nginx服务器
- **复制构建产物**: 从构建阶段复制`dist`目录到Nginx的HTML目录
- **复制配置**: 复制自定义Nginx配置文件
- **健康检查**: 每30秒检查一次服务是否正常
- **暴露端口**: 80端口

#### 1.2 优化要点

1. **多阶段构建**: 减少最终镜像大小，只包含运行时需要的文件
2. **Alpine镜像**: 使用Alpine Linux基础镜像，大幅减小镜像体积
3. **依赖缓存**: 先复制`package.json`，利用Docker层缓存加速构建
4. **健康检查**: 配置健康检查，便于容器编排工具监控

#### 1.3 构建命令

```bash
cd frontend
docker build -t ecommerce-frontend:latest .
```

#### 1.4 运行命令

```bash
docker run -d -p 80:80 --name ecommerce-frontend ecommerce-frontend:latest
```

### 2. 后端Dockerfile详解

**文件位置**: `backend/Dockerfile`

#### 2.1 多阶段构建说明

后端Dockerfile同样采用多阶段构建：

**阶段1: 构建阶段 (builder)**
```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests
```

- **基础镜像**: `maven:3.9-eclipse-temurin-21` - Maven构建环境，Java 21
- **依赖下载**: 先下载依赖，利用Docker缓存层
- **构建**: 执行Maven打包，跳过测试以加快构建速度

**阶段2: 生产阶段**
```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=builder /app/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/api/products?page=0&size=1 || exit 1
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- **基础镜像**: `eclipse-temurin:21-jre-alpine` - Java 21运行时环境
- **安全**: 创建非root用户运行应用，提高安全性
- **健康检查**: 检查API端点是否可访问
- **启动**: 使用exec形式启动，确保信号正确传递

#### 2.2 优化要点

1. **JRE而非JDK**: 生产环境只需运行时，不需要编译工具
2. **非root用户**: 提高容器安全性
3. **依赖缓存**: 先下载依赖，利用Docker缓存
4. **Alpine镜像**: 减小镜像体积

#### 2.3 构建命令

```bash
cd backend
docker build -t ecommerce-backend:latest .
```

#### 2.4 运行命令

```bash
docker run -d -p 8080:8080 \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=root123 \
  --name ecommerce-backend \
  ecommerce-backend:latest
```

### 3. Dockerfile最佳实践

#### 3.1 镜像大小优化

- ✅ 使用Alpine基础镜像
- ✅ 多阶段构建，只保留运行时文件
- ✅ 清理不必要的文件（如缓存、临时文件）
- ✅ 合并RUN命令减少镜像层数

#### 3.2 安全性

- ✅ 使用非root用户运行应用
- ✅ 定期更新基础镜像
- ✅ 不在镜像中存储敏感信息（使用环境变量）

#### 3.3 构建性能

- ✅ 利用Docker层缓存
- ✅ 先复制依赖文件，再复制源代码
- ✅ 使用`.dockerignore`排除不必要文件

#### 3.4 健康检查

- ✅ 配置合适的健康检查间隔
- ✅ 设置合理的超时时间
- ✅ 配置启动等待时间（start-period）

### 4. .dockerignore文件建议

**前端.dockerignore**:
```
node_modules
dist
.git
.gitignore
*.md
.env
.vscode
```

**后端.dockerignore**:
```
target
.git
.gitignore
*.md
.idea
.vscode
*.iml
```

### 5. 镜像大小对比

| 镜像 | 单阶段构建 | 多阶段构建 | 减少比例 |
|------|-----------|-----------|---------|
| 前端 | ~500MB | ~50MB | 90% |
| 后端 | ~800MB | ~200MB | 75% |

多阶段构建显著减小了镜像体积，提高了部署效率。

---


# 三、部署和运行指南

## 1. 环境准备

### 必需软件
- **Docker** 20.10+ 和 **Docker Compose** 2.0+
- **Java 21** 和 **Maven 3.9+**（本地构建需要）
- **Node.js 18+** 和 **npm**（本地构建需要）

### 快速安装Docker
```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER

# 验证
docker --version
docker compose version
```

### 端口检查
部署前请确认以下端口未被占用：
```bash
# Linux/macOS
sudo lsof -i :80 :8080 :3306

# Windows
netstat -ano | findstr ":80 :8080 :3306"
```
如端口被占用，需修改 `docker-compose.yml` 中的端口映射。

## 2. 本地构建（可选）

### 后端构建
```bash
cd backend
mvn clean package -DskipTests
# 生成: target/ecommerce-backend-1.0.0.jar
```

### 前端构建
```bash
cd frontend
npm install
npm run build
# 生成: dist/
```

**构建提示**:
- 如依赖安装失败，可尝试：`npm cache clean --force` 后重新安装
- 构建产物位于 `dist/` 目录，包含 `index.html` 和 `assets/` 文件夹

## 3. Docker Compose部署

### 一键启动
```bash
# 在项目根目录
docker compose up -d

# 查看状态
docker compose ps

# 查看日志
docker compose logs -f
```

**首次启动说明**:
- MySQL容器启动需要约30秒初始化数据库
- Backend容器等待MySQL健康检查通过后启动（约40秒）
- Frontend容器在Backend启动后启动
- 完整启动时间约1-2分钟

### 服务访问
- **前端**: http://localhost
- **后端API**: http://localhost:8080/api
- **MySQL**: localhost:3306

### 常用命令
```bash
# 停止服务
docker compose stop

# 重启服务
docker compose restart

# 停止并删除容器
docker compose down

# 重新构建并启动
docker compose up -d --build

# 查看特定服务日志
docker compose logs backend
docker compose logs frontend
docker compose logs mysql
```

## 4. 环境变量配置

创建 `.env` 文件（可选）:
```env
DB_USERNAME=root
DB_PASSWORD=root123
JWT_SECRET=your-secret-key
CORS_ORIGINS=http://localhost:80
```

## 5. 数据持久化

### 数据备份
```bash
# 备份MySQL数据
docker exec ecommerce-mysql mysqldump -uroot -proot123 ecommerce_db > backup.sql
```

### 数据恢复
```bash
# 恢复数据
docker exec -i ecommerce-mysql mysql -uroot -proot123 ecommerce_db < backup.sql
```

## 6. 健康检查

```bash
# 检查服务健康状态
docker compose ps

# 手动检查后端API
curl http://localhost:8080/api/products?page=0&size=1

# 检查前端页面
curl http://localhost/

# 检查MySQL连接
docker exec ecommerce-mysql mysqladmin ping -h localhost -uroot -proot123
```

**健康状态说明**:
- `healthy` - 服务正常
- `unhealthy` - 服务异常，查看日志排查
- `starting` - 服务启动中，请等待

## 7. 生产环境建议

- **安全配置**: 修改所有默认密码和JWT密钥，使用强密码策略
- **HTTPS**: 配置SSL证书，使用HTTPS访问
- **防火墙**: 限制数据库端口（3306）仅内网访问，不对外暴露
- **资源限制**: 根据实际负载调整 `docker-compose.yml` 中的CPU和内存限制
- **数据备份**: 设置定时任务定期备份数据库
- **监控告警**: 配置服务监控和告警机制
- **日志管理**: 配置日志轮转，避免磁盘空间不足

---

# 四、故障排查文档

## 1. 常见问题

### 快速诊断清单
遇到问题时，按以下顺序检查：
1. 检查容器状态：`docker compose ps`
2. 查看服务日志：`docker compose logs --tail=50 [服务名]`
3. 检查端口占用：`lsof -i :80 :8080 :3306` (Linux/macOS)
4. 检查资源使用：`docker stats --no-stream`
5. 检查网络连接：`docker network inspect ecommerce-network`

### 1.1 端口被占用
```bash
# 检查端口占用
# Linux/macOS
sudo lsof -i :80
sudo lsof -i :8080
sudo lsof -i :3306

# Windows
netstat -ano | findstr :80
netstat -ano | findstr :8080
netstat -ano | findstr :3306

# 解决方案
# 1. 停止占用端口的服务
# 2. 或修改docker-compose.yml中的端口映射，如：8081:8080
```

### 1.2 容器启动失败
```bash
# 查看容器日志
docker compose logs backend
docker compose logs frontend
docker compose logs mysql

# 查看容器状态
docker compose ps

# 查看详细错误信息
docker compose logs --tail=50 backend
```

**常见原因**:
- 镜像构建失败：检查Dockerfile和构建日志 `docker compose build --no-cache`
- 依赖服务未就绪：等待MySQL完全启动后再启动Backend（检查健康状态）
- 资源不足：检查系统内存和磁盘空间 `df -h` 和 `free -h`
- 配置文件错误：检查application.yml和nginx.conf语法

### 1.3 数据库连接失败
```bash
# 检查MySQL容器状态
docker compose ps mysql

# 检查MySQL是否可连接
docker exec ecommerce-mysql mysqladmin ping -h localhost -uroot -proot123

# 检查数据库配置
cat backend/src/main/resources/application.yml | grep -A 5 datasource
```

**解决方案**:
- 等待MySQL完全启动（首次启动约30秒）
- 检查数据库配置中的主机名（应为`mysql`而非`localhost`）
- 确认数据库用户名和密码正确
- 检查网络连接：`docker network inspect ecommerce-network`

### 1.4 前端无法访问后端
```bash
# 检查后端服务是否正常
curl http://localhost:8080/api/products?page=0&size=1

# 检查Nginx代理配置
cat frontend/nginx.conf | grep -A 5 "location /api"

# 检查CORS配置
cat backend/src/main/resources/application.yml | grep -A 3 cors
```

**排查步骤**:
1. 确认后端服务正常运行
2. 检查Nginx配置中的代理地址（应为`http://backend:8080`）
3. 检查CORS配置是否允许前端域名
4. 查看浏览器控制台错误信息

## 2. 日志查看

### 2.1 容器日志
```bash
# 查看所有服务日志
docker compose logs

# 查看特定服务日志
docker compose logs backend
docker compose logs -f backend  # 实时跟踪

# 查看最近100行
docker compose logs --tail=100 backend

# 过滤错误日志
docker compose logs backend | grep -i "error\|exception\|failed"

# 按时间范围查看（需要指定时间戳）
docker compose logs --since 10m backend  # 最近10分钟
```

### 2.2 应用日志
```bash
# 查看Spring Boot应用日志（标准输出）
docker compose logs backend | grep -i error

# 进入容器查看
docker exec -it ecommerce-backend sh
# 日志输出到标准输出，通过docker compose logs查看
```

**日志级别**:
- 开发环境：`DEBUG`级别，查看详细日志
- 生产环境：`INFO`级别，减少日志量

### 2.3 数据库日志
```bash
# MySQL错误日志
docker exec ecommerce-mysql tail -f /var/log/mysql/error.log

# 查看慢查询
docker exec ecommerce-mysql mysql -uroot -proot123 -e "SHOW VARIABLES LIKE 'slow_query%';"
```

## 3. 调试方法

### 3.1 进入容器调试
```bash
# 进入后端容器
docker exec -it ecommerce-backend sh

# 进入MySQL容器
docker exec -it ecommerce-mysql bash
mysql -uroot -proot123

# 检查容器内进程
docker exec ecommerce-backend ps aux

# 检查容器内端口监听
docker exec ecommerce-backend netstat -tlnp
```

### 3.2 检查网络连接
```bash
# 检查容器网络
docker network inspect ecommerce-network

# 测试后端到MySQL连接
docker exec ecommerce-backend ping -c 3 mysql

# 测试前端到后端连接（在容器内）
docker exec ecommerce-frontend wget -O- http://backend:8080/api/products?page=0&size=1
```

**网络问题排查**:
- 确认所有容器在同一网络：`ecommerce-network`
- 检查服务名称是否正确（区分大小写）
- 验证防火墙规则

### 3.3 检查资源使用
```bash
# 查看容器资源使用（实时）
docker stats

# 查看容器资源使用（单次）
docker stats --no-stream

# 查看磁盘使用
docker system df

# 查看数据卷使用情况
docker volume inspect ecommerce-mysql-data
```

## 4. 性能问题

### 4.1 响应慢
```bash
# 检查数据库慢查询
docker exec ecommerce-mysql mysql -uroot -proot123 -e "SHOW VARIABLES LIKE 'slow_query%';"

# 查看容器资源使用
docker stats --no-stream

# 检查网络延迟
docker exec ecommerce-backend ping -c 5 mysql
```

**优化建议**:
- 检查数据库索引是否有效
- 优化SQL查询，避免全表扫描
- 增加容器资源限制（CPU/内存）
- 检查是否有大量并发请求

### 4.2 内存不足
```bash
# 查看内存使用
docker stats

# 调整docker-compose.yml中的内存限制
deploy:
  resources:
    limits:
      memory: 2G
```

### 4.3 CPU占用高
```bash
# 查看容器内进程CPU使用
docker exec ecommerce-backend top

# 查看Java进程线程（如果安装了jstack）
docker exec ecommerce-backend jstack <pid>
```

**排查步骤**:
- 检查是否有死循环或无限递归
- 查看应用日志中的异常堆栈
- 调整docker-compose.yml中的CPU限制
- 考虑增加容器实例数量（负载均衡）

## 5. 数据问题

### 5.1 数据丢失
```bash
# 检查数据卷
docker volume ls
docker volume inspect ecommerce-mysql-data

# 检查数据卷挂载
docker inspect ecommerce-mysql | grep -A 10 Mounts

# 恢复备份
docker exec -i ecommerce-mysql mysql -uroot -proot123 ecommerce_db < backup.sql
```

**预防措施**:
- 定期备份数据库（建议每日）
- 使用数据卷持久化存储
- 避免使用 `docker compose down -v` 命令

### 5.2 数据不一致
```bash
# 检查数据库
docker exec -it ecommerce-mysql mysql -uroot -proot123 ecommerce_db
SHOW TABLES;
SELECT COUNT(*) FROM products;
```

### 5.3 初始化失败
```bash
# 检查init.sql文件
cat database/init.sql | head -20

# 查看MySQL初始化日志
docker compose logs mysql | grep -i "init"

# 手动执行SQL脚本
docker exec -i ecommerce-mysql mysql -uroot -proot123 < database/init.sql
```

**常见问题**:
- SQL语法错误：检查init.sql文件格式
- 字符集问题：确保文件使用UTF-8编码
- 权限问题：检查文件读取权限

## 6. 快速修复

### 重启服务
```bash
# 重启所有服务
docker compose restart

# 重启特定服务
docker compose restart backend

# 强制重启（先停止再启动）
docker compose stop backend
docker compose start backend
```

### 重建服务
```bash
docker compose up -d --build
```

### 完全重置
```bash
# 停止并删除所有容器、网络、数据卷（⚠️ 会删除所有数据）
docker compose down -v

# 清理未使用的镜像和缓存
docker system prune -a

# 重新启动
docker compose up -d
```

**注意事项**:
- `docker compose down -v` 会删除所有数据卷，包括数据库数据
- 重置前请确保已备份重要数据
- 重置后需要重新初始化数据库

## 7. 预防性维护

### 7.1 定期检查
```bash
# 每日检查服务健康状态
docker compose ps

# 每周检查资源使用
docker stats --no-stream > resource_usage.log

# 每月检查磁盘空间
docker system df
```

### 7.2 日志轮转
- 配置日志轮转避免日志文件过大
- 定期清理旧日志：`docker compose logs --tail=0 > /dev/null`（谨慎使用）

### 7.3 监控建议
- 设置服务健康检查告警
- 监控容器资源使用情况
- 定期检查数据库连接数和使用率

---

# 五、API接口文档

## 1. 基础信息

### 1.1 基础URL
- **开发环境**: `http://localhost:8080/api`
- **生产环境**: `https://your-domain.com/api`

### 1.2 请求格式
- **Content-Type**: `application/json`
- **字符编码**: UTF-8

### 1.3 响应格式
所有响应均为JSON格式：
```json
{
  "data": {},
  "message": "success",
  "code": 200
}
```

### 1.4 认证方式
当前版本使用简化认证（生产环境建议使用JWT）：
- 登录后返回token，存储在localStorage
- 后续请求在Header中携带：`Authorization: Bearer {token}`
- 前端会自动处理token的存储和携带

### 1.5 分页响应格式
列表接口使用Spring Data分页，响应格式：
```json
{
  "content": [],      // 数据列表
  "totalElements": 100,  // 总记录数
  "totalPages": 10,     // 总页数
  "size": 10,           // 每页大小
  "number": 0           // 当前页码
}
```

## 2. 认证接口

### 2.1 用户登录
**POST** `/api/auth/login`

**请求体**:
```json
{
  "username": "admin",
  "password": "password123"
}
```

**字段验证**:
- `username`: 必填，不能为空
- `password`: 必填，不能为空

**响应** (200 OK):
```json
{
  "user": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "role": "ADMIN",
    "createdAt": "2024-01-01T10:00:00"
  },
  "token": "mock-jwt-token-1"
}
```

**错误响应** (401 Unauthorized):
```json
{
  "error": "用户名或密码错误"
}
```

### 2.2 用户注册
**POST** `/api/auth/register`

**请求体**:
```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123"
}
```

**字段验证**:
- `username`: 必填，长度3-50字符
- `email`: 必填，邮箱格式验证
- `password`: 必填，长度至少6位

**响应** (201 Created):
```json
{
  "id": 4,
  "username": "newuser",
  "email": "newuser@example.com",
  "role": "USER",
  "createdAt": "2024-01-01T10:00:00"
}
```

**错误响应** (400 Bad Request):
```json
{
  "error": "用户名已存在"
}
// 或
{
  "error": "邮箱已存在"
}
```

## 3. 商品管理接口

### 3.1 获取商品列表
**GET** `/api/products`

**查询参数**:
- `keyword` (可选): 搜索关键词
- `page` (默认0): 页码
- `size` (默认10): 每页数量
- `sortBy` (默认id): 排序字段
- `sortDir` (默认DESC): 排序方向 (ASC/DESC)

**示例**:
```
GET /api/products?keyword=iPhone&page=0&size=10&sortBy=price&sortDir=ASC
```

**响应**:
```json
{
  "content": [
    {
      "id": 1,
      "name": "iPhone 15 Pro",
      "description": "Apple iPhone 15 Pro 256GB",
      "price": 8999.00,
      "stock": 50,
      "category": "手机",
      "imageUrl": "https://example.com/images/iphone15pro.jpg",
      "createdAt": "2024-01-01T10:00:00"
    }
  ],
  "totalElements": 10,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

### 3.2 获取商品详情
**GET** `/api/products/{id}`

**响应**:
```json
{
  "id": 1,
  "name": "iPhone 15 Pro",
  "description": "Apple iPhone 15 Pro 256GB 深空黑色",
  "price": 8999.00,
  "stock": 50,
  "category": "手机",
  "imageUrl": "https://example.com/images/iphone15pro.jpg",
  "createdAt": "2024-01-01T10:00:00"
}
```

### 3.3 创建商品
**POST** `/api/products`

**请求体**:
```json
{
  "name": "新商品",
  "description": "商品描述",
  "price": 99.99,
  "stock": 100,
  "category": "分类",
  "imageUrl": "https://example.com/image.jpg"
}
```

**字段验证**:
- `name`: 必填，最大长度200字符
- `price`: 必填，必须大于0
- `stock`: 必填，必须大于等于0
- `description`: 可选
- `category`: 可选，最大长度50字符
- `imageUrl`: 可选，最大长度500字符

**响应** (201 Created): 返回创建的商品对象

### 3.4 更新商品
**PUT** `/api/products/{id}`

**路径参数**:
- `id`: 商品ID（必填）

**请求体**: 同创建商品

**响应** (200 OK): 返回更新后的商品对象

**错误响应** (404 Not Found): 商品不存在

### 3.5 删除商品
**DELETE** `/api/products/{id}`

**路径参数**:
- `id`: 商品ID（必填）

**响应**: `204 No Content`

**错误响应** (404 Not Found): 商品不存在

## 4. 用户管理接口

### 4.1 获取用户列表
**GET** `/api/users`

**查询参数**:
- `page` (默认0): 页码
- `size` (默认10): 每页数量
- `sortBy` (默认id): 排序字段（id, username, email, created_at）
- `sortDir` (默认DESC): 排序方向 (ASC/DESC)

**响应** (200 OK): 分页格式，同商品列表

### 4.2 获取用户详情
**GET** `/api/users/{id}`

**路径参数**:
- `id`: 用户ID（必填）

**响应** (200 OK): 返回用户对象

**错误响应** (404 Not Found): 用户不存在

### 4.3 创建用户
**POST** `/api/users`

**请求体**:
```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "role": "USER"
}
```

**字段验证**:
- `username`: 必填，唯一，长度3-50字符
- `email`: 必填，唯一，邮箱格式
- `password`: 必填，长度至少6位
- `role`: 可选，默认"USER"（USER/ADMIN）

**响应** (201 Created): 返回创建的用户对象（不包含密码）

### 4.4 更新用户
**PUT** `/api/users/{id}`

**路径参数**:
- `id`: 用户ID（必填）

**请求体**: 同创建用户（password可选，不传则不更新）

**响应** (200 OK): 返回更新后的用户对象

### 4.5 删除用户
**DELETE** `/api/users/{id}`

**路径参数**:
- `id`: 用户ID（必填）

**响应**: `204 No Content`

**注意**: 删除用户会级联删除该用户的所有订单

## 5. 错误码说明

| HTTP状态码 | 说明 |
|-----------|------|
| 200 | 请求成功 |
| 201 | 创建成功 |
| 204 | 删除成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

**错误响应示例**:
```json
{
  "error": "用户名或密码错误"
}
// 或
{
  "error": "商品不存在"
}
// 或
{
  "error": "请求参数错误：价格必须大于0"
}
```

**常见错误**:
- `400 Bad Request`: 请求参数验证失败
- `401 Unauthorized`: 未授权（登录失败或token无效）
- `404 Not Found`: 资源不存在
- `500 Internal Server Error`: 服务器内部错误

## 6. 请求示例

### 6.1 使用curl
```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'

# 获取商品列表
curl http://localhost:8080/api/products?page=0&size=10

# 创建商品
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"新商品","price":99.99,"stock":100}'

# 更新商品（需要token）
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-token" \
  -d '{"name":"更新后的商品","price":199.99,"stock":50}'

# 删除商品
curl -X DELETE http://localhost:8080/api/products/1 \
  -H "Authorization: Bearer your-token"
```

### 6.2 使用JavaScript (Axios)
```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
});

// 登录
const login = async (username, password) => {
  const response = await api.post('/auth/login', { username, password });
  return response.data;
};

// 获取商品列表
const getProducts = async (params) => {
  const response = await api.get('/products', { params });
  return response.data;
};

// 创建商品
const createProduct = async (productData) => {
  const response = await api.post('/products', productData);
  return response.data;
};

// 更新商品
const updateProduct = async (id, productData) => {
  const response = await api.put(`/products/${id}`, productData);
  return response.data;
};

// 删除商品
const deleteProduct = async (id) => {
  await api.delete(`/products/${id}`);
};
```

### 6.3 使用Postman测试
1. 导入环境变量：设置 `base_url` 为 `http://localhost:8080/api`
2. 创建Collection：按接口分类组织请求
3. 设置认证：在Collection级别设置Bearer Token
4. 测试流程：登录 → 获取token → 使用token访问其他接口

---

# 六、数据库设计文档

## 1. 数据库概述

### 1.1 数据库信息
- **数据库名**: `ecommerce_db`
- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`
- **时区**: `Asia/Shanghai` (+08:00)

### 1.2 表结构概览
- `users` - 用户表（存储用户信息和认证数据）
- `products` - 商品表（存储商品信息和库存）
- `orders` - 订单表（存储订单主信息）
- `order_items` - 订单项表（存储订单明细）

### 1.3 设计原则
- 使用InnoDB存储引擎，支持事务和外键
- 所有表使用自增主键（BIGINT）
- 时间字段统一使用DATETIME类型
- 金额字段使用DECIMAL(10,2)保证精度

## 2. 表结构设计

### 2.1 用户表 (users)

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| password | VARCHAR(255) | NOT NULL | 密码（BCrypt加密） |
| email | VARCHAR(100) | NOT NULL, UNIQUE | 邮箱 |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'USER' | 角色（USER/ADMIN） |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- `idx_username` - 用户名索引（唯一索引，用于登录查询）
- `idx_email` - 邮箱索引（唯一索引，用于邮箱验证）
- `idx_created_at` - 创建时间索引（用于时间范围查询）

**字段说明**:
- `password`: 使用BCrypt加密存储，长度255字符
- `role`: 用户角色，默认'USER'，管理员为'ADMIN'

### 2.2 商品表 (products)

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 商品ID |
| name | VARCHAR(200) | NOT NULL | 商品名称 |
| description | TEXT | NULL | 商品描述 |
| price | DECIMAL(10,2) | NOT NULL | 价格 |
| stock | INT | NOT NULL, DEFAULT 0 | 库存 |
| category | VARCHAR(50) | NULL | 分类 |
| image_url | VARCHAR(500) | NULL | 图片URL |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- `idx_name` - 商品名称索引（用于名称搜索）
- `idx_category` - 分类索引（用于分类筛选）
- `idx_price` - 价格索引（用于价格排序和范围查询）
- `idx_created_at` - 创建时间索引（用于时间排序）
- `idx_fulltext` - 全文索引（name, description，用于全文搜索）

**字段说明**:
- `price`: 价格，精确到分（DECIMAL(10,2)）
- `stock`: 库存数量，不能为负数
- `image_url`: 商品图片URL，支持外部链接

### 2.3 订单表 (orders)

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 订单ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY | 用户ID |
| total_amount | DECIMAL(10,2) | NOT NULL | 订单总金额 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | 订单状态 |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**订单状态**:
- `PENDING` - 待支付
- `PAID` - 已支付
- `SHIPPED` - 已发货
- `DELIVERED` - 已送达
- `CANCELLED` - 已取消

**索引**:
- `idx_user_id` - 用户ID索引
- `idx_status` - 状态索引
- `idx_created_at` - 创建时间索引

### 2.4 订单项表 (order_items)

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 订单项ID |
| order_id | BIGINT | NOT NULL, FOREIGN KEY | 订单ID |
| product_id | BIGINT | NOT NULL, FOREIGN KEY | 商品ID |
| quantity | INT | NOT NULL | 数量 |
| price | DECIMAL(10,2) | NOT NULL | 单价 |

**索引**:
- `idx_order_id` - 订单ID索引（用于查询订单的所有商品）
- `idx_product_id` - 商品ID索引（用于查询商品的销售记录）

**字段说明**:
- `quantity`: 购买数量，必须大于0
- `price`: 下单时的商品单价（快照，不受商品价格变更影响）

## 3. 数据关系

### 3.1 ER关系图
```
users (1) ────< (N) orders
                    │
                    │ (1)
                    │
                    └───< (N) order_items
                              │
                              │ (N)
                              │
products (1) ────────────────┘
```

### 3.2 外键约束
- `orders.user_id` → `users.id` (ON DELETE CASCADE) - 删除用户时级联删除订单
- `order_items.order_id` → `orders.id` (ON DELETE CASCADE) - 删除订单时级联删除订单项
- `order_items.product_id` → `products.id` (ON DELETE CASCADE) - 删除商品时级联删除订单项

**级联删除说明**:
- 删除用户会同时删除该用户的所有订单及订单项
- 删除订单会同时删除该订单的所有订单项
- 删除商品会同时删除包含该商品的所有订单项

## 4. 初始化数据

### 4.1 测试用户
- **admin** / password123 (ADMIN角色)
- **user1** / password123 (USER角色)
- **user2** / password123 (USER角色)

### 4.2 测试商品
包含10个示例商品，涵盖手机、电脑、耳机、平板等分类。

### 4.3 测试订单
包含4个示例订单，展示不同订单状态。

## 5. 数据库脚本

### 5.1 初始化脚本位置
`database/init.sql`

### 5.2 执行方式
```bash
# 通过Docker自动执行（首次启动时）
docker compose up -d mysql

# 手动执行
docker exec -i ecommerce-mysql mysql -uroot -proot123 < database/init.sql

# 进入MySQL命令行执行
docker exec -it ecommerce-mysql mysql -uroot -proot123
source /docker-entrypoint-initdb.d/init.sql
```

### 5.3 常用SQL查询示例
```sql
-- 查看所有表
SHOW TABLES;

-- 查看表结构
DESCRIBE products;

-- 查询商品总数
SELECT COUNT(*) FROM products;

-- 按分类统计商品数量
SELECT category, COUNT(*) as count FROM products GROUP BY category;

-- 查询用户订单及订单项
SELECT o.id, o.total_amount, o.status, 
       oi.product_id, oi.quantity, oi.price
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
WHERE o.user_id = 1;
```

## 6. 性能优化建议

### 6.1 索引优化
- 为常用查询字段创建索引
- 为外键字段创建索引
- 使用复合索引优化多字段查询

### 6.2 查询优化
- 使用分页查询避免大量数据加载
- 使用全文索引进行商品搜索
- 避免SELECT *，只查询需要的字段

### 6.3 数据维护
```sql
-- 优化表结构
OPTIMIZE TABLE products;

-- 分析表统计信息
ANALYZE TABLE products;

-- 查看表大小
SELECT 
    table_name AS '表名',
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS '大小(MB)'
FROM information_schema.TABLES
WHERE table_schema = 'ecommerce_db';
```

**维护建议**:
- 定期清理过期数据（如取消的订单）
- 定期优化表结构（OPTIMIZE TABLE）
- 监控慢查询日志，优化慢查询
- 定期备份数据库

---

# 七、其他说明

## 1. Jenkins CI/CD

### 1.1 Pipeline概述
项目包含Jenkins Pipeline配置（`Jenkinsfile`），支持自动化构建、测试和部署。

### 1.2 Pipeline阶段
- **Checkout**: 从Git仓库拉取代码
- **Build Backend**: Maven构建后端
- **Build Frontend**: Node构建前端
- **Run Tests**: 执行单元测试
- **Build Docker Images**: 构建Docker镜像
- **Push to Harbor**: 推送到镜像仓库
- **Deploy**: 使用docker-compose部署

### 1.3 配置要求
- Jenkins服务器（2.0+）
- Docker环境
- Harbor镜像仓库（可选）
- Git仓库访问权限
- Maven和Node.js环境（或使用Docker构建）

### 1.4 使用方式
```bash
# 在Jenkins中创建Pipeline任务
# 1. 选择"Pipeline script from SCM"
# 2. 配置Git仓库地址
# 3. 指定Jenkinsfile路径（项目根目录）
# 4. 配置Webhook触发（可选）
```

**触发方式**:
- 手动触发：在Jenkins界面点击"立即构建"
- Webhook触发：配置Git仓库Webhook，代码推送自动触发
- 定时触发：配置Cron表达式定时构建

## 2. 安全建议

### 2.1 生产环境
```bash
# 修改默认密码（在.env或环境变量中）
DB_PASSWORD=your-strong-password-here
MYSQL_ROOT_PASSWORD=your-strong-password-here
JWT_SECRET=your-random-secret-key-here

# 配置防火墙（示例：Ubuntu）
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw deny 3306/tcp  # 禁止外部访问数据库
```

**安全清单**:
- ✅ 修改所有默认密码和密钥
- ✅ 使用强密码策略（至少12位，包含大小写字母、数字、特殊字符）
- ✅ 启用HTTPS（配置SSL证书）
- ✅ 配置防火墙规则（限制端口访问）
- ✅ 定期更新依赖和镜像（每月检查）
- ✅ 使用密钥管理服务（如HashiCorp Vault）
- ✅ 限制数据库访问（仅内网访问）

### 2.2 数据安全
```bash
# 设置定时备份（crontab）
# 每天凌晨2点备份
0 2 * * * docker exec ecommerce-mysql mysqldump -uroot -proot123 ecommerce_db > /backup/ecommerce_$(date +\%Y\%m\%d).sql

# 加密敏感数据（在应用层）
# 使用BCrypt加密密码
# 使用AES加密敏感字段
```

**数据安全措施**:
- 定期备份数据库（建议每日）
- 加密敏感数据（密码、支付信息等）
- 限制数据库访问（仅应用服务器可访问）
- 审计日志记录（记录所有数据变更）
- 数据脱敏（测试环境使用脱敏数据）

## 3. 监控和运维

### 3.1 健康检查
所有服务都配置了健康检查：
```bash
# 查看健康状态
docker compose ps

# 检查服务健康（脚本示例）
#!/bin/bash
if docker compose ps | grep -q "unhealthy"; then
    echo "警告：有服务不健康"
    docker compose ps
fi
```

**健康检查配置**:
- MySQL: 每10秒检查一次
- Backend: 每30秒检查一次
- Frontend: 每30秒检查一次

### 3.2 日志管理
```bash
# 查看日志（最近100行）
docker compose logs --tail=100

# 导出日志到文件
docker compose logs > logs_$(date +%Y%m%d).log

# 清理旧日志（谨慎使用）
docker compose logs --tail=0 > /dev/null
```

**日志管理建议**:
- 使用集中式日志系统（如ELK、Loki）
- 配置日志轮转（避免日志文件过大）
- 设置日志级别（生产环境使用INFO）
- 定期归档日志（保留3-6个月）

### 3.3 性能监控
```bash
# 监控容器资源使用
docker stats --no-stream

# 监控API响应时间（使用curl）
time curl http://localhost:8080/api/products?page=0&size=1

# 监控数据库性能
docker exec ecommerce-mysql mysql -uroot -proot123 -e "SHOW PROCESSLIST;"
```

**监控指标**:
- 容器资源使用（CPU、内存、磁盘）
- API响应时间（P50、P95、P99）
- 数据库性能（连接数、慢查询、QPS）
- 服务可用性（健康检查通过率）

## 4. 扩展建议

### 4.1 水平扩展
- 使用负载均衡器
- 多实例部署后端服务
- 数据库读写分离

### 4.2 功能扩展
- 添加订单管理功能
- 实现支付集成
- 添加商品评价系统
- 实现消息通知

## 5. 技术支持

### 5.1 文档资源
- **技术文档-第一部分**: 项目架构和Dockerfile说明
- **技术文档-三**: 部署和运行指南
- **技术文档-四**: 故障排查文档
- **技术文档-五**: API接口文档
- **技术文档-六**: 数据库设计文档

### 5.2 常见操作
```bash
# 查看日志
docker compose logs
docker compose logs backend

# 重启服务
docker compose restart
docker compose restart backend

# 备份数据
docker exec ecommerce-mysql mysqldump -uroot -proot123 ecommerce_db > backup.sql

# 更新服务
docker compose up -d --build

# 查看服务状态
docker compose ps
```

### 5.3 获取帮助
- 查看项目README文件
- 参考技术文档各章节
- 检查日志定位问题
- 查看GitHub Issues（如有）

---

**文档完**
