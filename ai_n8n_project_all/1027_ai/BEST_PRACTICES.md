# n8n 最佳实践指南

## 📋 目录
1. [工作流设计](#工作流设计)
2. [代码质量](#代码质量)
3. [安全性](#安全性)
4. [性能](#性能)
5. [可维护性](#可维护性)
6. [错误处理](#错误处理)

---

## 工作流设计

### 1. 清晰的工作流结构

**✅ 好的做法**：
```
[Trigger] → [Validate] → [Process] → [Output]
```

**❌ 避免**：
```
[Trigger] → [Complex Logic] → [Output]
```

**建议**：
- 将复杂逻辑分解为多个节点
- 使用有意义的节点名称
- 保持工作流流向清晰

### 2. 节点命名规范

**✅ 好的做法**：
```
- "Webhook: Receive Order"
- "Function: Validate Data"
- "Database: Save to Orders"
- "Slack: Send Notification"
```

**❌ 避免**：
```
- "Webhook"
- "Function"
- "Database"
- "Slack"
```

### 3. 使用子工作流

**✅ 好的做法**：
```
[Main Workflow]
    ├→ [Sub Workflow: Validate]
    ├→ [Sub Workflow: Process]
    └→ [Sub Workflow: Notify]
```

**优点**：
- 提高代码复用性
- 便于维护和测试
- 降低复杂度

---

## 代码质量

### 1. Function 节点最佳实践

**✅ 好的做法**：
```javascript
// 添加注释
// 处理用户数据并返回格式化结果
const items = $input.getAll();

return items.map(item => {
  const data = item.json;
  
  // 验证必要字段
  if (!data.email) {
    throw new Error('Email is required');
  }
  
  return {
    json: {
      id: data.id,
      email: data.email.toLowerCase(),
      name: data.name.trim(),
      timestamp: new Date().toISOString()
    }
  };
});
```

**❌ 避免**：
```javascript
// 没有注释，难以理解
return $input.getAll().map(i => ({
  json: { e: i.json.email.toLowerCase(), n: i.json.name }
}));
```

### 2. 错误处理

**✅ 好的做法**：
```javascript
try {
  const data = $input.item.json;
  
  if (!data.required_field) {
    throw new Error('Missing required field: required_field');
  }
  
  return [{ json: { success: true, data } }];
} catch (error) {
  console.error('Processing error:', error.message);
  return [{
    json: {
      success: false,
      error: error.message,
      timestamp: new Date().toISOString()
    }
  }];
}
```

### 3. 日志记录

**✅ 好的做法**：
```javascript
console.log('Processing started', {
  itemCount: $input.getAll().length,
  timestamp: new Date().toISOString()
});

// 处理逻辑...

console.log('Processing completed', {
  status: 'success',
  processedCount: result.length
});
```

---

## 安全性

### 1. 敏感信息管理

**✅ 好的做法**：
```javascript
// 使用环境变量
const apiKey = $env.API_KEY;
const dbPassword = $env.DB_PASSWORD;

// 不要在代码中硬编码
// ❌ const apiKey = 'sk-1234567890';
```

### 2. 凭证配置

**✅ 好的做法**：
- 使用 n8n 的凭证管理系统
- 为每个集成创建独立的凭证
- 定期轮换 API Key
- 使用最小权限原则

### 3. 数据加密

**✅ 好的做法**：
- 启用 SSL/TLS
- 加密敏感数据
- 使用 HTTPS 传输
- 定期审计访问日志

---

## 性能

### 1. 批量处理

**✅ 好的做法**：
```javascript
// 使用 Batch 节点处理大量数据
// 配置：Batch Size = 100

const batchSize = 100;
const items = $input.getAll();

for (let i = 0; i < items.length; i += batchSize) {
  const batch = items.slice(i, i + batchSize);
  // 处理批次
}
```

### 2. 缓存策略

**✅ 好的做法**：
```javascript
// 实现缓存以避免重复请求
const cache = {};

function getCachedData(key) {
  if (cache[key] && Date.now() - cache[key].time < 3600000) {
    return cache[key].data;
  }
  return null;
}

function setCachedData(key, data) {
  cache[key] = { data, time: Date.now() };
}
```

### 3. 异步处理

**✅ 好的做法**：
```javascript
// 使用 Promise.all 并行处理
const urls = ['url1', 'url2', 'url3'];
const requests = urls.map(url => 
  fetch(url).then(r => r.json())
);
const results = await Promise.all(requests);
```

---

## 可维护性

### 1. 工作流文档

**✅ 好的做法**：
- 在工作流中添加注释
- 记录工作流的目的
- 记录关键步骤的逻辑
- 维护变更日志

### 2. 版本控制

**✅ 好的做法**：
```bash
# 定期导出工作流
n8n export:workflow --id=workflow_id --output=workflow_v1.json

# 使用 Git 管理版本
git add workflow_v1.json
git commit -m "Update workflow: add validation step"
```

### 3. 测试

**✅ 好的做法**：
- 为每个工作流创建测试用例
- 测试正常流程和错误流程
- 定期运行测试
- 记录测试结果

---

## 错误处理

### 1. 全局错误处理

**✅ 好的做法**：
```
[Trigger] → [Try] → [Main Logic]
              ↓
           [Catch] → [Error Handler]
                        ↓
                    [Log Error]
                    [Send Alert]
                    [Retry or Skip]
```

### 2. 重试机制

**✅ 好的做法**：
```javascript
async function executeWithRetry(fn, maxRetries = 3) {
  for (let i = 0; i < maxRetries; i++) {
    try {
      return await fn();
    } catch (error) {
      if (i === maxRetries - 1) throw error;
      // 指数退避
      await new Promise(r => setTimeout(r, 1000 * Math.pow(2, i)));
    }
  }
}
```

### 3. 错误通知

**✅ 好的做法**：
- 发送错误通知到 Slack
- 记录错误到数据库
- 发送告警邮件
- 记录详细的错误信息

---

## 监控与维护

### 1. 执行监控

**✅ 好的做法**：
- 定期检查执行历史
- 监控失败率
- 跟踪执行时间
- 设置告警阈值

### 2. 日志管理

**✅ 好的做法**：
- 集中管理日志
- 使用结构化日志
- 定期清理旧日志
- 分析日志发现问题

### 3. 定期审计

**✅ 好的做法**：
- 定期审查工作流
- 检查安全配置
- 验证数据处理
- 更新依赖项

---

## 📚 相关资源

- [官方最佳实践](https://docs.n8n.io/workflows/best-practices/)
- [性能优化指南](https://docs.n8n.io/hosting/scaling/)
- [安全指南](https://docs.n8n.io/hosting/security/)

---

**最后更新**：2025-10-23
**版本**：1.0

