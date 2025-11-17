# 第4周：核心概念 - HTTPS、URL重写与压缩

## 📅 周学习目标

本周重点是学习HTTPS配置、URL重写规则和Gzip压缩，为实战应用阶段做准备。

### 学习成果
- ✅ 理解HTTPS和SSL原理
- ✅ 能够配置SSL证书
- ✅ 能够编写复杂的rewrite规则
- ✅ 能够配置Gzip压缩
- ✅ 理解性能与安全的平衡

---

## 📚 每日学习计划

### 周一-二：HTTPS和SSL（3小时）

**学习内容**
- [ ] HTTPS原理
- [ ] SSL证书配置
- [ ] HTTP到HTTPS重定向
- [ ] SSL协议和密码套件
- [ ] HSTS头

**HTTPS基础配置**
```nginx
server {
    listen 443 ssl http2;
    server_name example.com;

    # SSL证书
    ssl_certificate /etc/nginx/ssl/example.com.crt;
    ssl_certificate_key /etc/nginx/ssl/example.com.key;

    # SSL协议版本
    ssl_protocols TLSv1.2 TLSv1.3;

    # 密码套件
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;

    # 会话缓存
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;

    location / {
        root /var/www/html;
    }
}

# HTTP到HTTPS重定向
server {
    listen 80;
    server_name example.com;
    return 301 https://$server_name$request_uri;
}
```

**HSTS头**
```nginx
server {
    listen 443 ssl http2;
    server_name example.com;

    # HSTS头
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

    # 其他安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
}
```

**实践任务**
- [ ] 生成自签名证书
- [ ] 配置HTTPS
- [ ] 测试HTTP到HTTPS重定向
- [ ] 验证SSL配置

---

### 周三-四：URL重写（2.5小时）

**学习内容**
- [ ] Rewrite规则编写
- [ ] 正则表达式
- [ ] Rewrite标志
- [ ] If条件判断

**Rewrite规则示例**
```nginx
# 基本重写
rewrite ^/old/(.*) /new/$1 permanent;

# 带查询参数
rewrite ^/user/(\d+)$ /profile?id=$1 last;

# 条件重写
if ($request_method = POST) {
    rewrite ^(.*)$ /api$1 break;
}

# 文件不存在时重写
if (!-f $request_filename) {
    rewrite ^(.*)$ /index.html break;
}

# 目录不存在时重写
if (!-d $request_filename) {
    rewrite ^(.*)$ /index.html break;
}
```

**Rewrite标志**
- `last` - 停止处理当前rewrite规则，继续处理其他规则
- `break` - 停止处理当前rewrite规则，不再处理其他规则
- `redirect` - 返回302临时重定向
- `permanent` - 返回301永久重定向

**实践任务**
- [ ] 编写各种rewrite规则
- [ ] 测试正则表达式
- [ ] 理解rewrite标志的区别

---

### 周五：Gzip压缩（1小时）

**学习内容**
- [ ] Gzip配置
- [ ] 压缩级别
- [ ] 压缩类型选择
- [ ] Brotli压缩

**Gzip配置**
```nginx
http {
    # 启用Gzip
    gzip on;

    # Gzip版本
    gzip_vary on;

    # 代理请求也压缩
    gzip_proxied any;

    # 压缩级别（1-9，默认6）
    gzip_comp_level 6;

    # 最小压缩大小
    gzip_min_length 1000;

    # 压缩类型
    gzip_types text/plain text/css text/xml text/javascript
               application/json application/javascript application/xml+rss
               application/rss+xml font/truetype font/opentype
               application/vnd.ms-fontobject image/svg+xml;

    # 禁用对某些浏览器的压缩
    gzip_disable "msie6";
}
```

**Brotli压缩**
```nginx
# 需要编译Brotli模块
brotli on;
brotli_comp_level 6;
brotli_types text/plain text/css text/xml text/javascript
             application/json application/javascript application/xml+rss
             application/rss+xml font/truetype font/opentype
             application/vnd.ms-fontobject image/svg+xml;
```

**实践任务**
- [ ] 配置Gzip压缩
- [ ] 测试压缩效果
- [ ] 调整压缩级别

---

## 🎯 周末复习与实践

### 周六-日：实践项目（3小时）

**项目3和4：HTTPS配置与URL重写**

任务：
1. 配置HTTPS
2. 配置HTTP到HTTPS重定向
3. 编写URL重写规则
4. 配置Gzip压缩

配置示例：
```nginx
# HTTP到HTTPS重定向
server {
    listen 80;
    server_name example.com;
    return 301 https://$server_name$request_uri;
}

# HTTPS服务器
server {
    listen 443 ssl http2;
    server_name example.com;

    ssl_certificate /etc/nginx/ssl/example.com.crt;
    ssl_certificate_key /etc/nginx/ssl/example.com.key;
    ssl_protocols TLSv1.2 TLSv1.3;

    # HSTS头
    add_header Strict-Transport-Security "max-age=31536000" always;

    # Gzip压缩
    gzip on;
    gzip_types text/plain text/css application/javascript;

    # URL重写
    location / {
        if (!-f $request_filename) {
            rewrite ^(.*)$ /index.html break;
        }
        root /var/www/html;
    }
}
```

**检查清单**
- [ ] HTTPS配置正确
- [ ] HTTP重定向到HTTPS
- [ ] URL重写规则生效
- [ ] Gzip压缩生效

---

## 📝 学习笔记模板

### HTTPS配置
- SSL证书路径
- SSL协议版本
- 密码套件
- 会话缓存

### URL重写
- Rewrite规则
- 正则表达式
- Rewrite标志
- If条件

### Gzip压缩
- 压缩级别
- 压缩类型
- 最小大小
- 浏览器兼容性

---

## 🔗 参考资源

- SSL模块: http://nginx.org/en/docs/http/ngx_http_ssl_module.html
- Rewrite模块: http://nginx.org/en/docs/http/ngx_http_rewrite_module.html
- Gzip模块: http://nginx.org/en/docs/http/ngx_http_gzip_module.html

---

## ✅ 周学习完成检查

- [ ] 理解HTTPS原理
- [ ] 能配置SSL证书
- [ ] 能编写rewrite规则
- [ ] 能配置Gzip压缩
- [ ] 完成项目3和4
- [ ] 整理学习笔记

**下一周预告**: 学习缓存策略、连接优化、监控和调试

---

**创建时间**: 2025年10月
**难度等级**: ⭐⭐ 中级
**预计时间**: 15-20小时

