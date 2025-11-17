# Nginx 快速参考卡片

## 🚀 快速开始

### 安装
```bash
# Ubuntu/Debian
sudo apt install nginx

# CentOS/RHEL
sudo yum install nginx

# 启动
sudo systemctl start nginx
sudo systemctl enable nginx
```

### 基本命令
```bash
nginx -v              # 查看版本
nginx -t              # 测试配置
nginx -s start        # 启动
nginx -s stop         # 停止
nginx -s reload       # 重新加载
nginx -s reopen       # 重新打开日志
```

---

## 📝 配置文件结构

```nginx
# 全局块
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

# events块
events {
    worker_connections 1024;
    use epoll;
}

# http块
http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;
    
    # server块
    server {
        listen 80;
        server_name example.com;
        
        # location块
        location / {
            root /var/www/html;
            index index.html;
        }
    }
}
```

---

## 🎯 常用配置片段

### 1. 静态网站
```nginx
server {
    listen 80;
    server_name example.com;
    root /var/www/html;
    index index.html;
    
    location / {
        try_files $uri $uri/ =404;
    }
}
```

### 2. 反向代理
```nginx
server {
    listen 80;
    server_name example.com;
    
    location / {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

### 3. 负载均衡
```nginx
upstream backend {
    server 192.168.1.1:8080 weight=5;
    server 192.168.1.2:8080 weight=3;
}

server {
    listen 80;
    location / {
        proxy_pass http://backend;
    }
}
```

### 4. HTTPS
```nginx
server {
    listen 443 ssl http2;
    server_name example.com;
    
    ssl_certificate /path/to/cert.crt;
    ssl_certificate_key /path/to/key.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
}
```

### 5. URL重写
```nginx
server {
    listen 80;
    
    rewrite ^/old$ /new permanent;
    rewrite ^/user/(\d+)$ /profile?id=$1 last;
    
    location / {
        root /var/www/html;
    }
}
```

### 6. 缓存
```nginx
proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m;

server {
    location ~* \.(jpg|css|js)$ {
        expires 30d;
    }
    
    location /api {
        proxy_pass http://backend;
        proxy_cache my_cache;
        proxy_cache_valid 200 10m;
    }
}
```

### 7. Gzip压缩
```nginx
http {
    gzip on;
    gzip_comp_level 6;
    gzip_types text/plain text/css application/json;
}
```

### 8. 访问控制
```nginx
server {
    location /admin {
        allow 192.168.1.0/24;
        deny all;
    }
    
    location /api {
        limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
        limit_req zone=api burst=20;
    }
}
```

---

## 📊 Location匹配规则

| 符号 | 说明 | 优先级 |
|------|------|--------|
| `=` | 精确匹配 | 1 (最高) |
| `^~` | 前缀匹配 | 2 |
| `~` | 正则匹配（区分大小写） | 3 |
| `~*` | 正则匹配（不区分大小写） | 3 |
| `/` | 通用匹配 | 4 (最低) |

**示例：**
```nginx
location = /exact { }           # 只匹配 /exact
location ^~ /prefix { }         # 匹配 /prefix 开头
location ~ \.php$ { }           # 匹配 .php 结尾
location / { }                  # 匹配所有
```

---

## 🔧 常用指令

### 请求处理
| 指令 | 说明 |
|------|------|
| `root` | 设置根目录 |
| `alias` | 设置别名 |
| `index` | 设置默认文件 |
| `try_files` | 尝试多个文件 |
| `error_page` | 设置错误页面 |
| `rewrite` | URL重写 |
| `return` | 返回响应 |

### 代理相关
| 指令 | 说明 |
|------|------|
| `proxy_pass` | 代理地址 |
| `proxy_set_header` | 设置代理头 |
| `proxy_connect_timeout` | 连接超时 |
| `proxy_read_timeout` | 读超时 |
| `proxy_send_timeout` | 写超时 |
| `proxy_cache` | 启用缓存 |
| `proxy_cache_valid` | 缓存有效期 |

### 性能相关
| 指令 | 说明 |
|------|------|
| `worker_processes` | worker进程数 |
| `worker_connections` | 最大连接数 |
| `keepalive_timeout` | 连接超时 |
| `sendfile` | 启用sendfile |
| `tcp_nopush` | TCP优化 |
| `gzip` | 启用压缩 |

### 日志相关
| 指令 | 说明 |
|------|------|
| `access_log` | 访问日志 |
| `error_log` | 错误日志 |
| `log_format` | 日志格式 |

---

## 📈 常用变量

| 变量 | 说明 |
|------|------|
| `$remote_addr` | 客户端IP |
| `$remote_user` | 客户端用户名 |
| `$time_local` | 本地时间 |
| `$request` | 完整请求行 |
| `$request_method` | 请求方法 |
| `$request_uri` | 完整请求URI |
| `$scheme` | 协议（http/https） |
| `$host` | 主机名 |
| `$server_port` | 服务器端口 |
| `$status` | 响应状态码 |
| `$body_bytes_sent` | 响应体大小 |
| `$http_referer` | 来源页面 |
| `$http_user_agent` | 用户代理 |
| `$request_time` | 请求处理时间 |
| `$upstream_response_time` | 后端响应时间 |

---

## 🔍 故障排查

### 检查配置
```bash
nginx -t              # 测试配置语法
nginx -T              # 显示完整配置
```

### 查看日志
```bash
tail -f /var/log/nginx/error.log      # 错误日志
tail -f /var/log/nginx/access.log     # 访问日志
```

### 查看进程
```bash
ps aux | grep nginx           # 查看进程
netstat -tlnp | grep nginx    # 查看端口
lsof -i :80                   # 查看80端口占用
```

### 常见错误

| 错误 | 原因 | 解决 |
|------|------|------|
| `bind() failed` | 端口被占用 | 检查端口占用情况 |
| `file not found` | 文件不存在 | 检查root路径 |
| `upstream timed out` | 后端超时 | 增加超时时间 |
| `permission denied` | 权限不足 | 检查文件权限 |

---

## 🎓 学习资源

### 官方文档
- [Nginx官方文档](http://nginx.org/en/docs/)
- [Nginx中文文档](https://nginx.org/en/docs/)

### 在线工具
- [Nginx配置生成器](https://www.digitalocean.com/community/tools/nginx)
- [正则表达式测试](https://regex101.com/)

### 推荐书籍
- 《Nginx高性能Web服务器详解》
- 《深入浅出Nginx》
- 《Nginx模块开发指南》

---

## 💾 配置文件位置

| 系统 | 位置 |
|------|------|
| Ubuntu/Debian | `/etc/nginx/nginx.conf` |
| CentOS/RHEL | `/etc/nginx/nginx.conf` |
| macOS | `/usr/local/etc/nginx/nginx.conf` |
| Docker | `/etc/nginx/nginx.conf` |

---

## 🔐 安全配置

```nginx
server {
    # 隐藏版本
    server_tokens off;
    
    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    
    # HTTPS重定向
    if ($scheme != "https") {
        return 301 https://$server_name$request_uri;
    }
    
    # HSTS
    add_header Strict-Transport-Security "max-age=31536000" always;
}
```

---

## 📋 性能优化检查清单

- [ ] 设置 `worker_processes auto`
- [ ] 调整 `worker_connections`
- [ ] 启用 `sendfile on`
- [ ] 启用 `tcp_nopush on`
- [ ] 启用 `gzip on`
- [ ] 配置缓存策略
- [ ] 设置合理的超时时间
- [ ] 启用 `keepalive_timeout`
- [ ] 配置日志轮转
- [ ] 监控系统资源

---

## 🚀 快速部署模板

```nginx
# 完整的生产级配置模板
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 4096;
    use epoll;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    log_format main '$remote_addr - $remote_user [$time_local] '
                    '"$request" $status $body_bytes_sent '
                    '"$http_referer" "$http_user_agent"';

    access_log /var/log/nginx/access.log main;

    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;

    gzip on;
    gzip_comp_level 6;
    gzip_types text/plain text/css application/json;

    upstream backend {
        server 192.168.1.1:8080;
        server 192.168.1.2:8080;
    }

    server {
        listen 80;
        server_name example.com;
        return 301 https://$server_name$request_uri;
    }

    server {
        listen 443 ssl http2;
        server_name example.com;

        ssl_certificate /etc/nginx/ssl/cert.crt;
        ssl_certificate_key /etc/nginx/ssl/key.key;
        ssl_protocols TLSv1.2 TLSv1.3;

        server_tokens off;
        add_header X-Frame-Options "SAMEORIGIN" always;

        location / {
            proxy_pass http://backend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }
    }
}
```

---

**最后更新**: 2025年10月
**版本**: 1.0

