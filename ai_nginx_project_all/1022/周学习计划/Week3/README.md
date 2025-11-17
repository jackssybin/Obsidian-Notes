# 第3周：核心概念 - 负载均衡与反向代理进阶

## 📅 周学习目标

本周重点是学习负载均衡的各种算法和反向代理的高级特性，为后续的高可用部署打下基础。

### 学习成果
- ✅ 掌握upstream块的配置
- ✅ 理解各种负载均衡算法
- ✅ 能够配置反向代理缓存
- ✅ 理解缓存键和过期策略
- ✅ 能够配置WebSocket代理

---

## 📚 每日学习计划

### 周一-二：负载均衡详解（3小时）

**学习内容**
- [ ] Upstream块配置
- [ ] 轮询算法
- [ ] 加权轮询
- [ ] IP哈希
- [ ] 最少连接

**Upstream块基础**
```nginx
upstream backend {
    server 192.168.1.10:8080;
    server 192.168.1.11:8080;
    server 192.168.1.12:8080;
}

server {
    listen 80;
    location / {
        proxy_pass http://backend;
    }
}
```

**轮询算法（默认）**
```nginx
upstream backend {
    server 192.168.1.10:8080;
    server 192.168.1.11:8080;
    server 192.168.1.12:8080;
}
# 按顺序轮流分配请求
```

**加权轮询**
```nginx
upstream backend {
    server 192.168.1.10:8080 weight=5;
    server 192.168.1.11:8080 weight=3;
    server 192.168.1.12:8080 weight=2;
}
# 按权重分配请求
```

**IP哈希**
```nginx
upstream backend {
    ip_hash;
    server 192.168.1.10:8080;
    server 192.168.1.11:8080;
    server 192.168.1.12:8080;
}
# 同一客户端IP总是分配到同一服务器
```

**最少连接**
```nginx
upstream backend {
    least_conn;
    server 192.168.1.10:8080;
    server 192.168.1.11:8080;
    server 192.168.1.12:8080;
}
# 分配给连接数最少的服务器
```

**实践任务**
- [ ] 配置upstream块
- [ ] 测试各种负载均衡算法
- [ ] 观察请求分配情况

---

### 周三-四：反向代理进阶（2.5小时）

**学习内容**
- [ ] proxy_cache指令
- [ ] 缓存键配置
- [ ] 缓存过期策略
- [ ] 缓存状态

**反向代理缓存**
```nginx
# 定义缓存路径
proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m;

server {
    listen 80;
    location / {
        # 启用缓存
        proxy_cache my_cache;
        
        # 缓存键
        proxy_cache_key "$scheme$request_method$host$request_uri";
        
        # 缓存有效期
        proxy_cache_valid 200 10m;
        proxy_cache_valid 404 1m;
        
        # 代理
        proxy_pass http://backend;
    }
}
```

**缓存键配置**
```nginx
# 默认缓存键
proxy_cache_key "$scheme$request_method$host$request_uri";

# 自定义缓存键
proxy_cache_key "$scheme$request_method$host$request_uri$cookie_user";

# 包含查询参数
proxy_cache_key "$scheme$request_method$host$request_uri$args";
```

**缓存过期策略**
```nginx
# 不同状态码的缓存时间
proxy_cache_valid 200 10m;
proxy_cache_valid 301 302 1h;
proxy_cache_valid 404 1m;
proxy_cache_valid any 1m;

# 缓存过期后仍可使用
proxy_cache_use_stale error timeout updating http_500 http_502 http_503 http_504;
```

**缓存状态**
```nginx
# 在响应头中显示缓存状态
add_header X-Cache-Status $upstream_cache_status;

# 缓存状态值：
# HIT - 缓存命中
# MISS - 缓存未命中
# EXPIRED - 缓存过期
# UPDATING - 缓存更新中
# STALE - 使用过期缓存
```

**实践任务**
- [ ] 配置反向代理缓存
- [ ] 测试缓存键
- [ ] 观察缓存状态

---

### 周五：WebSocket支持（1.5小时）

**学习内容**
- [ ] WebSocket协议
- [ ] Upgrade头
- [ ] WebSocket代理配置
- [ ] 长连接处理

**WebSocket代理配置**
```nginx
upstream websocket_backend {
    server 192.168.1.10:8080;
    server 192.168.1.11:8080;
}

server {
    listen 80;
    server_name example.com;

    location /ws {
        proxy_pass http://websocket_backend;
        
        # WebSocket支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 代理头
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 超时设置
        proxy_read_timeout 86400;
        proxy_send_timeout 86400;
    }
}
```

**关键配置说明**
- `proxy_http_version 1.1` - 使用HTTP/1.1
- `Upgrade` - 升级协议
- `Connection: upgrade` - 保持连接
- `proxy_read_timeout` - 读超时（WebSocket需要较长）
- `proxy_send_timeout` - 写超时

**实践任务**
- [ ] 配置WebSocket代理
- [ ] 测试WebSocket连接
- [ ] 验证长连接

---

## 🎯 周末复习与实践

### 周六-日：实践项目（3小时）

**项目2：配置反向代理**

任务：
1. 配置upstream块
2. 配置反向代理
3. 配置缓存
4. 测试负载均衡

配置示例：
```nginx
upstream backend {
    server 127.0.0.1:8001 weight=5;
    server 127.0.0.1:8002 weight=3;
    server 127.0.0.1:8003 weight=2;
}

proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m;

server {
    listen 80;
    server_name example.com;

    location / {
        proxy_cache my_cache;
        proxy_cache_key "$scheme$request_method$host$request_uri";
        proxy_cache_valid 200 10m;
        proxy_pass http://backend;
        
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

**检查清单**
- [ ] Upstream配置正确
- [ ] 负载均衡生效
- [ ] 缓存配置正确
- [ ] 能观察缓存状态

---

## 📝 学习笔记模板

### 负载均衡算法
- 轮询
- 加权轮询
- IP哈希
- 最少连接

### 反向代理缓存
- 缓存路径
- 缓存键
- 缓存过期
- 缓存状态

### WebSocket配置
- Upgrade头
- Connection头
- 超时设置

---

## 🔗 参考资源

- Upstream模块: http://nginx.org/en/docs/http/ngx_http_upstream_module.html
- Proxy模块: http://nginx.org/en/docs/http/ngx_http_proxy_module.html
- WebSocket支持: https://nginx.org/en/docs/http/websocket.html

---

## ✅ 周学习完成检查

- [ ] 理解负载均衡算法
- [ ] 能配置upstream块
- [ ] 能配置反向代理缓存
- [ ] 能配置WebSocket代理
- [ ] 完成项目2
- [ ] 整理学习笔记

**下一周预告**: 学习HTTPS和SSL、URL重写、Gzip压缩

---

**创建时间**: 2025年10月
**难度等级**: ⭐⭐ 中级
**预计时间**: 15-20小时

