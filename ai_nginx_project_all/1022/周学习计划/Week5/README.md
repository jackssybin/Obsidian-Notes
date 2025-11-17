# Week5 学习计划 - 缓存策略与连接优化

## 📚 本周学习目标

通过本周的学习，你将掌握：
- ✅ 浏览器缓存的工作原理和配置方法
- ✅ 代理缓存的策略和优化技巧
- ✅ TCP连接优化参数的含义和作用
- ✅ 缓冲区的配置和优化
- ✅ 连接限制的设置和应用
- ✅ 性能监控和调试方法

---

## 📅 每日学习计划

### 📌 周一：浏览器缓存与ETag

**学习内容**:
- 浏览器缓存的工作原理
- Cache-Control指令详解
- Expires指令的使用
- ETag和Last-Modified的区别
- 缓存验证机制

**实践任务**:
1. 配置静态文件的缓存策略
2. 理解Cache-Control的各个指令
3. 测试浏览器缓存效果

**关键指令**:
```nginx
expires 30d;
add_header Cache-Control "public, immutable";
add_header ETag "W/\"123456\"";
```

**学习资源**:
- 📖 配置示例.md - 示例1、2
- 📝 练习题.md - 题目1、2、3

---

### 📌 周二：代理缓存策略

**学习内容**:
- 代理缓存的工作原理
- proxy_cache_key的设置
- proxy_cache_valid的配置
- 缓存键的重要性
- 缓存绕过条件

**实践任务**:
1. 配置代理缓存
2. 设置合理的缓存键
3. 配置不同状态码的缓存时间

**关键指令**:
```nginx
proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m;
proxy_cache my_cache;
proxy_cache_key "$scheme$request_method$host$request_uri";
proxy_cache_valid 200 10m;
```

**学习资源**:
- 📖 配置示例.md - 示例3、4、5
- 📝 练习题.md - 题目4、5、6

---

### 📌 周三：TCP连接优化

**学习内容**:
- sendfile零复制技术
- tcp_nopush和tcp_nodelay的作用
- keepalive_timeout的配置
- 连接保活机制
- 网络优化最佳实践

**实践任务**:
1. 启用sendfile和tcp_nopush
2. 配置合理的keepalive_timeout
3. 理解tcp_nodelay的影响

**关键指令**:
```nginx
sendfile on;
tcp_nopush on;
tcp_nodelay off;
keepalive_timeout 65;
```

**学习资源**:
- 📖 配置示例.md - 示例6、7
- 📝 练习题.md - 题目7、8、9

---

### 📌 周四：缓冲区与连接限制

**学习内容**:
- 客户端请求体缓冲
- 代理缓冲区的配置
- proxy_buffering的启用和禁用
- 连接限制的设置
- 请求速率限制

**实践任务**:
1. 配置缓冲区大小
2. 设置连接限制
3. 配置请求速率限制

**关键指令**:
```nginx
client_body_buffer_size 128k;
proxy_buffers 8 4k;
limit_conn_zone $binary_remote_addr zone=addr:10m;
limit_req_zone $binary_remote_addr zone=req:10m rate=10r/s;
```

**学习资源**:
- 📖 配置示例.md - 示例8、9
- 📝 练习题.md - 题目10、11、12、13、14

---

### 📌 周五：性能监控与调试

**学习内容**:
- stub_status模块的使用
- 性能监控指标
- 日志中的性能数据
- 请求处理时间分析
- 性能瓶颈识别

**实践任务**:
1. 启用stub_status模块
2. 配置性能监控日志
3. 分析性能数据

**关键指令**:
```nginx
location /nginx_status {
    stub_status on;
    access_log off;
    allow 127.0.0.1;
    deny all;
}

log_format performance '$remote_addr - $remote_user [$time_local] '
                       '"$request" $status $body_bytes_sent '
                       '"$http_referer" "$http_user_agent" '
                       'rt=$request_time urt=$upstream_response_time';
```

**学习资源**:
- 📖 配置示例.md - 示例10
- 📝 练习题.md - 题目15

---

### 📌 周末：实战项目 - 完整的性能优化配置

**项目目标**:
构建一个完整的、性能优化的反向代理服务器配置

**项目需求**:
1. ✅ 配置浏览器缓存
2. ✅ 配置代理缓存
3. ✅ 优化TCP连接
4. ✅ 配置缓冲区
5. ✅ 设置连接限制
6. ✅ 启用性能监控

**项目步骤**:

**第1步：创建缓存目录**
```bash
mkdir -p /var/cache/nginx
chown -R nginx:nginx /var/cache/nginx
```

**第2步：配置nginx.conf**
```nginx
http {
    # 缓存配置
    proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m max_size=1g inactive=60m;

    # 日志格式
    log_format performance '$remote_addr - $remote_user [$time_local] '
                           '"$request" $status $body_bytes_sent '
                           '"$http_referer" "$http_user_agent" '
                           'rt=$request_time urt=$upstream_response_time';

    # 性能优化
    sendfile on;
    tcp_nopush on;
    tcp_nodelay off;
    keepalive_timeout 65;

    # 缓冲区优化
    client_body_buffer_size 128k;
    proxy_buffers 8 4k;

    # 连接限制
    limit_conn_zone $binary_remote_addr zone=addr:10m;
    limit_req_zone $binary_remote_addr zone=req:10m rate=10r/s;

    # 上游服务器
    upstream backend {
        server backend1.example.com:8080;
        server backend2.example.com:8080;
    }

    server {
        listen 80;
        server_name example.com;

        # 连接限制
        limit_conn addr 5;
        limit_req zone=req burst=20 nodelay;

        # 性能监控
        location /nginx_status {
            stub_status on;
            access_log off;
            allow 127.0.0.1;
            deny all;
        }

        # 反向代理
        location / {
            proxy_pass http://backend;
            proxy_cache my_cache;
            proxy_cache_key "$scheme$request_method$host$request_uri";
            proxy_cache_valid 200 10m;
            proxy_cache_valid 404 1m;

            # 缓冲区配置
            proxy_buffering on;
            proxy_buffers 8 4k;

            # 连接优化
            proxy_http_version 1.1;
            proxy_set_header Connection "";
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }

        # 静态文件缓存
        location ~* \.(jpg|jpeg|png|gif|ico|css|js)$ {
            expires 30d;
            add_header Cache-Control "public, immutable";
            access_log off;
        }

        access_log /var/log/nginx/access.log performance;
    }
}
```

**第3步：测试配置**
```bash
# 检查配置语法
nginx -t

# 重新加载配置
nginx -s reload
```

**第4步：性能测试**
```bash
# 查看连接状态
curl http://localhost/nginx_status

# 查看缓存效果
curl -i http://localhost/static/image.jpg

# 压力测试
ab -n 1000 -c 10 http://localhost/
```

**第5步：监控和优化**
```bash
# 查看日志
tail -f /var/log/nginx/access.log

# 分析性能数据
grep "rt=" /var/log/nginx/access.log | awk '{print $NF}' | sort -n
```

---

## 📊 本周知识点总结

### 缓存策略
| 缓存类型 | 指令 | 作用 |
|---------|------|------|
| 浏览器缓存 | expires | 设置过期时间 |
| 浏览器缓存 | Cache-Control | 控制缓存行为 |
| 代理缓存 | proxy_cache | 启用代理缓存 |
| 代理缓存 | proxy_cache_key | 设置缓存键 |
| 代理缓存 | proxy_cache_valid | 设置缓存有效期 |

### 连接优化
| 指令 | 默认值 | 推荐值 | 作用 |
|------|--------|--------|------|
| sendfile | off | on | 启用零复制 |
| tcp_nopush | off | on | 减少网络包 |
| tcp_nodelay | off | off | 启用Nagle算法 |
| keepalive_timeout | 75s | 65s | 连接保活时间 |

### 缓冲区配置
| 指令 | 默认值 | 作用 |
|------|--------|------|
| client_body_buffer_size | 8k/16k | 客户端请求体缓冲 |
| proxy_buffers | 8 4k/8k | 代理缓冲区 |
| proxy_buffer_size | 4k/8k | 代理缓冲区大小 |

### 连接限制
| 指令 | 作用 |
|------|------|
| limit_conn | 限制并发连接数 |
| limit_req | 限制请求速率 |
| limit_rate | 限制传输速率 |

---

## 🎯 学习检查清单

### 理论学习
- [ ] 理解浏览器缓存的工作原理
- [ ] 掌握Cache-Control指令
- [ ] 理解ETag和Last-Modified
- [ ] 理解代理缓存的工作原理
- [ ] 掌握缓存键的设置
- [ ] 理解TCP连接优化参数
- [ ] 掌握缓冲区的配置
- [ ] 理解连接限制的设置

### 实践操作
- [ ] 配置浏览器缓存
- [ ] 配置代理缓存
- [ ] 优化TCP连接
- [ ] 配置缓冲区
- [ ] 设置连接限制
- [ ] 启用性能监控
- [ ] 完成实战项目

### 练习题
- [ ] 完成所有15道练习题
- [ ] 理解每个答案的原因
- [ ] 能够解释每个概念

---

## 📚 学习资源

### 本周文件
- 📖 **README.md** - 本文档（学习计划）
- 📖 **配置示例.md** - 10个完整的配置示例
- 📝 **练习题.md** - 15道练习题及答案

### 推荐阅读
- Nginx官方文档 - http://nginx.org/en/docs/
- Nginx缓存指南 - https://nginx.org/en/docs/http/ngx_http_proxy_module.html
- 性能优化最佳实践 - https://www.nginx.com/blog/

---

## 💡 学习建议

### 1. 理论学习
- 阅读本文档的每日计划
- 理解每个概念的含义
- 掌握配置语法

### 2. 配置学习
- 学习配置示例.md中的10个示例
- 理解每个指令的作用
- 尝试修改配置参数

### 3. 实践练习
- 完成所有15道练习题
- 在虚拟机中测试配置
- 观察配置效果

### 4. 深入理解
- 理解为什么这样配置
- 了解配置的影响
- 学习最佳实践

### 5. 性能测试
- 使用ab进行压力测试
- 使用curl测试缓存效果
- 分析日志中的性能数据

---

## 🎉 Week5完成

恭喜！完成Week5的学习后，你将掌握：
- ✅ 缓存策略的配置和优化
- ✅ 连接优化的方法和技巧
- ✅ 性能监控和调试
- ✅ 完整的性能优化配置

---

## 🚀 下一步

### 立即行动
1. 打开 **配置示例.md** 学习10个配置示例
2. 打开 **练习题.md** 完成15道练习题
3. 完成周末的实战项目

### 后续计划
- Week6 - 访问控制与安全加固
- Week7 - 并发优化与缓存优化
- Week8 - 高可用部署与监控

---

**祝你学习顺利！🎓**


