在work文件夹中创建以下结构：
D:\docker_work\work\
├── frontend/
├── backend/
├── database/
├── docker-compose.yml
└── Jenkinsfile
Cursor生成代码
提示语句1：生成前端项目
我需要创建一个电商数据管理系统的前端，基于淘宝样式但简化功能。
要求：
1. 使用Vue.js 3 + Element Plus
2. 页面包括：
   - 登录/注册页面
   - 商品列表页面（表格展示，包含搜索、分页）
   - 商品详情页面
   - 用户管理页面
   - 数据统计面板（简单）
3. 使用Nginx Alpine作为基础镜像
4. 编写Dockerfile，包含多阶段构建和健康检查
5. 配置nginx.conf
6. 创建package.json，依赖vue, vue-router, element-plus, axios

请生成完整的代码文件，包括所有HTML、CSS、JavaScript、配置文件。
提示语句2：生成后端Spring Boot项目
我需要创建一个电商数据管理系统的后端API服务，基于Spring Boot。
要求：
1. Java 21 + Spring Boot 3.x
2. 提供完整的商品管理CRUD接口：
   - GET /api/products - 分页查询商品列表
   - GET /api/products/{id} - 获取商品详情
   - POST /api/products - 创建商品
   - PUT /api/products/{id} - 更新商品
   - DELETE /api/products/{id} - 删除商品
3. 创建User实体和管理接口
4. 使用MyBatis或JPA操作MySQL
5. 编写application.yml配置
6. 编写Dockerfile，使用多阶段构建减少镜像大小
7. 添加单元测试，覆盖率>80%
8. 配置CORS，允许前端跨域访问

请生成完整的项目结构，包括Controller、Service、Repository、Entity、配置文件。
提示语句3：生成数据库脚本
我需要为电商系统创建MySQL数据库初始化脚本。
要求：
1. 创建数据库：ecommerce_db
2. 创建以下表：
   - users: id, username, password, email, role, created_at
   - products: id, name, description, price, stock, category, image_url, created_at
   - orders: id, user_id, total_amount, status, created_at
   - order_items: id, order_id, product_id, quantity, price
3. 插入测试数据
4. 创建索引和约束
5. 字符集使用utf8mb4，时区设置

请生成init.sql文件，包含DDL和DML语句。
提示语句4：生成Docker Compose配置
我需要编写docker-compose.yml文件来编排电商系统。
要求：
1. 包含三个服务：frontend, backend, mysql
2. 使用自定义网络：ecommerce-network
3. 配置服务依赖和健康检查
4. 数据持久化：MySQL数据使用volume
5. 端口映射：
   - frontend: 80:80
   - backend: 8080:8080
   - mysql: 3306:3306（仅开发，生产环境不暴露）
6. 环境变量配置
7. 资源限制设置
请生成完整的docker-compose.yml文件。

项目构建和测试
在主机上构建项目：
1.	在后端目录执行：
cd backend
mvn clean package
2.	在前端目录执行：
cd frontend
npm install
npm run build
构建前请提醒我
提示语句5：生成Jenkins Pipeline配置
我需要为电商系统创建Jenkins Pipeline配置。
要求：
1. 使用声明式Pipeline
2. 包含以下阶段：
   - Checkout：从Git仓库拉取代码
   - Build Backend：使用Maven构建
   - Build Frontend：使用Node构建
   - Run Tests：执行单元测试和集成测试
   - Build Docker Images：构建前端、后端Docker镜像
   - Push to Harbor：推送到私有仓库
   - Deploy：使用docker-compose部署
3. 配置Webhook触发
4. 生成测试报告
5. 邮件通知构建结果

请生成完整的Jenkinsfile。


提示语句6：生成技术文档
我需要为电商数据管理系统创建完整的技术文档。
要求：
1. 项目架构说明（包括架构图）
2. Dockerfile编写说明
3. 部署和运行指南
4. 故障排查文档
5. API接口文档
6. 数据库设计文档

请生成markdown格式的文档。

