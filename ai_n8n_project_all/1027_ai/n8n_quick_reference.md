# n8n 快速参考指南

## 🚀 快速启动

### 安装
```bash
# 使用 npx（推荐）
npx n8n

# 使用 npm
npm install -g n8n
n8n

# 使用 Docker
docker run -it --rm --name n8n -p 5678:5678 docker.n8n.io/n8nio/n8n
```

### 访问
- 本地：`http://localhost:5678`
- 云端：`https://app.n8n.cloud`

---

## 📝 常用表达式

### 访问数据
```javascript
// 前一个节点的输出
{{ $node["Node Name"].json.fieldName }}
{{ $node["Node Name"].json[0].fieldName }}

// 当前节点的输入
{{ $input.item.json.fieldName }}

// 所有输入项
{{ $input.getAll() }}

// 环境变量
{{ $env.VARIABLE_NAME }}

// 工作流变量
{{ $workflow.name }}
{{ $workflow.id }}

// 当前执行信息
{{ $execution.id }}
{{ $execution.mode }}
```

### 数据操作
```javascript
// 字符串操作
{{ $node["Node"].json.name.toUpperCase() }}
{{ $node["Node"].json.email.toLowerCase() }}
{{ $node["Node"].json.text.substring(0, 10) }}

// 数组操作
{{ $node["Node"].json.items.length }}
{{ $node["Node"].json.items[0] }}
{{ $node["Node"].json.items.map(i => i.name) }}

// 日期操作
{{ new Date().toISOString() }}
{{ new Date($node["Node"].json.date).getTime() }}

// 条件判断
{{ $node["Node"].json.status === 'active' ? 'Yes' : 'No' }}
```

---

## 🔧 常用节点

### 触发节点
| 节点 | 用途 | 配置 |
|------|------|------|
| Webhook | HTTP 触发 | 方法、路径、认证 |
| Schedule | 定时触发 | 间隔、时间、时区 |
| Polling | 轮询触发 | 间隔、查询条件 |
| Trigger | 事件触发 | 事件类型 |

### 操作节点
| 节点 | 用途 | 示例 |
|------|------|------|
| HTTP Request | API 调用 | GET/POST/PUT/DELETE |
| Database | 数据库操作 | INSERT/SELECT/UPDATE |
| Email | 发送邮件 | SMTP 配置 |
| Slack | Slack 消息 | 频道、消息 |
| Google Sheets | 表格操作 | 读写单元格 |

### 转换节点
| 节点 | 用途 | 功能 |
|------|------|------|
| Function | JavaScript | 自定义逻辑 |
| Set | 设置变量 | 存储数据 |
| Merge | 合并数据 | 多源合并 |
| Split | 分割数据 | 数组分割 |
| If | 条件分支 | 条件判断 |

---

## 💻 Function 节点代码片段

### 基础模板
```javascript
// 获取所有输入
const items = $input.getAll();

// 处理每一项
const result = items.map(item => {
  return {
    json: {
      // 输出数据
      field1: item.json.field1,
      field2: item.json.field2
    }
  };
});

return result;
```

### 数据转换
```javascript
// 重命名字段
return $input.getAll().map(item => ({
  json: {
    id: item.json.user_id,
    name: item.json.user_name,
    email: item.json.user_email
  }
}));
```

### 数据过滤
```javascript
// 过滤数据
return $input.getAll().filter(item => 
  item.json.status === 'active' && 
  item.json.age > 18
).map(item => ({ json: item.json }));
```

### 数据聚合
```javascript
// 聚合数据
const items = $input.getAll();
const grouped = {};

items.forEach(item => {
  const key = item.json.category;
  if (!grouped[key]) grouped[key] = [];
  grouped[key].push(item.json);
});

return Object.entries(grouped).map(([key, values]) => ({
  json: { category: key, items: values, count: values.length }
}));
```

### 错误处理
```javascript
try {
  const data = $input.item.json;
  if (!data.required_field) {
    throw new Error('Missing required field');
  }
  return [{ json: { success: true, data } }];
} catch (error) {
  return [{ json: { error: error.message, success: false } }];
}
```

---

## 🔐 认证配置

### API Key
```
Header: Authorization
Value: Bearer YOUR_API_KEY
```

### Basic Auth
```
Username: your_username
Password: your_password
```

### OAuth 2.0
```
Client ID: your_client_id
Client Secret: your_client_secret
Authorization URL: https://...
Access Token URL: https://...
```

### 自定义 Header
```
Header 1: X-Custom-Header
Value 1: custom_value
```

---

## 📊 常用工作流模式

### 顺序执行
```
[Trigger] → [Step 1] → [Step 2] → [Step 3]
```

### 并行执行
```
[Trigger] → [Step 1] ─┐
                      ├→ [Merge] → [Final]
            [Step 2] ─┘
```

### 条件分支
```
[Trigger] → [If] ─→ [Branch A]
              ↓
           [Branch B]
```

### 错误处理
```
[Trigger] → [Try] → [Success]
              ↓
           [Catch] → [Error Handler]
```

### 循环处理
```
[Trigger] → [Loop] → [Process Item] → [Collect]
```

---

## 🐛 调试技巧

### 查看执行日志
1. 点击工作流执行历史
2. 查看每个节点的输入/输出
3. 检查错误信息

### 使用 Console 输出
```javascript
console.log('Debug info:', $input.item.json);
console.error('Error occurred:', error);
```

### 测试单个节点
1. 右键点击节点
2. 选择"Execute Node"
3. 查看输出结果

### 使用 Webhook 测试
```bash
curl -X POST http://localhost:5678/webhook/test \
  -H "Content-Type: application/json" \
  -d '{"key": "value"}'
```

---

## 📈 性能优化

### 批量处理
```javascript
// 使用 Batch 节点
// 配置：Batch Size = 100
```

### 缓存数据
```javascript
// 存储在工作流变量中
$workflow.variables.cache = data;
```

### 异步处理
```javascript
// 使用 Promise
const result = await fetch(url).then(r => r.json());
```

### 限制数据量
```javascript
// 只处理必要的字段
return items.map(item => ({
  json: {
    id: item.json.id,
    name: item.json.name
    // 忽略其他字段
  }
}));
```

---

## 🔗 常用集成

### 通信
- Slack、Microsoft Teams、Discord、Telegram

### 数据库
- MySQL、PostgreSQL、MongoDB、SQLite

### 云服务
- AWS、Google Cloud、Azure

### CRM
- Salesforce、HubSpot、Pipedrive

### 电商
- Shopify、WooCommerce、Stripe

### 内容
- WordPress、Medium、Notion

---

## 📚 学习资源

| 资源 | 链接 |
|------|------|
| 官方文档 | https://docs.n8n.io |
| 集成列表 | https://n8n.io/integrations |
| 工作流模板 | https://n8n.io/workflows |
| 社区论坛 | https://community.n8n.io |
| GitHub | https://github.com/n8n-io/n8n |
| YouTube | https://youtube.com/@n8n_io |

---

## ⚡ 快速命令

```bash
# 启动 n8n
n8n start

# 启动开发模式
n8n dev

# 导出工作流
n8n export:workflow --id=workflow_id

# 导入工作流
n8n import:workflow --input=workflow.json

# 查看版本
n8n --version

# 获取帮助
n8n --help
```

---

## 🎯 常见问题速查

| 问题 | 解决方案 |
|------|--------|
| 工作流不执行 | 检查触发条件、日志 |
| 数据映射错误 | 验证表达式语法 |
| API 超时 | 增加超时时间、使用重试 |
| 内存不足 | 使用 Batch 处理、优化代码 |
| 认证失败 | 检查凭证配置 |

---

**快速参考完成！祝你使用愉快！🎉**

