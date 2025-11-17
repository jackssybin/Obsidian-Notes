# Docker Compose 完全教程

## 什么是Docker Compose？

Docker Compose是一个工具，用于**定义和运行多容器Docker应用**。

### 核心特点
- 📝 使用YAML文件定义应用
- 🚀 一条命令启动所有服务
- 🔗 自动创建网络连接
- 📦 管理数据卷和环境变量
- 🔄 支持服务依赖关系

---

## 安装Docker Compose

Docker Desktop已经包含Docker Compose，无需单独安装。

### 验证安装
```bash
docker-compose --version
# 或
docker compose version
```

---

## docker-compose.yml 文件详解

### 基本结构

```yaml
version: '3.8'  # Compose文件版本

services:       # 定义服务
  service1:
    image: ubuntu
    ports:
      - "8080:80"
    
  service2:
    image: nginx

volumes:        # 定义数据卷（可选）
  myvolume:

networks:       # 定义网络（可选）
  mynetwork:
```

---

## 常用配置选项

### 1. image - 指定镜像

```yaml
services:
  web:
    image: nginx:latest
    # 或使用本地Dockerfile
    build: .
    # 或指定Dockerfile路径
    build:
      context: .
      dockerfile: Dockerfile
```

### 2. ports - 端口映射

```yaml
services:
  web:
    ports:
      - "8080:80"           # 主机:容器
      - "8443:443"
      - "127.0.0.1:8001:8001"  # 指定IP
```

### 3. volumes - 数据卷挂载

```yaml
services:
  web:
    volumes:
      # 绑定挂载（本地文件映射）
      - /host/path:/container/path      # 绝对路径
      - ./data:/app/data                # 相对路径
      - ./config:/etc/config:ro         # 只读模式

      # 命名卷（Docker管理）
      - myvolume:/data                  # 读写
      - myvolume:/data:ro               # 只读

      # 长格式（更清晰）
      - type: bind
        source: ./html
        target: /usr/share/nginx/html

      - type: volume
        source: db_data
        target: /var/lib/mysql

volumes:
  myvolume:
  db_data:
```

**详细说明**：
- **绑定挂载** (`/host/path:/container/path`) - 直接映射本地文件系统
- **命名卷** (`myvolume:/data`) - Docker管理的卷，更安全
- **只读** (`:ro`) - 容器只能读，不能写
- **读写** (`:rw`) - 默认模式，容器可读可写

### 4. environment - 环境变量

```yaml
services:
  db:
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: myapp
    # 或使用env_file
    env_file:
      - .env
```

### 5. depends_on - 服务依赖

```yaml
services:
  web:
    depends_on:
      - db
      - redis
  
  db:
    image: mysql
  
  redis:
    image: redis
```

### 6. networks - 网络配置

```yaml
services:
  web:
    networks:
      - frontend
  
  db:
    networks:
      - backend

networks:
  frontend:
  backend:
```

### 7. restart_policy - 重启策略

```yaml
services:
  web:
    restart_policy:
      condition: on-failure
      max_attempts: 5
    # 或简写
    restart: always
```

### 8. command - 启动命令

```yaml
services:
  web:
    image: ubuntu
    command: /bin/bash
    # 或
    command: ["python", "app.py"]
```

### 9. working_dir - 工作目录

```yaml
services:
  web:
    working_dir: /app
```

### 10. user - 运行用户

```yaml
services:
  web:
    user: "1000:1000"
```

---

## Docker Compose 命令

### 1. docker-compose up - 启动服务

```bash
# 启动所有服务
docker-compose up

# 后台启动
docker-compose up -d

# 指定文件
docker-compose -f docker-compose.yml up

# 构建镜像后启动
docker-compose up --build

# 不重新创建容器
docker-compose up --no-recreate
```

### 2. docker-compose down - 停止服务

```bash
# 停止并删除容器
docker-compose down

# 同时删除数据卷
docker-compose down -v

# 删除镜像
docker-compose down --rmi all
```

### 3. docker-compose ps - 查看服务状态

```bash
# 查看所有服务
docker-compose ps

# 查看特定服务
docker-compose ps web
```

### 4. docker-compose logs - 查看日志

```bash
# 查看所有服务日志
docker-compose logs

# 查看特定服务日志
docker-compose logs web

# 实时查看
docker-compose logs -f

# 显示最后100行
docker-compose logs --tail 100
```

### 5. docker-compose exec - 执行命令

```bash
# 在运行中的服务执行命令
docker-compose exec web bash

# 交互式执行
docker-compose exec -it web /bin/bash

# 以特定用户执行
docker-compose exec -u root web apt-get update
```

### 6. docker-compose build - 构建镜像

```bash
# 构建所有镜像
docker-compose build

# 构建特定服务
docker-compose build web

# 不使用缓存
docker-compose build --no-cache
```

### 7. docker-compose restart - 重启服务

```bash
# 重启所有服务
docker-compose restart

# 重启特定服务
docker-compose restart web
```

### 8. docker-compose stop/start - 停止/启动

```bash
# 停止所有服务
docker-compose stop

# 启动所有服务
docker-compose start

# 停止特定服务
docker-compose stop web
```

---

## 实战示例

### 示例1：Web应用 + 数据库

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  web:
    image: nginx:latest
    ports:
      - "8080:80"
    volumes:
      - ./html:/usr/share/nginx/html
    depends_on:
      - db
    networks:
      - mynetwork

  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: myapp
    volumes:
      - db_data:/var/lib/mysql
    networks:
      - mynetwork

volumes:
  db_data:

networks:
  mynetwork:
```

启动：
```bash
docker-compose up -d
docker-compose ps
docker-compose logs -f
docker-compose down
```

### 示例2：Python应用 + Redis

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "5000:5000"
    environment:
      REDIS_HOST: redis
      REDIS_PORT: 6379
    depends_on:
      - redis
    volumes:
      - ./app:/app

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
```

### 示例3：完整的微服务应用

```yaml
version: '3.8'

services:
  frontend:
    build: ./frontend
    ports:
      - "3000:3000"
    depends_on:
      - api

  api:
    build: ./api
    ports:
      - "5000:5000"
    environment:
      DATABASE_URL: postgresql://user:pass@db:5432/myapp
    depends_on:
      - db
      - redis

  db:
    image: postgres:14
    environment:
      POSTGRES_USER: user
      POSTGRES_PASSWORD: pass
      POSTGRES_DB: myapp
    volumes:
      - db_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine

volumes:
  db_data:
```

---

## 环境变量管理

### 使用 .env 文件

创建 `.env`：
```
MYSQL_ROOT_PASSWORD=root123
MYSQL_DATABASE=myapp
REDIS_PORT=6379
```

在 `docker-compose.yml` 中使用：
```yaml
services:
  db:
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
```

---

## 常见问题

### 问题1：服务无法连接
**解决方案**：
- 检查 `depends_on` 配置
- 使用服务名作为主机名（如 `db` 而不是 `localhost`）
- 确保在同一网络中

### 问题2：数据卷权限问题
**解决方案**：
```yaml
services:
  web:
    user: "1000:1000"
    volumes:
      - ./data:/app/data
```

### 问题3：端口已被占用
**解决方案**：
```bash
# 查看占用的端口
netstat -ano | findstr :8080

# 修改docker-compose.yml中的端口映射
```

### 问题4：Volume数据不同步
**解决方案**：
```bash
# 重新启动容器
docker-compose down
docker-compose up -d

# 检查挂载情况
docker inspect container_name | grep -A 10 Mounts
```

### 问题5：如何更改Volume位置？
**解决方案**：
```bash
# 1. 停止容器
docker-compose down

# 2. 修改docker-compose.yml中的volumes路径
# 从：./old_path:/data
# 改为：./new_path:/data

# 3. 如果需要迁移数据
docker run --rm \
  -v old_volume:/old_data \
  -v new_volume:/new_data \
  ubuntu cp -r /old_data/* /new_data/

# 4. 启动容器
docker-compose up -d
```

---

## 最佳实践

1. ✅ 使用版本控制管理 `docker-compose.yml`
2. ✅ 为每个环境创建不同的compose文件
3. ✅ 使用 `.env` 文件管理敏感信息
4. ✅ 定义明确的服务依赖关系
5. ✅ 使用命名卷而不是绑定挂载（生产环境）
6. ✅ 设置合理的重启策略
7. ✅ 定期清理未使用的资源

---

## 下一步

现在你已经掌握了Docker Compose，接下来：

1. 打开 `05_实战项目.md` 进行完整的项目实践
2. 尝试创建自己的多容器应用

---

## 获取帮助

```bash
# 查看Docker Compose帮助
docker-compose --help

# 查看特定命令帮助
docker-compose up --help
```

[Docker Compose官方文档](https://docs.docker.com/compose/)

