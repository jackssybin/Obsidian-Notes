# ⚡ Nginx调优参考速查表

## 🎯 快速查询指南

本文档提供Nginx调优的快速参考，包括常用参数、配置示例和故障排查。

---

## 📋 调优参数速查表

### Worker进程配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `worker_processes` | 1 | auto | 自动检测CPU核心数 |
| `worker_rlimit_nofile` | 无限制 | 65535 | 最大文件描述符 |
| `worker_priority` | 0 | -5 | 进程优先级 |
| `worker_cpu_affinity` | 无 | 0001 0010... | 绑定CPU核心 |

### 事件配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `worker_connections` | 1024 | 10000 | 最大连接数 |
| `use` | select | epoll | 事件驱动模型 |
| `multi_accept` | off | on | 一次接受多个连接 |
| `accept_mutex` | on | off | 互斥锁 |

### HTTP配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `sendfile` | off | on | 零复制 |
| `tcp_nopush` | off | on | TCP优化 |
| `tcp_nodelay` | on | off | TCP优化 |
| `keepalive_timeout` | 75s | 65s | 连接超时 |
| `keepalive_requests` | 100 | 100 | 连接请求数 |

### 缓冲区配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `client_body_buffer_size` | 8k/16k | 128k | 请求体缓冲 |
| `client_max_body_size` | 1m | 10m | 最大请求体 |
| `proxy_buffer_size` | 4k/8k | 4k | 代理缓冲 |
| `proxy_buffers` | 8 4k/8k | 8 4k | 代理缓冲数 |

### 缓存配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `proxy_cache_valid` | 无 | 200 10m | 缓存有效期 |
| `proxy_cache_use_stale` | off | on | 使用过期缓存 |
| `proxy_cache_background_update` | off | on | 后台更新 |
| `proxy_cache_lock` | off | on | 缓存锁 |

### 压缩配置

| 参数 | 默认值 | 推荐值 | 说明 |
|------|------|------|------|
| `gzip` | off | on | 启用压缩 |
| `gzip_comp_level` | 1 | 6 | 压缩级别 |
| `gzip_min_length` | 20 | 1000 | 最小压缩大小 |
| `gzip_types` | text/html | 多种 | 压缩类型 |

---

## 🔧 常用配置片段

### 高并发配置

```nginx
worker_processes auto;
worker_rlimit_nofile 65535;

events {
    worker_connections 10000;
    use epoll;
    multi_accept on;
}

http {
    sendfile on;
    tcp_nopush on;
    tcp_nodelay off;
    keepalive_timeout 65;
    keepalive_requests 100;
}
```

### 静态文件优化

```nginx
http {
    sendfile on;
    tcp_nopush on;
    
    open_file_cache max=1000 inactive=20s;
    open_file_cache_valid 30s;
    
    gzip on;
    gzip_types text/plain text/css application/json;
    gzip_comp_level 6;
    
    location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

### 反向代理优化

```nginx
upstream backend {
    least_conn;
    keepalive 32;
    server backend1.example.com;
    server backend2.example.com;
}

server {
    location / {
        proxy_http_version 1.1;
        proxy_set_header Connection "";
        proxy_connect_timeout 5s;
        proxy_send_timeout 10s;
        proxy_read_timeout 10s;
        proxy_pass http://backend;
    }
}
```

### 缓存优化

```nginx
proxy_cache_path /var/cache/nginx 
    levels=1:2 
    keys_zone=cache:100m 
    max_size=10g 
    inactive=60m;

server {
    location / {
        proxy_cache cache;
        proxy_cache_valid 200 10m;
        proxy_cache_use_stale error timeout;
        add_header X-Cache-Status $upstream_cache_status;
        proxy_pass http://backend;
    }
}
```

### SSL优化

```nginx
server {
    listen 443 ssl http2;
    
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    ssl_session_cache shared:SSL:50m;
    ssl_session_timeout 1d;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;
}
```

### 限流保护

```nginx
limit_conn_zone $binary_remote_addr zone=addr:10m;
limit_req_zone $binary_remote_addr zone=req:10m rate=10r/s;

server {
    location / {
        limit_conn addr 10;
        limit_req zone=req burst=20 nodelay;
        proxy_pass http://backend;
    }
}
```

---

## 📊 性能诊断命令

### 查看Nginx状态

```bash
# 查看进程
ps aux | grep nginx

# 查看监听端口
netstat -tlnp | grep nginx
ss -tlnp | grep nginx

# 查看连接数
netstat -an | grep ESTABLISHED | wc -l

# 查看配置
nginx -T
nginx -t

# 查看版本
nginx -v
nginx -V
```

### 查看系统资源

```bash
# CPU使用率
top
htop

# 内存使用
free -h
vmstat 1 5

# 磁盘I/O
iostat -x 1 5
iotop

# 网络流量
iftop
nethogs
```

### 查看日志

```bash
# 实时日志
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log

# 统计请求
awk '{print $1}' /var/log/nginx/access.log | sort | uniq -c | sort -rn | head -20

# 统计响应时间
awk '{print $NF}' /var/log/nginx/access.log | sort -n | tail -20

# 统计状态码
awk '{print $9}' /var/log/nginx/access.log | sort | uniq -c
```

---

## 🔍 故障排查速查表

### 问题：Nginx无法启动

```bash
# 检查配置
sudo nginx -t

# 查看错误日志
sudo tail -50 /var/log/nginx/error.log

# 检查端口占用
sudo netstat -tlnp | grep :80

# 检查权限
ls -la /var/log/nginx/
ls -la /var/run/
```

### 问题：响应缓慢

```bash
# 检查CPU
top

# 检查内存
free -h

# 检查磁盘I/O
iostat -x 1 5

# 检查网络
iftop

# 查看慢查询
tail -f /var/log/nginx/access.log | awk '$NF > 1 {print}'
```

### 问题：连接超时

```bash
# 检查连接数
netstat -an | grep ESTABLISHED | wc -l

# 检查TIME_WAIT
netstat -an | grep TIME_WAIT | wc -l

# 检查配置
nginx -T | grep timeout

# 调整系统参数
sudo sysctl -a | grep tcp
```

### 问题：内存泄漏

```bash
# 监控内存
watch -n 1 'ps aux | grep nginx'

# 查看内存映射
pmap -x $(pgrep -f 'nginx: master')

# 检查缓存配置
nginx -T | grep cache

# 检查日志大小
du -sh /var/log/nginx/
```

---

## 📈 性能测试工具

### Apache Bench (ab)

```bash
# 基本测试
ab -n 10000 -c 100 http://example.com/

# 指定并发数和请求数
ab -n 100000 -c 1000 http://example.com/

# 设置超时时间
ab -n 10000 -c 100 -s 30 http://example.com/

# 输出结果
# Requests per second: 吞吐量
# Time per request: 平均响应时间
# Failed requests: 失败请求数
```

### wrk

```bash
# 基本测试
wrk -t4 -c100 -d30s http://example.com/

# 参数说明
# -t: 线程数
# -c: 连接数
# -d: 测试时间
# -s: 脚本文件

# 输出结果
# Requests/sec: 吞吐量
# Avg: 平均响应时间
# Max: 最大响应时间
```

### curl

```bash
# 测试响应时间
curl -w "@curl-format.txt" -o /dev/null -s http://example.com/

# 测试缓存
curl -I http://example.com/image.jpg

# 测试压缩
curl -H "Accept-Encoding: gzip" -I http://example.com/
```

---

## 🎯 调优检查清单

### 安装后检查

- [ ] 检查worker进程数
- [ ] 检查worker连接数
- [ ] 检查系统文件描述符限制
- [ ] 检查网络参数配置

### 性能优化检查

- [ ] 启用sendfile
- [ ] 启用gzip压缩
- [ ] 配置缓存
- [ ] 优化缓冲区
- [ ] 配置连接复用

### 安全加固检查

- [ ] 隐藏Nginx版本
- [ ] 配置SSL/TLS
- [ ] 启用限流保护
- [ ] 配置访问控制
- [ ] 启用日志记录

### 监控告警检查

- [ ] 配置性能监控
- [ ] 设置告警规则
- [ ] 配置日志收集
- [ ] 设置健康检查
- [ ] 配置备份策略

---

## 📚 参考资源

### 官方文档
- Nginx官方文档: http://nginx.org/en/docs/
- Nginx模块文档: http://nginx.org/en/docs/modules.html

### 性能优化
- Nginx性能优化: http://nginx.org/en/docs/http/ngx_http_core_module.html
- 缓存优化: http://nginx.org/en/docs/http/ngx_http_proxy_module.html

### 安全加固
- SSL/TLS配置: http://nginx.org/en/docs/http/ngx_http_ssl_module.html
- 访问控制: http://nginx.org/en/docs/http/ngx_http_access_module.html

---

## 🚀 快速调优步骤

### 第1步：诊断（5分钟）
```bash
# 查看当前性能
top
free -h
netstat -an | grep ESTABLISHED | wc -l
```

### 第2步：分析（10分钟）
```bash
# 查看Nginx配置
nginx -T

# 查看日志
tail -100 /var/log/nginx/access.log
tail -50 /var/log/nginx/error.log
```

### 第3步：调优（15分钟）
```bash
# 修改配置
sudo nano /etc/nginx/nginx.conf

# 检查语法
sudo nginx -t

# 重新加载
sudo systemctl reload nginx
```

### 第4步：验证（10分钟）
```bash
# 压力测试
ab -n 10000 -c 100 http://example.com/

# 监控性能
top
```

---

**创建时间**: 2025年10月
**版本**: 1.0
**状态**: 完成

---

**祝你调优顺利！⚡**

