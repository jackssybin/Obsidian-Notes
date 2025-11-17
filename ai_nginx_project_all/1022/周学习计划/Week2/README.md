# 第2周：Nginx基础入门 - 第二部分

## 📅 周学习目标

本周重点是深入学习Location块、常用指令、日志配置和性能基础，为后续的反向代理学习打下基础。

### 学习成果
- ✅ 掌握Location块的匹配规则和优先级
- ✅ 理解常用指令（error_page、rewrite、return、if）
- ✅ 能够配置自定义日志格式
- ✅ 理解基本的性能优化参数
- ✅ 能够配置简单的反向代理

---

## 📚 每日学习计划

### 周一：Location块详解（1.5小时）

**学习内容**
- [ ] Location匹配规则
- [ ] 匹配优先级
- [ ] 正则表达式基础
- [ ] Location的作用域

**Location匹配规则**

1. **精确匹配** `=`
```nginx
location = /exact {
    # 只匹配 /exact
}
```

2. **前缀匹配** `^~`
```nginx
location ^~ /prefix {
    # 匹配 /prefix、/prefix/path 等
}
```

3. **正则匹配** `~` (区分大小写)
```nginx
location ~ \.php$ {
    # 匹配 .php 结尾的文件
}
```

4. **正则匹配** `~*` (不区分大小写)
```nginx
location ~* \.(jpg|png|gif)$ {
    # 匹配图片文件
}
```

5. **通用匹配** `/`
```nginx
location / {
    # 匹配所有请求
}
```

**匹配优先级**
1. 精确匹配 `=` (优先级最高)
2. 前缀匹配 `^~`
3. 正则匹配 `~` 和 `~*` (按出现顺序)
4. 通用匹配 `/` (优先级最低)

**实践任务**
- [ ] 编写各种location规则
- [ ] 测试匹配优先级
- [ ] 理解正则表达式

---

### 周二：常用指令详解（1.5小时）

**学习内容**
- [ ] error_page指令
- [ ] rewrite指令基础
- [ ] return指令
- [ ] if条件判断

**error_page指令**
```nginx
# 自定义错误页面
error_page 404 /404.html;
error_page 500 502 503 504 /50x.html;

# 错误页面重定向
error_page 404 =200 /index.html;

# 错误页面转发到后端
error_page 404 @fallback;
location @fallback {
    proxy_pass http://backend;
}
```

**rewrite指令**
```nginx
# 基本语法
rewrite regex replacement [flag];

# 示例
rewrite ^/old/(.*) /new/$1 permanent;
rewrite ^/user/(\d+)$ /profile?id=$1 last;
```

**return指令**
```nginx
# 返回状态码
return 404;

# 返回状态码和文本
return 200 "OK";

# 返回重定向
return 301 http://example.com;
```

**if条件判断**
```nginx
# 判断文件是否存在
if (!-f $request_filename) {
    rewrite ^(.*)$ /index.html break;
}

# 判断目录是否存在
if (!-d $request_filename) {
    rewrite ^(.*)$ /index.html break;
}

# 判断变量
if ($request_method = POST) {
    return 405;
}
```

**实践任务**
- [ ] 配置错误页面
- [ ] 编写rewrite规则
- [ ] 使用return指令
- [ ] 使用if条件判断

---

### 周三：日志配置（1小时）

**学习内容**
- [ ] access_log和error_log
- [ ] 日志格式自定义
- [ ] 日志变量
- [ ] 日志轮转

**日志指令**
```nginx
# 访问日志
access_log /var/log/nginx/access.log main;

# 错误日志
error_log /var/log/nginx/error.log warn;

# 关闭日志
access_log off;
```

**日志格式**
```nginx
log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                '$status $body_bytes_sent "$http_referer" '
                '"$http_user_agent" "$http_x_forwarded_for"';

log_format detailed '$remote_addr - $remote_user [$time_local] '
                    '"$request" $status $body_bytes_sent '
                    'rt=$request_time uct="$upstream_connect_time" '
                    'uht="$upstream_header_time" urt="$upstream_response_time"';
```

**常用日志变量**
- `$remote_addr` - 客户端IP
- `$remote_user` - 认证用户
- `$time_local` - 本地时间
- `$request` - 请求行
- `$status` - 状态码
- `$body_bytes_sent` - 发送字节数
- `$http_referer` - 来源页面
- `$http_user_agent` - 用户代理
- `$request_time` - 请求处理时间

**实践任务**
- [ ] 配置自定义日志格式
- [ ] 分析日志文件
- [ ] 配置日志轮转

---

### 周四：性能基础（1小时）

**学习内容**
- [ ] worker_processes配置
- [ ] worker_connections配置
- [ ] keepalive_timeout
- [ ] sendfile和tcp_nopush

**性能参数**
```nginx
# 工作进程数（通常等于CPU核心数）
worker_processes auto;

# 每个进程的最大连接数
events {
    worker_connections 2048;
}

# 长连接超时时间
keepalive_timeout 65;

# 启用sendfile
sendfile on;

# 启用tcp_nopush
tcp_nopush on;

# 禁用tcp_nodelay（与tcp_nopush配合）
tcp_nodelay off;
```

**性能优化建议**
- worker_processes = CPU核心数
- worker_connections = 根据内存和并发需求调整
- keepalive_timeout = 根据业务需求调整
- sendfile = 启用（提高文件传输效率）
- tcp_nopush = 启用（减少网络包数量）

**实践任务**
- [ ] 查看CPU核心数
- [ ] 调整性能参数
- [ ] 进行性能测试

---

### 周五：反向代理基础（1.5小时）

**学习内容**
- [ ] proxy_pass指令
- [ ] proxy_set_header
- [ ] 代理头的作用
- [ ] 超时设置

**反向代理配置**
```nginx
server {
    listen 80;
    server_name example.com;

    location / {
        # 代理到后端服务器
        proxy_pass http://backend;

        # 设置代理头
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
}
```

**常用代理头**
- `Host` - 原始请求的Host
- `X-Real-IP` - 客户端真实IP
- `X-Forwarded-For` - 客户端IP链
- `X-Forwarded-Proto` - 原始协议（http/https）
- `X-Forwarded-Host` - 原始Host

**实践任务**
- [ ] 配置简单的反向代理
- [ ] 设置代理头
- [ ] 测试代理功能

---

## 🎯 周末复习与实践

### 周六-日：复习和项目2准备（2-3小时）

**复习内容**
- [ ] 复习Location块匹配规则
- [ ] 复习常用指令
- [ ] 复习日志配置
- [ ] 复习性能参数

**项目2准备：配置反向代理**

任务：
1. 配置后端服务器
2. 配置Nginx反向代理
3. 设置代理头
4. 测试代理功能

配置示例：
```nginx
upstream backend {
    server 127.0.0.1:8001;
    server 127.0.0.1:8002;
}

server {
    listen 80;
    server_name example.com;

    location / {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

**检查清单**
- [ ] 理解Location块匹配规则
- [ ] 能编写常用指令
- [ ] 能配置自定义日志
- [ ] 能调整性能参数
- [ ] 能配置反向代理

---

## 📝 学习笔记模板

### Location匹配规则
- 精确匹配 `=`
- 前缀匹配 `^~`
- 正则匹配 `~` 和 `~*`
- 通用匹配 `/`

### 常用指令
- error_page
- rewrite
- return
- if

### 日志配置
- access_log
- error_log
- log_format

### 性能参数
- worker_processes
- worker_connections
- keepalive_timeout
- sendfile

---

## 🔗 参考资源

- Nginx官方文档: http://nginx.org/en/docs/
- Location匹配规则: http://nginx.org/en/docs/http/ngx_http_core_module.html#location
- 正则表达式教程: https://regex101.com/

---

## ✅ 周学习完成检查

- [ ] 理解Location块匹配规则
- [ ] 掌握常用指令
- [ ] 能配置自定义日志
- [ ] 理解性能参数
- [ ] 能配置反向代理
- [ ] 完成项目2准备
- [ ] 整理学习笔记

**下一周预告**: 学习负载均衡、反向代理进阶、WebSocket支持

---

**创建时间**: 2025年10月
**难度等级**: ⭐ 初级
**预计时间**: 10-15小时

