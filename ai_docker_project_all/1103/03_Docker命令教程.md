# Docker 命令完全教程

## 命令分类

Docker命令主要分为以下几类：
- 镜像相关命令
- 容器相关命令
- 容器管理命令
- 网络相关命令
- 数据卷相关命令

---

## 一、镜像相关命令

### 1. docker pull - 拉取镜像

```bash
# 拉取最新版本
docker pull ubuntu

# 拉取指定版本
docker pull ubuntu:20.04

# 拉取指定仓库的镜像
docker pull docker.io/library/ubuntu
```

### 2. docker images - 查看本地镜像

```bash
# 列出所有镜像
docker images

# 只显示镜像ID
docker images -q

# 显示完整的镜像ID
docker images --no-trunc

# 查看特定镜像
docker images ubuntu
```

### 3. docker build - 构建镜像

```bash
# 从Dockerfile构建镜像
docker build -t myapp:1.0 .

# 指定Dockerfile路径
docker build -f ./Dockerfile -t myapp:1.0 .

# 构建时传入参数
docker build --build-arg VERSION=1.0 -t myapp:1.0 .
```

### 4. docker tag - 标记镜像

```bash
# 为镜像添加标签
docker tag myapp:1.0 myapp:latest

# 为镜像添加仓库前缀
docker tag myapp:1.0 myregistry.com/myapp:1.0
```

### 5. docker push - 推送镜像

```bash
# 推送镜像到仓库
docker push myregistry.com/myapp:1.0

# 推送到Docker Hub
docker push username/myapp:1.0
```

### 6. docker rmi - 删除镜像

```bash
# 删除指定镜像
docker rmi ubuntu:20.04

# 删除多个镜像
docker rmi ubuntu:20.04 alpine:latest

# 强制删除
docker rmi -f ubuntu:20.04

# 删除所有未使用的镜像
docker image prune -a
```

### 7. docker inspect - 查看镜像详细信息

```bash
# 查看镜像详细信息
docker inspect ubuntu:20.04

# 只查看特定字段
docker inspect -f '{{.Architecture}}' ubuntu:20.04
```

---

## 二、容器相关命令

### 1. docker run - 运行容器

```bash
# 基本用法
docker run ubuntu echo "Hello Docker"

# 交互式运行
docker run -it ubuntu /bin/bash

# 后台运行
docker run -d ubuntu sleep 1000

# 指定容器名称
docker run --name mycontainer ubuntu

# 映射端口
docker run -p 8080:80 nginx

# 映射多个端口
docker run -p 8080:80 -p 8443:443 nginx

# 挂载数据卷
docker run -v /host/path:/container/path ubuntu

# 设置环境变量
docker run -e DATABASE_URL=localhost ubuntu

# 设置资源限制
docker run -m 512m --cpus 1 ubuntu

# 自动删除容器
docker run --rm ubuntu echo "Hello"

# 指定工作目录
docker run -w /app ubuntu pwd
```

### 2. docker ps - 查看容器

```bash
# 查看运行中的容器
docker ps

# 查看所有容器（包括已停止）
docker ps -a

# 只显示容器ID
docker ps -q

# 显示最近创建的N个容器
docker ps -n 5

# 显示容器大小
docker ps -s
```

### 3. docker start/stop/restart - 容器生命周期

```bash
# 启动已停止的容器
docker start mycontainer

# 停止运行中的容器
docker stop mycontainer

# 强制停止容器
docker kill mycontainer

# 重启容器
docker restart mycontainer

# 暂停容器
docker pause mycontainer

# 恢复暂停的容器
docker unpause mycontainer
```

### 4. docker rm - 删除容器

```bash
# 删除已停止的容器
docker rm mycontainer

# 删除运行中的容器
docker rm -f mycontainer

# 删除所有已停止的容器
docker container prune

# 删除所有容器
docker rm -f $(docker ps -aq)
```

### 5. docker logs - 查看容器日志

```bash
# 查看容器日志
docker logs mycontainer

# 实时查看日志
docker logs -f mycontainer

# 显示最后100行
docker logs --tail 100 mycontainer

# 显示时间戳
docker logs -t mycontainer

# 显示最后1小时的日志
docker logs --since 1h mycontainer
```

### 6. docker exec - 在运行中的容器执行命令

```bash
# 执行命令
docker exec mycontainer ls -la

# 交互式执行
docker exec -it mycontainer /bin/bash

# 以特定用户执行
docker exec -u root mycontainer apt-get update
```

### 7. docker inspect - 查看容器详细信息

```bash
# 查看容器详细信息
docker inspect mycontainer

# 查看容器IP地址
docker inspect -f '{{.NetworkSettings.IPAddress}}' mycontainer

# 查看容器挂载的卷
docker inspect -f '{{.Mounts}}' mycontainer
```

---

## 三、数据卷相关命令

### 1. docker volume create - 创建数据卷

```bash
# 创建数据卷
docker volume create myvolume

# 创建指定驱动的数据卷
docker volume create -d local myvolume
```

### 2. docker volume ls - 列出数据卷

```bash
# 列出所有数据卷
docker volume ls

# 过滤数据卷
docker volume ls -f name=myvolume
```

### 3. docker volume inspect - 查看数据卷详情

```bash
# 查看数据卷详情
docker volume inspect myvolume
```

### 4. docker volume rm - 删除数据卷

```bash
# 删除数据卷
docker volume rm myvolume

# 删除所有未使用的数据卷
docker volume prune
```

---

## 四、网络相关命令

### 1. docker network create - 创建网络

```bash
# 创建桥接网络
docker network create mynetwork

# 创建指定子网的网络
docker network create --subnet=172.20.0.0/16 mynetwork
```

### 2. docker network ls - 列出网络

```bash
# 列出所有网络
docker network ls
```

### 3. docker network connect/disconnect - 连接/断开网络

```bash
# 连接容器到网络
docker network connect mynetwork mycontainer

# 断开容器与网络的连接
docker network disconnect mynetwork mycontainer
```

---

## 五、系统相关命令

### 1. docker version - 查看版本

```bash
docker version
```

### 2. docker info - 查看系统信息

```bash
docker info
```

### 3. docker system df - 查看磁盘使用情况

```bash
docker system df
```

### 4. docker system prune - 清理系统

```bash
# 清理未使用的容器、镜像、网络
docker system prune

# 同时清理数据卷
docker system prune -a --volumes
```

---

## 常用命令速查表

| 命令 | 说明 |
|------|------|
| `docker pull <image>` | 拉取镜像 |
| `docker run <image>` | 运行容器 |
| `docker ps` | 查看容器 |
| `docker logs <container>` | 查看日志 |
| `docker exec -it <container> bash` | 进入容器 |
| `docker stop <container>` | 停止容器 |
| `docker rm <container>` | 删除容器 |
| `docker build -t <tag> .` | 构建镜像 |
| `docker images` | 查看镜像 |
| `docker rmi <image>` | 删除镜像 |

---

## 实践练习

### 练习1：运行一个简单的容器
```bash
docker run -it ubuntu /bin/bash
# 在容器内执行命令
apt-get update
apt-get install -y curl
curl https://www.google.com
exit
```

### 练习2：后台运行Nginx
```bash
docker run -d -p 8080:80 --name mynginx nginx
# 访问 http://localhost:8080
docker logs mynginx
docker stop mynginx
docker rm mynginx
```

### 练习3：使用数据卷
```bash
docker volume create mydata
docker run -v mydata:/data -it ubuntu /bin/bash
# 在容器内创建文件
echo "Hello" > /data/hello.txt
exit
# 验证数据卷中的文件
docker run -v mydata:/data ubuntu cat /data/hello.txt
```

---

## 下一步

现在你已经掌握了基本的Docker命令，接下来：

1. 打开 `04_Docker_Compose教程.md` 学习容器编排
2. 打开 `05_实战项目.md` 进行实际项目练习

---

## 获取帮助

```bash
# 查看Docker命令帮助
docker --help

# 查看特定命令帮助
docker run --help
docker ps --help
```

