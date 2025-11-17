# Docker Volumes 快速参考卡片

## 三种Volume类型对比

| 特性 | 命名卷 | 绑定挂载 | tmpfs |
|------|--------|---------|-------|
| **管理方式** | Docker管理 | 手动管理 | 内存管理 |
| **存储位置** | Docker目录 | 本地文件系统 | 内存 |
| **性能** | 中等 | 一般 | 最快 |
| **数据持久化** | ✅ 是 | ✅ 是 | ❌ 否 |
| **跨平台** | ✅ 是 | ⚠️ 需要调整 | ✅ 是 |
| **适用场景** | 生产环境 | 开发环境 | 临时数据 |

---

## 常用命令速查

### Volume管理命令

```bash
# 创建卷
docker volume create myvolume

# 列出所有卷
docker volume ls

# 查看卷详情
docker volume inspect myvolume

# 删除卷
docker volume rm myvolume

# 删除未使用的卷
docker volume prune

# 查看系统使用情况
docker system df
```

### 容器挂载命令

```bash
# 短格式
docker run -v myvolume:/data ubuntu

# 长格式
docker run --mount source=myvolume,target=/data ubuntu

# 只读
docker run -v myvolume:/data:ro ubuntu

# 绑定挂载
docker run -v /host/path:/container/path ubuntu

# 相对路径
docker run -v ./data:/app/data ubuntu
```

---

## Docker Compose配置速查

### 基本语法

```yaml
# 命名卷
services:
  app:
    volumes:
      - myvolume:/data

volumes:
  myvolume:

# 绑定挂载
services:
  app:
    volumes:
      - ./data:/app/data
      - ./config:/etc/config:ro

# 长格式
services:
  app:
    volumes:
      - type: volume
        source: myvolume
        target: /data
      
      - type: bind
        source: ./data
        target: /app/data
        read_only: true
```

### 常见配置模式

```yaml
# 模式1：Web应用开发
services:
  web:
    volumes:
      - ./src:/app/src          # 源代码
      - ./config:/app/config:ro # 配置文件
      - ./logs:/app/logs        # 日志

# 模式2：数据库
services:
  db:
    volumes:
      - db_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql:ro

volumes:
  db_data:

# 模式3：多容器共享
services:
  app1:
    volumes:
      - shared:/data
  
  app2:
    volumes:
      - shared:/data

volumes:
  shared:

# 模式4：只读配置
services:
  app:
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
      - ./ssl:/etc/nginx/ssl:ro
```

---

## 实际操作速查

### 创建和使用

```bash
# 1. 创建卷
docker volume create mydata

# 2. 运行容器
docker run -d -v mydata:/data ubuntu

# 3. 验证
docker volume inspect mydata
docker exec container_name ls -la /data
```

### 数据迁移

```bash
# 1. 备份
docker run --rm -v myvolume:/data -v ~/backup:/backup \
  ubuntu tar czf /backup/backup.tar.gz /data

# 2. 恢复
docker run --rm -v newvolume:/data -v ~/backup:/backup \
  ubuntu tar xzf /backup/backup.tar.gz -C /data --strip-components=1

# 3. 容器间复制
docker run --rm \
  -v source_volume:/source \
  -v dest_volume:/dest \
  ubuntu cp -r /source/* /dest/
```

### 清理

```bash
# 删除未使用的卷
docker volume prune

# 删除特定卷
docker volume rm myvolume

# 删除所有卷（谨慎！）
docker volume rm $(docker volume ls -q)
```

---

## 常见问题速查

### Q: 如何查看volume中的数据？
```bash
# 方法1：进入容器
docker exec -it container_name ls -la /data

# 方法2：临时容器
docker run --rm -v myvolume:/data ubuntu ls -la /data

# 方法3：查看位置
docker volume inspect myvolume
# 然后访问 Mountpoint 路径
```

### Q: 如何更改volume位置？
```bash
# 1. 停止容器
docker-compose down

# 2. 修改docker-compose.yml
# 从：./old_path:/data
# 改为：./new_path:/data

# 3. 启动容器
docker-compose up -d
```

### Q: 权限问题怎么解决？
```bash
# 查看权限
ls -la /host/path

# 修改权限
chmod 777 /host/path

# 或指定用户
services:
  app:
    user: "1000:1000"
```

### Q: 如何在容器间共享数据？
```yaml
services:
  app1:
    volumes:
      - shared_data:/data
  
  app2:
    volumes:
      - shared_data:/data

volumes:
  shared_data:
```

### Q: 如何备份重要数据？
```bash
# 备份
docker run --rm \
  -v myvolume:/data \
  -v ~/backup:/backup \
  ubuntu tar czf /backup/backup.tar.gz /data

# 恢复
docker run --rm \
  -v myvolume:/data \
  -v ~/backup:/backup \
  ubuntu tar xzf /backup/backup.tar.gz -C /
```

---

## 最佳实践检查清单

### ✅ 应该做

- [ ] 生产环境使用命名卷
- [ ] 开发环境使用绑定挂载
- [ ] 敏感文件使用只读模式
- [ ] 定期备份重要数据
- [ ] 明确指定volume权限
- [ ] 使用相对路径便于迁移
- [ ] 定期清理未使用的volume
- [ ] 在docker-compose.yml中定义volume

### ❌ 不应该做

- [ ] 在生产环境使用绑定挂载
- [ ] 忘记备份重要数据
- [ ] 使用root用户运行容器
- [ ] 在volume中存储敏感信息
- [ ] 不清理未使用的volume
- [ ] 混淆volume和容器存储
- [ ] 忽视权限问题

---

## 故障排查流程

```
问题：Volume数据不同步
  ↓
1. 检查挂载是否正确
   docker inspect container_name | grep Mounts
  ↓
2. 检查路径是否存在
   ls -la /host/path
  ↓
3. 检查权限
   ls -la /host/path
  ↓
4. 重新启动容器
   docker-compose down
   docker-compose up -d
  ↓
5. 检查文件系统
   docker exec container_name df -h
```

---

## 性能优化建议

### 绑定挂载性能优化

```yaml
# 使用缓存选项
services:
  app:
    volumes:
      - ./src:/app/src:cached      # 主机缓存
      - ./data:/app/data:delegated # 容器缓存
```

### 命名卷性能优化

```yaml
volumes:
  db_data:
    driver: local
    driver_opts:
      type: tmpfs
      device: tmpfs
      o: size=1g
```

---

## 安全建议

### 权限管理

```bash
# 创建专用用户
useradd -m -u 1000 appuser

# 设置目录权限
chown -R 1000:1000 /host/path
chmod 755 /host/path
```

### 敏感数据保护

```yaml
services:
  app:
    volumes:
      # 敏感文件使用只读
      - ./secrets/config.json:/app/config.json:ro
      # 日志目录可写
      - ./logs:/app/logs
```

---

## 常用命令组合

### 完整的开发环境

```bash
# 创建项目
mkdir myproject && cd myproject

# 创建docker-compose.yml
cat > docker-compose.yml << 'EOF'
version: '3.8'
services:
  app:
    image: ubuntu
    volumes:
      - ./src:/app/src
      - ./data:/app/data
    working_dir: /app
    command: bash
EOF

# 启动
docker-compose up -d

# 进入容器
docker-compose exec app bash

# 停止
docker-compose down
```

### 完整的生产环境

```bash
# 创建卷
docker volume create app_data
docker volume create db_data

# 运行容器
docker run -d \
  --name app \
  -v app_data:/app/data \
  myapp:latest

docker run -d \
  --name db \
  -v db_data:/var/lib/mysql \
  mysql:8.0

# 备份
docker run --rm \
  -v app_data:/data \
  -v ~/backup:/backup \
  ubuntu tar czf /backup/app_backup.tar.gz /data
```

---

## 参考资源

- [Docker Volumes官方文档](https://docs.docker.com/storage/volumes/)
- [Docker Compose Volumes](https://docs.docker.com/compose/compose-file/compose-file-v3/#volumes)
- [Docker Storage驱动](https://docs.docker.com/storage/storagedriver/)

---

**快速参考完成！** 🚀

需要更多帮助？查看 `08_Docker_Volumes详细教程.md` 或 `09_Volumes实践指南.md`

