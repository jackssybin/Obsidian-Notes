# Nginx 实战练习项目

## 项目1：搭建个人博客网站（初级）

### 目标
- 学习基本的Nginx配置
- 理解虚拟主机概念
- 掌握静态文件服务

### 任务步骤

1. **安装Nginx**
   ```bash
   sudo apt install nginx
   sudo systemctl start nginx
   ```

2. **创建网站目录**
   ```bash
   sudo mkdir -p /var/www/myblog
   sudo chown -R $USER:$USER /var/www/myblog
   ```

3. **创建HTML文件**
   ```bash
   cat > /var/www/myblog/index.html << 'EOF'
   <!DOCTYPE html>
   <html>
   <head>
       <title>My Blog</title>
   </head>
   <body>
       <h1>Welcome to My Blog</h1>
       <p>This is my personal blog powered by Nginx.</p>
   </body>
   </html>
   EOF
   ```

4. **配置Nginx**
   ```nginx
   server {
       listen 80;
       server_name myblog.local;
       
       root /var/www/myblog;
       index index.html;
       
       location / {
           try_files $uri $uri/ =404;
       }
   }
   ```

5. **测试**
   ```bash
   nginx -t
   sudo systemctl reload nginx
   curl http://localhost/
   ```

### 学习要点
- [ ] 理解server块配置
- [ ] 理解root和index指令
- [ ] 理解location块
- [ ] 掌握基本的Nginx命令

---

## 项目2：配置反向代理（中级）

### 目标
- 学习反向代理配置
- 理解upstream块
- 掌握代理头设置

### 任务步骤

1. **启动后端服务**
   ```bash
   # 使用Python启动简单HTTP服务
   cd /tmp
   mkdir -p backend1 backend2
   
   # 后端1
   cd backend1
   echo "Backend 1" > index.html
   python3 -m http.server 8001 &
   
   # 后端2
   cd ../backend2
   echo "Backend 2" > index.html
   python3 -m http.server 8002 &
   ```

2. **配置Nginx反向代理**
   ```nginx
   upstream backend {
       server 127.0.0.1:8001;
       server 127.0.0.1:8002;
   }
   
   server {
       listen 80;
       server_name proxy.local;
       
       location / {
           proxy_pass http://backend;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
       }
   }
   ```

3. **测试负载均衡**
   ```bash
   for i in {1..10}; do curl http://localhost/; done
   # 应该看到交替出现 "Backend 1" 和 "Backend 2"
   ```

### 学习要点
- [ ] 理解upstream块
- [ ] 理解proxy_pass指令
- [ ] 理解代理头的作用
- [ ] 理解负载均衡的轮询机制

---

## 项目3：配置HTTPS和重定向（中级）

### 目标
- 学习HTTPS配置
- 理解HTTP到HTTPS的重定向
- 掌握SSL证书配置

### 任务步骤

1. **生成自签名证书（测试用）**
   ```bash
   sudo mkdir -p /etc/nginx/ssl
   sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
       -keyout /etc/nginx/ssl/nginx.key \
       -out /etc/nginx/ssl/nginx.crt
   ```

2. **配置HTTPS**
   ```nginx
   # HTTP重定向到HTTPS
   server {
       listen 80;
       server_name example.local;
       return 301 https://$server_name$request_uri;
   }
   
   # HTTPS服务
   server {
       listen 443 ssl http2;
       server_name example.local;
       
       ssl_certificate /etc/nginx/ssl/nginx.crt;
       ssl_certificate_key /etc/nginx/ssl/nginx.key;
       
       ssl_protocols TLSv1.2 TLSv1.3;
       ssl_ciphers HIGH:!aNULL:!MD5;
       
       root /var/www/html;
       index index.html;
       
       location / {
           try_files $uri $uri/ =404;
       }
   }
   ```

3. **测试**
   ```bash
   curl -k https://localhost/
   curl -L http://localhost/  # 测试重定向
   ```

### 学习要点
- [ ] 理解SSL证书配置
- [ ] 理解HTTP到HTTPS的重定向
- [ ] 理解SSL协议和密码套件
- [ ] 掌握HSTS头的作用

---

## 项目4：URL重写和条件判断（中级）

### 目标
- 学习rewrite规则
- 理解条件判断
- 掌握正则表达式应用

### 任务步骤

1. **创建测试文件**
   ```bash
   mkdir -p /var/www/rewrite
   echo "New Page" > /var/www/rewrite/new-page.html
   echo "Article 1" > /var/www/rewrite/article-1.html
   ```

2. **配置重写规则**
   ```nginx
   server {
       listen 80;
       server_name rewrite.local;
       
       root /var/www/rewrite;
       
       # 重写规则
       rewrite ^/old-page$ /new-page.html permanent;
       rewrite ^/article/(\d+)$ /article-$1.html last;
       
       # 条件判断
       if ($request_method = POST) {
           return 405;
       }
       
       if ($http_user_agent ~* bot) {
           return 403;
       }
       
       location / {
           try_files $uri $uri/ =404;
       }
   }
   ```

3. **测试**
   ```bash
   curl -L http://localhost/old-page
   curl http://localhost/article/1
   curl -X POST http://localhost/  # 应该返回405
   ```

### 学习要点
- [ ] 理解rewrite指令
- [ ] 理解正则表达式
- [ ] 理解if条件判断
- [ ] 理解permanent和last标志

---

## 项目5：缓存和性能优化（高级）

### 目标
- 学习缓存配置
- 理解Gzip压缩
- 掌握性能优化技巧

### 任务步骤

1. **配置缓存**
   ```nginx
   proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m 
                    max_size=1g inactive=60m use_temp_path=off;
   
   server {
       listen 80;
       server_name cache.local;
       
       # 静态文件缓存
       location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
           expires 30d;
           add_header Cache-Control "public, immutable";
       }
       
       # 代理缓存
       location /api {
           proxy_pass http://backend;
           proxy_cache my_cache;
           proxy_cache_valid 200 10m;
           add_header X-Cache-Status $upstream_cache_status;
       }
   }
   ```

2. **启用Gzip压缩**
   ```nginx
   http {
       gzip on;
       gzip_vary on;
       gzip_comp_level 6;
       gzip_types text/plain text/css application/json application/javascript;
   }
   ```

3. **性能测试**
   ```bash
   # 使用ab进行压力测试
   ab -n 1000 -c 100 http://localhost/
   
   # 使用wrk进行性能测试
   wrk -t4 -c100 -d30s http://localhost/
   ```

### 学习要点
- [ ] 理解浏览器缓存
- [ ] 理解代理缓存
- [ ] 理解Gzip压缩
- [ ] 掌握性能测试方法

---

## 项目6：负载均衡和高可用（高级）

### 目标
- 学习高级负载均衡配置
- 理解会话保持
- 掌握健康检查

### 任务步骤

1. **配置加权负载均衡**
   ```nginx
   upstream backend {
       server 127.0.0.1:8001 weight=5;
       server 127.0.0.1:8002 weight=3;
       server 127.0.0.1:8003 weight=2;
   }
   
   server {
       listen 80;
       server_name lb.local;
       
       location / {
           proxy_pass http://backend;
       }
   }
   ```

2. **配置会话保持（IP哈希）**
   ```nginx
   upstream backend {
       ip_hash;
       server 127.0.0.1:8001;
       server 127.0.0.1:8002;
   }
   ```

3. **配置备用服务器**
   ```nginx
   upstream backend {
       server 127.0.0.1:8001;
       server 127.0.0.1:8002;
       server 127.0.0.1:8003 backup;
   }
   ```

### 学习要点
- [ ] 理解加权轮询
- [ ] 理解IP哈希
- [ ] 理解备用服务器
- [ ] 理解最少连接算法

---

## 项目7：安全加固（高级）

### 目标
- 学习访问控制
- 理解安全头配置
- 掌握DDoS防护

### 任务步骤

1. **配置访问控制**
   ```nginx
   server {
       listen 80;
       server_name secure.local;
       
       # IP白名单
       location /admin {
           allow 192.168.1.0/24;
           deny all;
       }
       
       # 限流
       limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;
       
       location /api {
           limit_req zone=api_limit burst=20 nodelay;
       }
   }
   ```

2. **配置安全头**
   ```nginx
   server {
       listen 443 ssl http2;
       server_name secure.local;
       
       add_header X-Frame-Options "SAMEORIGIN" always;
       add_header X-Content-Type-Options "nosniff" always;
       add_header X-XSS-Protection "1; mode=block" always;
       add_header Referrer-Policy "no-referrer-when-downgrade" always;
       
       server_tokens off;
   }
   ```

### 学习要点
- [ ] 理解IP白名单
- [ ] 理解限流配置
- [ ] 理解安全头的作用
- [ ] 理解隐藏版本信息的重要性

---

## 学习检查清单

完成以上项目后，检查以下内容：

- [ ] 能独立安装和配置Nginx
- [ ] 能配置虚拟主机
- [ ] 能配置反向代理
- [ ] 能配置负载均衡
- [ ] 能配置HTTPS
- [ ] 能编写rewrite规则
- [ ] 能配置缓存
- [ ] 能进行性能优化
- [ ] 能配置安全策略
- [ ] 能进行故障排查

---

## 进阶学习

完成以上项目后，可以继续学习：

1. **Nginx模块开发**
   - 学习Nginx模块开发框架
   - 开发自定义模块

2. **Nginx源码分析**
   - 理解事件驱动模型
   - 理解连接处理流程
   - 理解请求处理流程

3. **Nginx集群部署**
   - 使用Keepalived实现高可用
   - 使用Consul进行服务发现
   - 使用Kubernetes部署Nginx

4. **Nginx监控和告警**
   - 集成Prometheus
   - 配置Grafana仪表板
   - 设置告警规则

祝你学习顺利！

