pipeline {
    agent any
    
    environment {
        // Harbor配置 - 使用实际的私有仓库地址
        HARBOR_REGISTRY = '192.168.80.128'
        HARBOR_PROJECT = 'ecommerce'
        HARBOR_CREDENTIALS = 'harbor-credentials'
        
        // Docker镜像标签
        FRONTEND_IMAGE = "${HARBOR_REGISTRY}/${HARBOR_PROJECT}/frontend:${env.BUILD_NUMBER}"
        BACKEND_IMAGE = "${HARBOR_REGISTRY}/${HARBOR_PROJECT}/backend:${env.BUILD_NUMBER}"
        
        // 邮件通知配置（可选）
        EMAIL_TO = 'admin@example.com'
    }
    
    options {
        // 保留最近10次构建
        buildDiscarder(logRotator(numToKeepStr: '10'))
        // 超时设置
        timeout(time: 30, unit: 'MINUTES')
        // 添加时间戳
        timestamps()
    }
    
    stages {
        stage('Checkout') {
            steps {
                script {
                    echo '从Git仓库拉取代码...'
                    checkout scm
                    sh 'git rev-parse HEAD > .git/commit-id'
                    env.GIT_COMMIT = readFile('.git/commit-id').trim()
                    echo "当前提交: ${env.GIT_COMMIT}"
                }
            }
        }
        
        stage('Build Backend') {
            steps {
                script {
                    echo '构建后端项目...'
                    dir('backend') {
                        // 使用Docker中的Maven构建，避免版本问题
                        sh '''
                            docker run --rm \
                                -v "$PWD":/usr/src/mymaven \
                                -w /usr/src/mymaven \
                                maven:latest \
                                mvn clean package -DskipTests
                        '''
                    }
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }
        
        stage('Build Frontend') {
            steps {
                script {
                    echo '构建前端项目...'
                    dir('frontend') {
                        // 修改为使用 --legacy-peer-deps，因为本地测试需要这个参数
                        sh '''
                            # 设置npm镜像源（国内加速）
                            npm config set registry https://registry.npmmirror.com
                            # 清理并安装依赖
                            rm -rf node_modules package-lock.json
                            npm install --legacy-peer-deps
                            # 构建
                            npm run build
                        '''
                    }
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'frontend/dist/**/*', fingerprint: true
                }
            }
        }
        
        stage('Run Tests') {
            parallel {
                stage('Backend Tests') {
                    steps {
                        script {
                            echo '执行后端单元测试...'
                            dir('backend') {
                                sh '''
                                    # 如果测试文件存在则运行测试
                                    if [ -d "src/test" ]; then
                                        docker run --rm \
                                            -v "$PWD":/usr/src/mymaven \
                                            -w /usr/src/mymaven \
                                            maven:latest \
                                            mvn test
                                    else
                                        echo "没有找到测试文件，跳过测试"
                                    fi
                                '''
                            }
                        }
                    }
                    post {
                        always {
                            // 发布测试报告
                            junit 'backend/target/surefire-reports/*.xml'
                            // 发布代码覆盖率报告（如果存在）
                            publishCoverage(
                                adapters: [
                                    jacocoAdapter('backend/target/site/jacoco/jacoco.xml')
                                ],
                                sourceFileResolver: sourceFiles('STORE_LAST_BUILD')
                            )
                        }
                    }
                }
                
                stage('Frontend Tests') {
                    steps {
                        script {
                            echo '执行前端测试...'
                            dir('frontend') {
                                sh '''
                                    # 检查是否有测试脚本
                                    if npm run | grep -q "test"; then
                                        npm test || true
                                    else
                                        echo "没有找到测试脚本，跳过前端测试"
                                    fi
                                '''
                            }
                        }
                    }
                }
            }
        }
        
        stage('Build Docker Images') {
            steps {
                script {
                    echo '构建Docker镜像...'
                    
                    // 构建前端镜像
                    dir('frontend') {
                        sh """
                            docker build -t ${FRONTEND_IMAGE} .
                            docker tag ${FRONTEND_IMAGE} ${HARBOR_REGISTRY}/${HARBOR_PROJECT}/frontend:latest
                        """
                    }
                    
                    // 构建后端镜像
                    dir('backend') {
                        sh """
                            # 首先确保target目录下有jar文件
                            if [ ! -f "target/*.jar" ]; then
                                echo "未找到jar文件，重新构建..."
                                docker run --rm \
                                    -v "\$PWD":/usr/src/mymaven \
                                    -w /usr/src/mymaven \
                                    maven:latest \
                                    mvn clean package -DskipTests
                            fi
                            
                            docker build -t ${BACKEND_IMAGE} .
                            docker tag ${BACKEND_IMAGE} ${HARBOR_REGISTRY}/${HARBOR_PROJECT}/backend:latest
                        """
                    }
                }
            }
        }
        
        stage('Push to Harbor') {
            steps {
                script {
                    echo '推送镜像到Harbor...'
                    withCredentials([usernamePassword(credentialsId: "${HARBOR_CREDENTIALS}", usernameVariable: 'HARBOR_USER', passwordVariable: 'HARBOR_PASSWORD')]) {
                        sh """
                            # 登录Harbor（你已经配置了insecure-registries）
                            echo ${HARBOR_PASSWORD} | docker login ${HARBOR_REGISTRY} -u ${HARBOR_USER} --password-stdin
                            
                            # 推送前端镜像
                            docker push ${FRONTEND_IMAGE}
                            docker push ${HARBOR_REGISTRY}/${HARBOR_PROJECT}/frontend:latest
                            
                            # 推送后端镜像
                            docker push ${BACKEND_IMAGE}
                            docker push ${HARBOR_REGISTRY}/${HARBOR_PROJECT}/backend:latest
                            
                            echo "镜像推送完成！"
                        """
                    }
                }
            }
        }
        
        stage('Deploy') {
            steps {
                script {
                    echo '使用docker-compose部署...'
                    sh '''
                        # 检查是否有docker-compose.yml文件
                        if [ ! -f "docker-compose.yml" ]; then
                            echo "未找到docker-compose.yml文件，创建默认配置..."
                            cat > docker-compose.yml << 'DOCKER_COMPOSE_EOF'
version: '3.8'
services:
  frontend:
    image: ${FRONTEND_IMAGE}
    container_name: ecommerce-frontend
    ports:
      - "80:80"
    networks:
      - ecommerce-network
    restart: unless-stopped

  backend:
    image: ${BACKEND_IMAGE}
    container_name: ecommerce-backend
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=production
    networks:
      - ecommerce-network
    restart: unless-stopped
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    container_name: ecommerce-mysql
    environment:
      MYSQL_ROOT_PASSWORD: 123456
      MYSQL_DATABASE: ecommerce
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    networks:
      - ecommerce-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10
    restart: unless-stopped

networks:
  ecommerce-network:
    driver: bridge

volumes:
  mysql_data:
DOCKER_COMPOSE_EOF
                        fi
                        
                        # 更新docker-compose.yml中的镜像标签
                        sed -i "s|image:.*frontend.*|image: ${FRONTEND_IMAGE}|g" docker-compose.yml || true
                        sed -i "s|image:.*backend.*|image: ${BACKEND_IMAGE}|g" docker-compose.yml || true
                        
                        # 停止旧容器
                        docker-compose down --remove-orphans || true
                        
                        # 启动新容器
                        docker-compose up -d
                        
                        # 等待服务启动
                        sleep 30
                        
                        # 健康检查
                        docker-compose ps
                        
                        # 输出访问信息
                        echo "部署完成！"
                        echo "前端访问地址: http://localhost"
                        echo "后端API地址: http://localhost:8080"
                    '''
                }
            }
        }
    }
    
    post {
        always {
            echo '清理工作空间...'
            // 清理工作空间，但保留必要的文件
            sh '''
                # 清理Docker缓存，避免磁盘空间不足
                docker system prune -f || true
            '''
        }
        success {
            echo '构建成功！'
            // 如果你配置了邮件服务器，可以启用以下代码
            /*
            emailext(
                subject: "构建成功: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
                    <h2>构建成功</h2>
                    <p><b>项目:</b> ${env.JOB_NAME}</p>
                    <p><b>构建号:</b> ${env.BUILD_NUMBER}</p>
                    <p><b>提交:</b> ${env.GIT_COMMIT}</p>
                    <p><b>前端镜像:</b> ${FRONTEND_IMAGE}</p>
                    <p><b>后端镜像:</b> ${BACKEND_IMAGE}</p>
                    <p><a href="${env.BUILD_URL}">查看构建详情</a></p>
                """,
                to: "${EMAIL_TO}",
                mimeType: 'text/html'
            )
            */
        }
        failure {
            echo '构建失败！'
            // 如果你配置了邮件服务器，可以启用以下代码
            /*
            emailext(
                subject: "构建失败: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
                    <h2>构建失败</h2>
                    <p><b>项目:</b> ${env.JOB_NAME}</p>
                    <p><b>构建号:</b> ${env.BUILD_NUMBER}</p>
                    <p><b>提交:</b> ${env.GIT_COMMIT}</p>
                    <p><a href="${env.BUILD_URL}">查看构建详情</a></p>
                """,
                to: "${EMAIL_TO}",
                mimeType: 'text/html'
            )
            */
        }
        unstable {
            echo '构建不稳定！'
        }
    }
}
