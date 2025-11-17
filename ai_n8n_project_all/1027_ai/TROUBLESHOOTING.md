# n8n 故障排查指南

## 🔍 快速诊断

### 工作流不执行

**症状**：工作流已激活但不执行

**诊断步骤**：
1. ✅ 检查工作流状态 - 确保绿色激活按钮
2. ✅ 检查触发条件 - Webhook 路径、Schedule 时间
3. ✅ 查看执行日志 - 点击"Executions"
4. ✅ 手动测试 - 使用"Test"按钮

**常见原因和解决方案**：

| 原因 | 解决方案 |
|------|--------|
| 工作流未激活 | 点击激活按钮 |
| Webhook 路径错误 | 检查 Webhook URL |
| Schedule 时间未到 | 等待或手动测试 |
| 触发条件不满足 | 检查条件配置 |

---

## 🔴 常见错误

### 错误 1：Cannot read property 'json' of undefined

**错误信息**：
```
Cannot read property 'json' of undefined
```

**原因**：
- 节点名称拼写错误
- 节点未执行
- 前一个节点没有输出

**解决方案**：
```javascript
// ❌ 错误 - 检查节点名称
{{ $node["Webhook Node"].json.data }}

// ✅ 正确
{{ $node["Webhook"].json.data }}

// ✅ 安全方式 - 添加默认值
{{ $node["Webhook"]?.json?.data || 'default' }}
```

### 错误 2：Expression is not valid

**错误信息**：
```
Expression is not valid
```

**原因**：
- 表达式语法错误
- 缺少引号
- 括号不匹配

**解决方案**：
```javascript
// ❌ 错误 - 缺少引号
{{ $node[Webhook].json.data }}

// ✅ 正确
{{ $node["Webhook"].json.data }}

// ❌ 错误 - 括号不匹配
{{ $node["Webhook"].json.data }

// ✅ 正确
{{ $node["Webhook"].json.data }}
```

### 错误 3：401 Unauthorized

**错误信息**：
```
401 Unauthorized
```

**原因**：
- API Key 不正确
- 认证信息过期
- 权限不足

**解决方案**：
1. 验证 API Key
2. 检查认证方式（Bearer、Basic、OAuth）
3. 确认权限范围
4. 更新凭证

```javascript
// 检查 API Key
{{ $env.API_KEY }}

// 检查 Authorization Header
Authorization: Bearer {{ $env.API_TOKEN }}
```

### 错误 4：Timeout

**错误信息**：
```
Request timeout
```

**原因**：
- API 响应缓慢
- 网络连接问题
- 超时时间设置过短

**解决方案**：
1. 增加超时时间
2. 检查网络连接
3. 优化 API 查询
4. 使用异步处理

### 错误 5：Memory exceeded

**错误信息**：
```
Memory exceeded
```

**原因**：
- 处理数据量过大
- 内存泄漏
- 无限循环

**解决方案**：
1. 使用 Batch 处理
2. 减少数据量
3. 优化代码
4. 检查循环条件

---

## 🔧 调试技巧

### 技巧 1：使用 Console 输出

```javascript
// 输出调试信息
console.log('Debug info:', $input.item.json);
console.error('Error occurred:', error);

// 输出变量值
console.log('Variable:', $workflow.variables.myVar);
```

### 技巧 2：查看执行日志

1. 点击工作流执行历史
2. 选择特定执行
3. 查看每个节点的输入/输出
4. 检查错误信息

### 技巧 3：单独测试节点

1. 右键点击节点
2. 选择"Execute Node"
3. 查看输出结果
4. 检查数据格式

### 技巧 4：使用 Webhook 测试

```bash
# 测试 Webhook
curl -X POST http://localhost:5678/webhook/test \
  -H "Content-Type: application/json" \
  -d '{"key": "value"}'

# 使用 Postman 或 Insomnia 测试
```

### 技巧 5：逐步调试

```javascript
// 添加中间步骤检查
const step1 = $input.item.json;
console.log('Step 1:', step1);

const step2 = processData(step1);
console.log('Step 2:', step2);

const step3 = formatData(step2);
console.log('Step 3:', step3);

return [{ json: step3 }];
```

---

## 🌐 网络问题

### 问题 1：无法连接到 API

**症状**：
```
Connection refused
Network error
```

**解决方案**：
1. 检查 API 地址是否正确
2. 验证网络连接
3. 检查防火墙设置
4. 使用 VPN 或代理

### 问题 2：DNS 解析失败

**症状**：
```
getaddrinfo ENOTFOUND api.example.com
```

**解决方案**：
1. 检查域名拼写
2. 验证 DNS 设置
3. 使用 IP 地址替代
4. 检查网络连接

### 问题 3：SSL 证书错误

**症状**：
```
SSL certificate problem
```

**解决方案**：
1. 更新 CA 证书
2. 禁用 SSL 验证（仅用于测试）
3. 使用有效的 HTTPS 证书

---

## 💾 数据库问题

### 问题 1：连接失败

**症状**：
```
Connection refused
Authentication failed
```

**解决方案**：
1. 检查数据库地址和端口
2. 验证用户名和密码
3. 检查数据库是否运行
4. 验证网络连接

### 问题 2：查询错误

**症状**：
```
SQL syntax error
Table not found
```

**解决方案**：
1. 检查 SQL 语法
2. 验证表名和列名
3. 检查权限
4. 使用数据库工具测试查询

### 问题 3：性能问题

**症状**：
- 查询缓慢
- 超时

**解决方案**：
1. 添加索引
2. 优化查询
3. 使用分页
4. 检查数据库负载

---

## 📊 性能问题

### 问题 1：工作流执行缓慢

**症状**：
- 执行时间长
- 超时

**解决方案**：
```javascript
// 1. 减少数据量
return $input.getAll().slice(0, 100);

// 2. 优化循环
const results = await Promise.all(
  items.map(item => fetch(url + item.id))
);

// 3. 使用缓存
const cache = {};
```

### 问题 2：内存使用过高

**症状**：
- 内存溢出
- 进程崩溃

**解决方案**：
1. 使用 Batch 处理
2. 及时释放资源
3. 优化数据结构
4. 监控内存使用

---

## 🔐 安全问题

### 问题 1：凭证泄露

**症状**：
- API Key 暴露
- 密码在日志中

**解决方案**：
1. 使用环境变量
2. 使用 n8n 凭证管理
3. 定期轮换密钥
4. 审计日志

### 问题 2：未授权访问

**症状**：
- 工作流被修改
- 数据被访问

**解决方案**：
1. 启用访问控制
2. 使用强密码
3. 启用 2FA
4. 定期审计

---

## 📞 获取帮助

### 自助资源
- [官方文档](https://docs.n8n.io)
- [社区论坛](https://community.n8n.io)
- [GitHub Issues](https://github.com/n8n-io/n8n/issues)

### 报告问题
1. 收集错误信息
2. 记录重现步骤
3. 提供工作流导出
4. 在 GitHub 提交 Issue

---

**最后更新**：2025-10-23
**版本**：1.0

