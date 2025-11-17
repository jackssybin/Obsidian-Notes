# Docker Volumes 实践指南

## 快速开始

### 实践1：创建和使用命名卷

**步骤1：创建卷**
```bash
docker volume create mydata
```

**步骤2：查看卷**
```bash
docker volume ls
docker volume inspect mydata
```

**步骤3：运行容器并挂载卷**
```bash
# 创建文件
docker run -it -v mydata:/data ubuntu bash
# 在容器内执行：
# echo "Hello from container" > /data/test.txt
# exit
```

**步骤4：验证数据持久化**
```bash
# 删除容器后数据仍然存在
docker run -it -v mydata:/data ubuntu bash
# 在容器内执行：
# cat /data/test.txt
# 输出：Hello from container
```

---

## 实践2：绑定挂载 - 开发环境

### 场景：开发一个Web应用

**准备工作**：
```bash
# 创建项目目录
mkdir -p ~/myproject/html
cd ~/myproject

# 创建HTML文件
cat > html/index.html << 'EOF'
<!DOCTYPE html>
<html>
<head>
    <title>My App</title>
</head>
<body>
    <h1>Hello Docker!</h1>
    <p>Version 1.0</p>
</body>
</html>
EOF
```

**运行容器**：
```bash
docker run -d \
  --name myapp \
  -p 8080:80 \
  -v ~/myproject/html:/usr/share/nginx/html \
  nginx:latest
```

**验证**：
```bash
# 访问 http://localhost:8080
# 看到 "Hello Docker! Version 1.0"
```

**实时更新**：
```bash
# 修改HTML文件
cat > ~/myproject/html/index.html << 'EOF'
<!DOCTYPE html>
<html>
<head>
    <title>My App</title>
</head>
<body>
    <h1>Hello Docker!</h1>
    <p>Version 2.0 - Updated!</p>
</body>
</html>
EOF

# 刷新浏览器，立即看到更新
# 无需重启容器！
```

**清理**：
```bash
docker stop myapp
docker rm myapp
```

---

## 实践3：数据库数据持久化

### 场景：MySQL数据库

**创建目录**：
```bash
mkdir -p ~/mysql_data
```

**运行MySQL容器**：
```bash
docker run -d \
  --name mysql_db \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=myapp \
  -p 3306:3306 \
  -v ~/mysql_data:/var/lib/mysql \
  mysql:8.0
```

**创建数据**：
```bash
# 连接到MySQL
docker exec -it mysql_db mysql -uroot -proot123 myapp

# 在MySQL中执行：
# CREATE TABLE users (
#   id INT AUTO_INCREMENT PRIMARY KEY,
#   name VARCHAR(100)
# );
# INSERT INTO users (name) VALUES ('Alice');
# INSERT INTO users (name) VALUES ('Bob');
# SELECT * FROM users;
# exit
```

**验证数据持久化**：
```bash
# 停止并删除容器
docker stop mysql_db
docker rm mysql_db

# 重新启动容器
docker run -d \
  --name mysql_db \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=myapp \
  -p 3306:3306 \
  -v ~/mysql_data:/var/lib/mysql \
  mysql:8.0

# 等待容器启动
sleep 10

# 查询数据
docker exec -it mysql_db mysql -uroot -proot123 myapp -e "SELECT * FROM users;"

# 输出：
# +----+-------+
# | id | name  |
# +----+-------+
# |  1 | Alice |
# |  2 | Bob   |
# +----+-------+
```

---

## 实践4：Docker Compose多容器应用

### 场景：Web应用 + MySQL + Redis

**创建项目结构**：
```bash
mkdir -p ~/compose_project
cd ~/compose_project

# 创建目录
mkdir -p html logs config
```

**创建docker-compose.yml**：
```yaml
version: '3.8'

services:
  web:
    image: nginx:latest
    ports:
      - "8080:80"
    volumes:
      - ./html:/usr/share/nginx/html
      - ./logs:/var/log/nginx
      - ./config/nginx.conf:/etc/nginx/nginx.conf:ro
    depends_on:
      - db
      - redis
    networks:
      - mynetwork

  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: myapp
    ports:
      - "3306:3306"
    volumes:
      - db_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql:ro
    networks:
      - mynetwork

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - mynetwork

volumes:
  db_data:
  redis_data:

networks:
  mynetwork:
```

**创建初始化脚本**：
```bash
cat > init.sql << 'EOF'
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  email VARCHAR(100)
);

INSERT INTO users (name, email) VALUES ('Alice', 'alice@example.com');
INSERT INTO users (name, email) VALUES ('Bob', 'bob@example.com');
EOF
```

**创建HTML文件**：
```bash
cat > html/index.html << 'EOF'
<!DOCTYPE html>
<html>
<head>
    <title>Multi-Container App</title>
</head>
<body>
    <h1>Multi-Container Application</h1>
    <p>Web + MySQL + Redis</p>
</body>
</html>
EOF
```

**启动应用**：
```bash
docker-compose up -d
```

**验证**：
```bash
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 访问Web
# http://localhost:8080

# 连接MySQL
docker-compose exec db mysql -uroot -proot123 myapp -e "SELECT * FROM users;"

# 连接Redis
docker-compose exec redis redis-cli ping
```

**停止应用**：
```bash
docker-compose down
```

---

## 实践5：Volume迁移

### 场景：更改volume位置

**原始配置**：
```yaml
services:
  db:
    image: mysql:8.0
    volumes:
      - db_data:/var/lib/mysql

volumes:
  db_data:
```

**步骤1：备份数据**
```bash
# 查看volume位置
docker volume inspect db_data

# 备份数据
docker run --rm \
  -v db_data:/data \
  -v ~/backup:/backup \
  ubuntu tar czf /backup/db_backup.tar.gz /data
```

**步骤2：停止容器**
```bash
docker-compose down
```

**步骤3：创建新volume**
```bash
docker volume create db_data_new
```

**步骤4：恢复数据**
```bash
docker run --rm \
  -v db_data_new:/data \
  -v ~/backup:/backup \
  ubuntu tar xzf /backup/db_backup.tar.gz -C /data --strip-components=1
```

**步骤5：更新配置**
```yaml
services:
  db:
    image: mysql:8.0
    volumes:
      - db_data_new:/var/lib/mysql

volumes:
  db_data_new:
```

**步骤6：启动容器**
```bash
docker-compose up -d
```

**步骤7：清理旧volume**
```bash
docker volume rm db_data
```

---

## 实践6：只读Volume

### 场景：配置文件保护

**创建配置文件**：
```bash
mkdir -p ~/config
cat > ~/config/app.conf << 'EOF'
server {
  listen 80;
  server_name localhost;
  
  location / {
    root /usr/share/nginx/html;
    index index.html;
  }
}
EOF
```

**运行容器（只读）**：
```bash
docker run -d \
  --name secure_app \
  -p 8080:80 \
  -v ~/config/app.conf:/etc/nginx/conf.d/app.conf:ro \
  nginx:latest
```

**验证只读**：
```bash
# 尝试修改配置（会失败）
docker exec secure_app bash -c "echo 'test' >> /etc/nginx/conf.d/app.conf"
# 输出：Read-only file system
```

---

## 实践7：多容器共享Volume

### 场景：应用和备份容器共享数据

**创建docker-compose.yml**：
```yaml
version: '3.8'

services:
  app:
    image: ubuntu
    volumes:
      - shared_data:/app/data
    command: bash -c "
      while true; do
        echo 'App data: '$(date) >> /app/data/app.log;
        sleep 5;
      done
    "

  backup:
    image: ubuntu
    volumes:
      - shared_data:/backup/data
    command: bash -c "
      while true; do
        cp /backup/data/app.log /backup/data/app.log.bak;
        sleep 10;
      done
    "

volumes:
  shared_data:
```

**启动**：
```bash
docker-compose up -d

# 查看日志
docker-compose exec app cat /app/data/app.log

# 查看备份
docker-compose exec backup cat /backup/data/app.log.bak
```

---

## 实践8：清理Volume

### 查看Volume使用情况
```bash
# 查看所有volume
docker volume ls

# 查看volume详情
docker volume inspect myvolume

# 查看系统使用情况
docker system df
```

### 清理未使用的Volume
```bash
# 删除未使用的volume
docker volume prune

# 删除特定volume
docker volume rm myvolume

# 删除所有volume（谨慎！）
docker volume rm $(docker volume ls -q)
```

---

## 常见问题排查

### 问题1：Permission denied
```bash
# 查看权限
ls -la ~/myproject/html

# 修改权限
chmod 777 ~/myproject/html

# 或在docker-compose.yml中指定用户
services:
  app:
    user: "1000:1000"
```

### 问题2：Volume不同步
```bash
# 检查挂载
docker inspect container_name | grep -A 10 Mounts

# 重新挂载
docker-compose down
docker-compose up -d
```

### 问题3：数据丢失
```bash
# 检查volume是否存在
docker volume ls

# 恢复备份
docker run --rm \
  -v myvolume:/data \
  -v ~/backup:/backup \
  ubuntu tar xzf /backup/backup.tar.gz -C /data
```

---

## 最佳实践总结

✅ **生产环境**：使用命名卷  
✅ **开发环境**：使用绑定挂载  
✅ **敏感文件**：使用只读模式  
✅ **重要数据**：定期备份  
✅ **权限管理**：明确指定用户  
✅ **清理资源**：定期清理未使用的volume  

---

**现在开始实践吧！** 🚀

