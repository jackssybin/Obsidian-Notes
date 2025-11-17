# Docker Volumes 详细教程

## 什么是Docker Volumes？

Docker Volumes是用于**持久化和共享容器数据**的机制。当容器删除时，容器内的数据会丢失，而volumes可以将数据保存在容器外。

### 核心特点
- 📦 数据持久化 - 容器删除后数据仍然存在
- 🔄 数据共享 - 多个容器可以共享同一个volume
- 🎯 性能优化 - 比绑定挂载性能更好
- 🔐 权限管理 - 独立的权限控制
- 🌍 跨平台 - 在Windows、Mac、Linux上都能使用

---

## Docker Volumes的三种类型

### 1️⃣ 命名卷（Named Volumes）- 推荐

**特点**：
- 由Docker管理
- 有明确的名称
- 存储在Docker管理的目录中
- 最安全、最易维护

**创建命名卷**：
```bash
# 创建卷
docker volume create myvolume

# 查看所有卷
docker volume ls

# 查看卷详情
docker volume inspect myvolume

# 删除卷
docker volume rm myvolume

# 删除未使用的卷
docker volume prune
```

**使用命名卷**：
```bash
# 运行容器时挂载
docker run -v myvolume:/data ubuntu

# 或使用长格式
docker run --mount source=myvolume,target=/data ubuntu
```

**在Docker Compose中使用**：
```yaml
version: '3.8'

services:
  db:
    image: mysql:8.0
    volumes:
      - db_data:/var/lib/mysql

volumes:
  db_data:
    # 可选配置
    driver: local
    driver_opts:
      type: tmpfs
      device: tmpfs
```

---

### 2️⃣ 绑定挂载（Bind Mounts）- 本地文件映射

**特点**：
- 直接映射本地文件系统
- 主机和容器共享文件
- 适合开发环境
- 需要手动管理路径

**使用绑定挂载**：
```bash
# 基本用法
docker run -v /host/path:/container/path ubuntu

# 只读模式
docker run -v /host/path:/container/path:ro ubuntu

# 读写模式（默认）
docker run -v /host/path:/container/path:rw ubuntu
```

**在Docker Compose中使用**：
```yaml
version: '3.8'

services:
  web:
    image: nginx:latest
    volumes:
      # 绝对路径
      - /home/user/html:/usr/share/nginx/html
      
      # 相对路径（相对于docker-compose.yml）
      - ./html:/usr/share/nginx/html
      
      # 只读
      - ./config:/etc/nginx/conf.d:ro
      
      # 读写
      - ./data:/app/data:rw
```

**Windows路径示例**：
```yaml
services:
  web:
    volumes:
      # Windows路径
      - C:\Users\username\html:/usr/share/nginx/html
      
      # 或使用相对路径
      - ./html:/usr/share/nginx/html
```

---

### 3️⃣ tmpfs挂载（临时文件系统）

**特点**：
- 数据存储在内存中
- 容器停止时数据丢失
- 适合临时数据
- 性能最快

**使用tmpfs**：
```bash
docker run --tmpfs /app/temp ubuntu
```

**在Docker Compose中使用**：
```yaml
services:
  app:
    image: ubuntu
    tmpfs:
      - /app/temp
      - /tmp
```

---

## 本地文件映射详解

### 绑定挂载的工作原理

```
主机文件系统                    容器文件系统
┌─────────────────┐            ┌──────────────┐
│ /home/user/data │ ◄────────► │ /app/data    │
│  (主机路径)     │   映射      │ (容器路径)   │
└─────────────────┘            └──────────────┘
```

### 实际例子

**场景1：开发Web应用**

```bash
# 主机上有项目文件
# /home/user/myapp/
#   ├── index.html
#   ├── style.css
#   └── script.js

# 运行容器并映射
docker run -v /home/user/myapp:/usr/share/nginx/html -p 8080:80 nginx

# 现在：
# - 主机上修改 /home/user/myapp/index.html
# - 容器内立即看到 /usr/share/nginx/html/index.html 的变化
# - 访问 http://localhost:8080 看到最新内容
```

**场景2：数据库数据持久化**

```bash
# 创建本地数据目录
mkdir -p /home/user/mysql_data

# 运行MySQL容器
docker run -v /home/user/mysql_data:/var/lib/mysql \
  -e MYSQL_ROOT_PASSWORD=root123 \
  mysql:8.0

# 数据保存在 /home/user/mysql_data
# 即使容器删除，数据仍然存在
```

---

## 更新Volume位置

### 方法1：修改docker-compose.yml

**原始配置**：
```yaml
services:
  db:
    image: mysql:8.0
    volumes:
      - ./data:/var/lib/mysql
```

**更新位置**：
```yaml
services:
  db:
    image: mysql:8.0
    volumes:
      - /new/path/data:/var/lib/mysql
```

**应用更改**：
```bash
# 停止旧容器
docker-compose down

# 启动新容器（使用新位置）
docker-compose up -d
```

### 方法2：迁移现有数据

**步骤1：备份数据**
```bash
# 查看当前volume
docker volume ls

# 检查volume位置
docker volume inspect myvolume
# 输出示例：
# [
#   {
#     "Mountpoint": "/var/lib/docker/volumes/myvolume/_data"
#   }
# ]

# 备份数据
cp -r /var/lib/docker/volumes/myvolume/_data /backup/myvolume_backup
```

**步骤2：创建新volume**
```bash
# 创建新volume
docker volume create myvolume_new

# 复制数据到新volume
docker run --rm \
  -v myvolume:/old_data \
  -v myvolume_new:/new_data \
  ubuntu cp -r /old_data/* /new_data/
```

**步骤3：更新配置**
```yaml
services:
  db:
    volumes:
      - myvolume_new:/var/lib/mysql
```

**步骤4：重启服务**
```bash
docker-compose down
docker-compose up -d
```

### 方法3：使用绑定挂载更改位置

**从命名卷迁移到绑定挂载**：

```bash
# 1. 停止容器
docker-compose down

# 2. 导出数据
docker run --rm \
  -v myvolume:/data \
  -v /home/user/backup:/backup \
  ubuntu cp -r /data/* /backup/

# 3. 更新docker-compose.yml
# 从：
#   volumes:
#     - myvolume:/var/lib/mysql
# 改为：
#   volumes:
#     - ./mysql_data:/var/lib/mysql

# 4. 复制数据到新位置
mkdir -p ./mysql_data
cp -r /home/user/backup/* ./mysql_data/

# 5. 启动容器
docker-compose up -d
```

---

## 常见Volume操作

### 查看Volume信息

```bash
# 列出所有volume
docker volume ls

# 查看volume详情
docker volume inspect myvolume

# 查看volume使用情况
docker system df

# 查看容器使用的volume
docker inspect container_name | grep -A 20 Mounts
```

### 清理Volume

```bash
# 删除未使用的volume
docker volume prune

# 删除特定volume
docker volume rm myvolume

# 强制删除
docker volume rm -f myvolume

# 删除所有volume（谨慎！）
docker volume rm $(docker volume ls -q)
```

### 备份和恢复

**备份**：
```bash
# 备份命名卷
docker run --rm \
  -v myvolume:/data \
  -v /backup:/backup \
  ubuntu tar czf /backup/myvolume.tar.gz /data

# 备份绑定挂载
tar czf backup.tar.gz /home/user/data
```

**恢复**：
```bash
# 恢复命名卷
docker run --rm \
  -v myvolume:/data \
  -v /backup:/backup \
  ubuntu tar xzf /backup/myvolume.tar.gz -C /

# 恢复绑定挂载
tar xzf backup.tar.gz -C /
```

---

## Docker Compose中的完整示例

### 示例1：Web + 数据库 + 缓存

```yaml
version: '3.8'

services:
  web:
    image: nginx:latest
    ports:
      - "8080:80"
    volumes:
      # 绑定挂载：开发环境
      - ./html:/usr/share/nginx/html
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
    depends_on:
      - db

  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: myapp
    volumes:
      # 命名卷：数据持久化
      - db_data:/var/lib/mysql
      # 初始化脚本
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql:ro

  redis:
    image: redis:7-alpine
    volumes:
      # 命名卷：缓存数据
      - redis_data:/data

volumes:
  db_data:
  redis_data:
```

### 示例2：开发环境配置

```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "5000:5000"
    volumes:
      # 源代码映射（热重载）
      - ./src:/app/src
      # 配置文件映射
      - ./config:/app/config:ro
      # 日志目录
      - ./logs:/app/logs
    environment:
      - DEBUG=True
      - LOG_LEVEL=DEBUG
```

---

## 最佳实践

### ✅ 推荐做法

1. **生产环境使用命名卷**
   ```yaml
   volumes:
     - db_data:/var/lib/mysql
   ```

2. **开发环境使用绑定挂载**
   ```yaml
   volumes:
     - ./src:/app/src
   ```

3. **敏感文件使用只读**
   ```yaml
   volumes:
     - ./config:/etc/config:ro
   ```

4. **定期备份重要数据**
   ```bash
   docker run --rm -v myvolume:/data -v /backup:/backup \
     ubuntu tar czf /backup/backup.tar.gz /data
   ```

5. **使用.dockerignore排除不必要的文件**
   ```
   node_modules
   .git
   .env
   ```

### ❌ 避免做法

1. ❌ 在生产环境使用绑定挂载
2. ❌ 忘记备份重要数据
3. ❌ 使用root用户运行容器
4. ❌ 在volume中存储敏感信息
5. ❌ 不清理未使用的volume

---

## 常见问题

### Q1: 如何查看volume中的数据？
```bash
# 方法1：进入容器查看
docker exec -it container_name ls -la /data

# 方法2：使用临时容器查看
docker run --rm -v myvolume:/data ubuntu ls -la /data

# 方法3：查看volume位置
docker volume inspect myvolume
# 然后访问 Mountpoint 路径
```

### Q2: 如何在容器间共享volume？
```yaml
services:
  app1:
    image: ubuntu
    volumes:
      - shared_data:/data

  app2:
    image: ubuntu
    volumes:
      - shared_data:/data

volumes:
  shared_data:
```

### Q3: 绑定挂载的权限问题？
```bash
# 查看权限
ls -la /host/path

# 修改权限
chmod 777 /host/path

# 或在docker-compose.yml中指定用户
services:
  app:
    user: "1000:1000"
    volumes:
      - ./data:/app/data
```

### Q4: 如何限制volume大小？
```yaml
services:
  db:
    image: mysql:8.0
    volumes:
      - db_data:/var/lib/mysql

volumes:
  db_data:
    driver_opts:
      type: tmpfs
      device: tmpfs
      o: size=1g
```

---

## 总结

| 类型 | 用途 | 优点 | 缺点 |
|------|------|------|------|
| **命名卷** | 生产环境 | 安全、易管理 | 不直观 |
| **绑定挂载** | 开发环境 | 直观、灵活 | 权限复杂 |
| **tmpfs** | 临时数据 | 性能最快 | 数据易丢失 |

---

## 下一步

1. 在你的项目中实践使用volumes
2. 学习Docker网络配置
3. 探索Docker Swarm或Kubernetes

---

**祝你使用Docker Volumes愉快！** 🚀

