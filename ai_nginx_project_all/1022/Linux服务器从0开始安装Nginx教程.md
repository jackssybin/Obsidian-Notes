# 🐧 Linux服务器从0开始安装Nginx完整教程

## 📚 教程概述

本教程将指导你在Linux服务器上从零开始安装和配置Nginx。适用于Ubuntu、CentOS、Debian等主流Linux发行版。

---

## 🎯 学习目标

完成本教程后，你将能够：
- ✅ 在Linux服务器上安装Nginx
- ✅ 启动和管理Nginx服务
- ✅ 配置基本的虚拟主机
- ✅ 验证Nginx是否正常运行
- ✅ 理解Nginx的目录结构

---

## 📋 前置要求

### 系统要求
- **操作系统**: Linux (Ubuntu 20.04/CentOS 7+/Debian 10+)
- **权限**: 需要root或sudo权限
- **网络**: 需要互联网连接
- **磁盘**: 最少1GB可用空间

### 基础知识
- 基本的Linux命令行操作
- 理解文件系统和权限
- 了解网络基础知识

---

## 🚀 安装步骤

### 第1步：更新系统包

#### Ubuntu/Debian系统
```bash
# 更新包列表
sudo apt update

# 升级已安装的包
sudo apt upgrade -y
```

#### CentOS/RHEL系统
```bash
# 更新包列表
sudo yum update -y

# 或使用dnf（CentOS 8+）
sudo dnf update -y
```

---

### 第2步：安装Nginx

#### 方法1：使用包管理器安装（推荐新手）

**Ubuntu/Debian系统**:
```bash
# 安装Nginx
sudo apt install nginx -y

# 验证安装
nginx -v
```

**CentOS/RHEL系统**:
```bash
# 安装Nginx
sudo yum install nginx -y

# 或使用dnf（CentOS 8+）
sudo dnf install nginx -y

# 验证安装
nginx -v
```

#### 方法2：从源码编译安装（高级用户）

```bash
# 1. 安装依赖
sudo apt install build-essential libpcre3 libpcre3-dev zlib1g zlib1g-dev libssl-dev libgd-dev libgeoip-dev -y

# 2. 下载Nginx源码
cd /tmp
wget http://nginx.org/download/nginx-1.24.0.tar.gz
tar -xzf nginx-1.24.0.tar.gz
cd nginx-1.24.0

# 3. 配置编译选项
./configure \
  --prefix=/etc/nginx \
  --sbin-path=/usr/sbin/nginx \
  --modules-path=/usr/lib64/nginx/modules \
  --conf-path=/etc/nginx/nginx.conf \
  --error-log-path=/var/log/nginx/error.log \
  --http-log-path=/var/log/nginx/access.log \
  --pid-path=/var/run/nginx.pid \
  --lock-path=/var/run/nginx.lock \
  --with-http_ssl_module \
  --with-http_v2_module \
  --with-http_gzip_static_module \
  --with-http_realip_module

# 4. 编译和安装
make
sudo make install

# 5. 验证安装
/usr/sbin/nginx -v
```

---

### 第3步：启动Nginx服务

#### 启动Nginx
```bash
# 方法1：使用systemctl（推荐）
sudo systemctl start nginx

# 方法2：直接运行
sudo nginx

# 方法3：使用service命令
sudo service nginx start
```

#### 验证Nginx是否运行
```bash
# 查看Nginx进程
ps aux | grep nginx

# 查看监听的端口
sudo netstat -tlnp | grep nginx

# 或使用ss命令
sudo ss -tlnp | grep nginx
```

#### 测试Nginx
```bash
# 使用curl测试
curl http://localhost

# 或在浏览器中访问
# http://your_server_ip
```

---

### 第4步：配置开机自启

#### Ubuntu/Debian系统
```bash
# 启用开机自启
sudo systemctl enable nginx

# 验证是否启用
sudo systemctl is-enabled nginx
```

#### CentOS/RHEL系统
```bash
# 启用开机自启
sudo systemctl enable nginx

# 验证是否启用
sudo systemctl is-enabled nginx
```

---

## 📁 Nginx目录结构

### 主要目录位置

```
/etc/nginx/                    # Nginx配置目录
├── nginx.conf                 # 主配置文件
├── conf.d/                    # 额外配置目录
│   └── default.conf           # 默认虚拟主机配置
├── sites-available/           # 可用的虚拟主机配置
├── sites-enabled/             # 启用的虚拟主机配置
└── snippets/                  # 配置片段

/var/www/                      # 网站根目录
├── html/                      # 默认网站文件
└── your_site/                 # 你的网站文件

/var/log/nginx/                # 日志目录
├── access.log                 # 访问日志
└── error.log                  # 错误日志

/var/run/nginx.pid             # Nginx进程ID文件
```

---

## ⚙️ 基本配置

### 第1步：编辑主配置文件

```bash
# 打开主配置文件
sudo nano /etc/nginx/nginx.conf

# 或使用vi编辑器
sudo vi /etc/nginx/nginx.conf
```

### 第2步：创建虚拟主机配置

```bash
# 创建虚拟主机配置文件
sudo nano /etc/nginx/sites-available/example.com

# 添加以下内容
server {
    listen 80;
    server_name example.com www.example.com;
    
    root /var/www/example.com;
    index index.html index.htm;
    
    location / {
        try_files $uri $uri/ =404;
    }
    
    error_page 404 /404.html;
    error_page 500 502 503 504 /50x.html;
}
```

### 第3步：启用虚拟主机

```bash
# 创建符号链接
sudo ln -s /etc/nginx/sites-available/example.com /etc/nginx/sites-enabled/

# 或直接在conf.d目录中创建配置
sudo cp /etc/nginx/sites-available/example.com /etc/nginx/conf.d/example.com.conf
```

### 第4步：创建网站目录

```bash
# 创建网站目录
sudo mkdir -p /var/www/example.com

# 创建测试页面
sudo nano /var/www/example.com/index.html

# 添加以下内容
<!DOCTYPE html>
<html>
<head>
    <title>Welcome to example.com</title>
</head>
<body>
    <h1>Welcome to example.com!</h1>
    <p>Nginx is working correctly.</p>
</body>
</html>

# 设置权限
sudo chown -R www-data:www-data /var/www/example.com
sudo chmod -R 755 /var/www/example.com
```

---

## ✅ 验证和测试

### 第1步：检查配置语法

```bash
# 检查配置文件是否有语法错误
sudo nginx -t

# 输出应该是：
# nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
# nginx: configuration file /etc/nginx/nginx.conf test is successful
```

### 第2步：重新加载配置

```bash
# 重新加载配置（不中断服务）
sudo systemctl reload nginx

# 或使用nginx命令
sudo nginx -s reload
```

### 第3步：测试访问

```bash
# 使用curl测试
curl http://localhost

# 测试虚拟主机
curl -H "Host: example.com" http://localhost

# 查看响应头
curl -i http://localhost
```

### 第4步：查看日志

```bash
# 查看访问日志
sudo tail -f /var/log/nginx/access.log

# 查看错误日志
sudo tail -f /var/log/nginx/error.log

# 查看最后100行
sudo tail -100 /var/log/nginx/access.log
```

---

## 🔧 常用命令

### Nginx服务管理

```bash
# 启动Nginx
sudo systemctl start nginx

# 停止Nginx
sudo systemctl stop nginx

# 重启Nginx
sudo systemctl restart nginx

# 重新加载配置
sudo systemctl reload nginx

# 查看Nginx状态
sudo systemctl status nginx

# 启用开机自启
sudo systemctl enable nginx

# 禁用开机自启
sudo systemctl disable nginx
```

### Nginx进程管理

```bash
# 查看Nginx进程
ps aux | grep nginx

# 查看Nginx监听的端口
sudo netstat -tlnp | grep nginx

# 查看Nginx配置文件位置
nginx -T

# 查看Nginx版本和编译选项
nginx -V
```

---

## 🐛 故障排查

### 问题1：Nginx无法启动

```bash
# 检查配置文件
sudo nginx -t

# 查看错误日志
sudo tail -50 /var/log/nginx/error.log

# 检查端口是否被占用
sudo netstat -tlnp | grep :80

# 检查权限
ls -la /var/log/nginx/
ls -la /var/run/
```

### 问题2：无法访问网站

```bash
# 检查Nginx是否运行
sudo systemctl status nginx

# 检查防火墙
sudo ufw status
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# 检查网站文件权限
ls -la /var/www/example.com/

# 检查Nginx配置
sudo nginx -T
```

### 问题3：权限问题

```bash
# 检查Nginx用户
ps aux | grep nginx

# 修改文件权限
sudo chown -R www-data:www-data /var/www/example.com
sudo chmod -R 755 /var/www/example.com

# 修改日志目录权限
sudo chown -R www-data:www-data /var/log/nginx
```

---

## 📊 性能优化建议

### 基本优化配置

```nginx
# 编辑 /etc/nginx/nginx.conf

http {
    # 启用gzip压缩
    gzip on;
    gzip_types text/plain text/css text/javascript application/json;
    gzip_min_length 1000;
    
    # 启用sendfile
    sendfile on;
    tcp_nopush on;
    tcp_nodelay off;
    
    # 连接超时
    keepalive_timeout 65;
    
    # 客户端请求体大小
    client_max_body_size 20M;
    
    # 缓冲区大小
    client_body_buffer_size 128k;
    proxy_buffers 8 4k;
}
```

---

## 🔒 安全建议

### 基本安全配置

```bash
# 1. 隐藏Nginx版本
sudo nano /etc/nginx/nginx.conf
# 添加：server_tokens off;

# 2. 配置防火墙
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable

# 3. 定期更新
sudo apt update && sudo apt upgrade -y

# 4. 配置SSL/TLS
# 使用Let's Encrypt获取免费证书
sudo apt install certbot python3-certbot-nginx -y
sudo certbot certonly --nginx -d example.com
```

---

## 📝 完整示例配置

### 完整的虚拟主机配置

```nginx
server {
    listen 80;
    listen [::]:80;
    
    server_name example.com www.example.com;
    
    # 重定向到HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    listen [::]:443 ssl http2;
    
    server_name example.com www.example.com;
    
    # SSL证书
    ssl_certificate /etc/letsencrypt/live/example.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/example.com/privkey.pem;
    
    # 网站根目录
    root /var/www/example.com;
    index index.html index.htm;
    
    # 日志
    access_log /var/log/nginx/example.com.access.log;
    error_log /var/log/nginx/example.com.error.log;
    
    # 安全头
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    
    # 位置块
    location / {
        try_files $uri $uri/ =404;
    }
    
    # 静态文件缓存
    location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

---

## 🎉 总结

恭喜！你已经成功在Linux服务器上安装和配置了Nginx。现在你可以：
- ✅ 启动和管理Nginx服务
- ✅ 配置虚拟主机
- ✅ 处理基本的故障排查
- ✅ 进行基本的性能优化

---

## 📚 后续学习

完成本教程后，建议继续学习：
1. 📖 打开 `开始学习Nginx.md` 了解完整的学习路线
2. 📖 打开 `周学习计划/Week1/README.md` 开始系统学习
3. 📖 查看 `Nginx常见问题与解答.md` 解决常见问题

---

## 📞 获取帮助

### 常见问题
- 查看 `Nginx常见问题与解答.md`
- 查看 `Nginx快速参考.md`

### 官方资源
- Nginx官方文档: http://nginx.org/en/docs/
- Nginx官方论坛: https://forum.nginx.org/

### 中文资源
- Nginx中文社区: https://www.nginx.cn/
- 掘金Nginx专题: https://juejin.cn/

---

**创建时间**: 2025年10月
**版本**: 1.0
**状态**: 完成

---

**祝你安装顺利！🚀**

