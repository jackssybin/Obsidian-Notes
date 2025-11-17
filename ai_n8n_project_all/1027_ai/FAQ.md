# n8n 常见问题解答 (FAQ)

## 📋 目录
1. [安装与启动](#安装与启动)
2. [基础概念](#基础概念)
3. [工作流创建](#工作流创建)
4. [数据处理](#数据处理)
5. [错误处理](#错误处理)
6. [性能优化](#性能优化)
7. [部署与运维](#部署与运维)

---

## 安装与启动

### Q1: 如何安装 n8n？

**A:** 有三种方式：

```bash
# 方式 1：使用 npx（推荐快速体验）
npx n8n

# 方式 2：使用 npm 全局安装
npm install -g n8n
n8n

# 方式 3：使用 Docker
docker run -it --rm --name n8n -p 5678:5678 docker.n8n.io/n8nio/n8n
```

### Q2: n8n 默认访问地址是什么？

**A:** `http://localhost:5678`

### Q3: 如何修改 n8n 的端口？

**A:** 使用环境变量：
```bash
N8N_PORT=3000 n8n
```

### Q4: 如何在后台运行 n8n？

**A:** 使用 Docker 或 PM2：
```bash
# Docker 后台运行
docker run -d --name n8n -p 5678:5678 docker.n8n.io/n8nio/n8n

# PM2 后台运行
npm install -g pm2
pm2 start n8n
```

---

## 基础概念

### Q5: 什么是节点（Node）？

**A:** 节点是工作流中的基本操作单元。每个节点代表一个特定的操作，如：
- 触发工作流（Webhook、Schedule）
- 执行操作（HTTP Request、Database）
- 转换数据（Function、Set）

### Q6: 什么是工作流（Workflow）？

**A:** 工作流是由多个节点连接而成的自动化流程。节点之间通过连接线传递数据。

### Q7: 什么是触发器（Trigger）？

**A:** 触发器是启动工作流执行的节点。常见的触发器有：
- **Webhook**：通过 HTTP 请求触发
- **Schedule**：按时间表触发
- **Polling**：定期检查数据源

### Q8: n8n 与 Zapier 的区别是什么？

**A:** 
| 特性 | n8n | Zapier |
|------|------|--------|
| 开源 | ✅ | ❌ |
| 自托管 | ✅ | ❌ |
| 代码控制 | ✅ | 有限 |
| 定价 | 免费 | 付费 |
| 集成数量 | 400+ | 6000+ |

---

## 工作流创建

### Q9: 如何创建第一个工作流？

**A:** 
1. 点击"New Workflow"
2. 添加触发节点（如 Webhook）
3. 添加操作节点（如 Slack）
4. 连接节点
5. 配置节点参数
6. 测试工作流
7. 激活工作流

### Q10: 如何测试工作流？

**A:** 
1. 点击"Test"按钮
2. 对于 Webhook，使用提供的 URL 发送请求
3. 查看执行结果
4. 检查每个节点的输入/输出

### Q11: 工作流不执行怎么办？

**A:** 检查以下几点：
1. 工作流是否已激活（绿色按钮）
2. 触发条件是否满足
3. 查看执行日志
4. 检查节点配置是否正确

### Q12: 如何导出和导入工作流？

**A:** 
```bash
# 导出
n8n export:workflow --id=workflow_id --output=workflow.json

# 导入
n8n import:workflow --input=workflow.json
```

---

## 数据处理

### Q13: 如何访问前一个节点的数据？

**A:** 使用表达式：
```javascript
{{ $node["Node Name"].json.fieldName }}
```

### Q14: 如何在 Function 节点中处理数据？

**A:** 
```javascript
// 获取所有输入
const items = $input.getAll();

// 处理数据
const result = items.map(item => ({
  json: {
    ...item.json,
    processed: true
  }
}));

return result;
```

### Q15: 如何过滤数据？

**A:** 
```javascript
// 使用 filter 方法
return $input.getAll()
  .filter(item => item.json.status === 'active')
  .map(item => ({ json: item.json }));
```

### Q16: 如何合并多个数据源？

**A:** 使用 Merge 节点或 Function 节点：
```javascript
// 在 Function 节点中合并
const data1 = $node["API1"].json;
const data2 = $node["API2"].json;

return [{
  json: {
    ...data1,
    ...data2
  }
}];
```

---

## 错误处理

### Q17: 如何处理工作流中的错误？

**A:** 使用 Try-Catch 模式或 Error Output：
```javascript
try {
  // 主要逻辑
  const result = await processData();
  return [{ json: result }];
} catch (error) {
  return [{
    json: {
      error: error.message,
      timestamp: new Date().toISOString()
    }
  }];
}
```

### Q18: 如何实现重试机制？

**A:** 在 HTTP Request 节点中配置重试：
1. 打开 HTTP Request 节点
2. 找到"Retry"选项
3. 设置重试次数和延迟

### Q19: 如何调试工作流？

**A:** 
1. 使用 console.log 输出调试信息
2. 查看执行历史和日志
3. 单独测试每个节点
4. 使用 Webhook 测试工具

---

## 性能优化

### Q20: 如何处理大量数据？

**A:** 
1. 使用 Batch 节点分批处理
2. 实现分页
3. 使用缓存机制
4. 优化 API 调用

### Q21: 工作流执行缓慢怎么办？

**A:** 
1. 减少数据量
2. 优化 Function 代码
3. 使用异步处理
4. 检查 API 响应时间

### Q22: 如何优化数据库查询？

**A:** 
1. 使用索引
2. 实现分页
3. 只查询必要的字段
4. 使用连接池

---

## 部署与运维

### Q23: 如何部署到生产环境？

**A:** 使用 Docker Compose：
```yaml
version: '3.8'
services:
  n8n:
    image: docker.n8n.io/n8nio/n8n:latest
    ports:
      - "5678:5678"
    environment:
      - DB_TYPE=postgre
      - DB_POSTGRE_HOST=postgres
```

### Q24: 如何备份工作流？

**A:** 
1. 定期导出工作流
2. 使用数据库备份
3. 使用版本控制系统

### Q25: 如何监控工作流执行？

**A:** 
1. 查看执行历史
2. 设置错误通知
3. 集成监控工具（如 ELK Stack）
4. 使用日志分析

---

## 🔗 更多资源

- [官方文档](https://docs.n8n.io)
- [社区论坛](https://community.n8n.io)
- [GitHub Issues](https://github.com/n8n-io/n8n/issues)
- [YouTube 频道](https://youtube.com/@n8n_io)

---

**最后更新**：2025-10-23
**版本**：1.0

