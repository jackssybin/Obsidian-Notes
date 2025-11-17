# 第1周：Nginx基础入门 - 第一部分

## 📅 周学习目标

本周重点是建立Nginx的基础认知，了解Nginx的核心概念和基本操作。

### 学习成果
- ✅ 理解什么是Nginx及其应用场景
- ✅ 掌握Nginx的基本安装和操作
- ✅ 理解Nginx的配置文件结构
- ✅ 能够配置基本的虚拟主机
- ✅ 能够托管静态文件

---

## 📚 每日学习计划

### 周一：Nginx基础认知（1小时）

**学习内容**
- [ ] 什么是Nginx
- [ ] Nginx的应用场景
- [ ] Nginx vs Apache对比
- [ ] Nginx的架构特点

**关键概念**
- **Nginx定义**: 高性能的HTTP和反向代理服务器
- **主要特点**: 
  - 事件驱动、异步非阻塞架构
  - 高并发处理能力
  - 低内存占用
  - 高可靠性

**应用场景**
1. 静态文件服务
2. 反向代理
3. 负载均衡
4. API网关
5. 缓存服务

**学习资源**
- Nginx官方文档: http://nginx.org/en/docs/
- 推荐视频: Nginx入门基础

**实践任务**
- [ ] 阅读Nginx官方介绍
- [ ] 了解Nginx的基本概念
- [ ] 记录学习笔记

---

### 周二：安装与基本操作（1.5小时）

**学习内容**
- [ ] Linux上安装Nginx
- [ ] 基本命令（start/stop/reload）
- [ ] Nginx进程模型
- [ ] 查看版本和编译参数

**基本命令**
```bash
# 启动Nginx
nginx

# 停止Nginx
nginx -s stop

# 重新加载配置
nginx -s reload

# 查看版本
nginx -v

# 查看编译参数
nginx -V

# 测试配置文件
nginx -t
```

**进程模型**
- Master进程：管理工作进程
- Worker进程：处理实际请求
- 一个Master，多个Worker

**实践任务**
- [ ] 在虚拟机或本地安装Nginx
- [ ] 启动Nginx并验证
- [ ] 查看Nginx版本和编译参数
- [ ] 测试基本命令

---

### 周三：配置文件基础（1.5小时）

**学习内容**
- [ ] nginx.conf文件结构
- [ ] 全局块、events块、http块
- [ ] server块和location块
- [ ] 指令的作用域

**配置文件结构**
```nginx
# 全局块
user nginx;
worker_processes auto;

# events块
events {
    worker_connections 1024;
}

# http块
http {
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

**关键指令**
- `user`: 运行Nginx的用户
- `worker_processes`: 工作进程数
- `worker_connections`: 每个进程的最大连接数
- `listen`: 监听端口
- `server_name`: 服务器名称
- `root`: 根目录
- `index`: 默认文件

**实践任务**
- [ ] 查看nginx.conf文件
- [ ] 理解各个块的作用
- [ ] 修改配置文件并重新加载
- [ ] 记录配置文件结构

---

### 周四：虚拟主机配置（1.5小时）

**学习内容**
- [ ] 基于域名的虚拟主机
- [ ] 基于IP的虚拟主机
- [ ] 基于端口的虚拟主机
- [ ] server_name匹配规则

**虚拟主机配置示例**

基于域名：
```nginx
server {
    listen 80;
    server_name example.com www.example.com;
    root /var/www/example;
}

server {
    listen 80;
    server_name blog.example.com;
    root /var/www/blog;
}
```

基于IP：
```nginx
server {
    listen 192.168.1.10:80;
    server_name _;
    root /var/www/site1;
}

server {
    listen 192.168.1.11:80;
    server_name _;
    root /var/www/site2;
}
```

基于端口：
```nginx
server {
    listen 80;
    server_name example.com;
    root /var/www/site1;
}

server {
    listen 8080;
    server_name example.com;
    root /var/www/site2;
}
```

**server_name匹配规则**
1. 精确匹配：`example.com`
2. 通配符前缀：`*.example.com`
3. 通配符后缀：`example.*`
4. 正则表达式：`~^www\d+\.example\.com$`

**实践任务**
- [ ] 配置多个虚拟主机
- [ ] 测试不同的server_name匹配
- [ ] 验证虚拟主机是否生效

---

### 周五：静态文件服务（1.5小时）

**学习内容**
- [ ] root和index指令
- [ ] root和alias的区别
- [ ] MIME类型配置
- [ ] try_files指令

**root vs alias**

root：
```nginx
location /images/ {
    root /var/www;
    # 访问 /images/pic.jpg 
    # 实际文件：/var/www/images/pic.jpg
}
```

alias：
```nginx
location /images/ {
    alias /var/www/static/;
    # 访问 /images/pic.jpg
    # 实际文件：/var/www/static/pic.jpg
}
```

**MIME类型**
```nginx
types {
    text/html html htm;
    text/css css;
    application/javascript js;
    image/jpeg jpg jpeg;
    image/png png;
}
```

**try_files指令**
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

**实践任务**
- [ ] 配置静态文件服务
- [ ] 测试root和alias的区别
- [ ] 配置MIME类型
- [ ] 使用try_files处理SPA应用

---

## 🎯 周末复习与实践

### 周六-日：复习和项目1（2-3小时）

**复习内容**
- [ ] 复习本周所有学习内容
- [ ] 整理学习笔记
- [ ] 记录常用命令

**项目1：搭建个人博客网站**

任务：
1. 安装Nginx
2. 创建博客目录结构
3. 配置虚拟主机
4. 配置静态文件服务
5. 测试访问

目录结构：
```
/var/www/blog/
├── index.html
├── css/
│   └── style.css
├── js/
│   └── script.js
└── images/
    └── logo.png
```

配置示例：
```nginx
server {
    listen 80;
    server_name blog.local;
    root /var/www/blog;
    index index.html;
    
    location / {
        try_files $uri $uri/ =404;
    }
    
    location ~* \.(css|js|png|jpg|jpeg|gif|ico)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

**检查清单**
- [ ] Nginx成功安装
- [ ] 虚拟主机配置正确
- [ ] 能访问博客首页
- [ ] 静态文件能正常加载
- [ ] 配置文件无错误

---

## 📝 学习笔记模板

### 关键概念
- Nginx是什么？
- Nginx的主要应用场景？
- Nginx的架构特点？

### 常用命令
```bash
# 记录本周学到的命令
```

### 配置示例
```nginx
# 记录本周学到的配置
```

### 遇到的问题
- 问题1：
  解决方案：
- 问题2：
  解决方案：

---

## 🔗 参考资源

- Nginx官方文档: http://nginx.org/en/docs/
- Nginx中文社区: https://www.nginx.cn/
- 推荐书籍: 《Nginx高性能Web服务器详解》

---

## ✅ 周学习完成检查

- [ ] 理解Nginx基本概念
- [ ] 成功安装Nginx
- [ ] 理解配置文件结构
- [ ] 配置虚拟主机
- [ ] 配置静态文件服务
- [ ] 完成项目1
- [ ] 整理学习笔记

**下一周预告**: 学习Location块详解、常用指令、日志配置、性能基础和反向代理基础

---

**创建时间**: 2025年10月
**难度等级**: ⭐ 初级
**预计时间**: 10-15小时

