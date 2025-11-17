# n8n 实战项目集合

## 📚 目录
1. [项目 1：GitHub 问题监控系统](#项目-1github-问题监控系统)
2. [项目 2：自动化内容发布](#项目-2自动化内容发布)
3. [项目 3：数据爬取与处理](#项目-3数据爬取与处理)
4. [项目 4：CRM 集成系统](#项目-4crm-集成系统)
5. [项目 5：AI 驱动的客服机器人](#项目-5ai-驱动的客服机器人)

---

## 项目 1：GitHub 问题监控系统

**目标**：监控 GitHub 仓库的新问题，并发送通知

### 工作流架构

```
[Schedule: 每5分钟] 
    ↓
[GitHub: 获取新问题]
    ↓
[Filter: 筛选未处理问题]
    ↓
[Function: 格式化数据]
    ↓
[并行处理]
    ├→ [Slack: 发送通知]
    ├→ [Database: 保存记录]
    └→ [Email: 发送摘要]
```

### 实现步骤

#### 1. 添加 Schedule 节点
- 触发间隔：5 分钟
- 时区：UTC

#### 2. 添加 GitHub 节点
```
操作：Get Issues
仓库：n8n-io/n8n
状态：Open
排序：Created
顺序：Descending
```

#### 3. 添加 Function 节点处理数据
```javascript
return $input.getAll().map(item => {
  const issue = item.json;
  return {
    json: {
      id: issue.id,
      title: issue.title,
      url: issue.html_url,
      author: issue.user.login,
      created: issue.created_at,
      labels: issue.labels.map(l => l.name),
      priority: issue.labels.some(l => l.name === 'critical') ? 'high' : 'normal'
    }
  };
});
```

#### 4. 添加 Slack 节点
```
频道：#github-issues
消息格式：
🔔 新问题: {{ $node["Function"].json.title }}
作者: {{ $node["Function"].json.author }}
链接: {{ $node["Function"].json.url }}
优先级: {{ $node["Function"].json.priority }}
```

#### 5. 添加数据库节点保存记录
```sql
INSERT INTO github_issues 
(issue_id, title, url, author, created_at, priority)
VALUES 
({{ $node["Function"].json.id }}, 
 '{{ $node["Function"].json.title }}',
 '{{ $node["Function"].json.url }}',
 '{{ $node["Function"].json.author }}',
 '{{ $node["Function"].json.created }}',
 '{{ $node["Function"].json.priority }}')
```

---

## 项目 2：自动化内容发布

**目标**：从 RSS 源获取内容，自动发布到多个平台

### 工作流架构

```
[RSS Feed] 
    ↓
[Filter: 新文章]
    ↓
[Function: 生成摘要]
    ↓
[并行发布]
    ├→ [Twitter: 发推文]
    ├→ [LinkedIn: 发文章]
    ├→ [Slack: 分享链接]
    └→ [Database: 记录]
```

### 核心代码

#### RSS 解析与过滤
```javascript
const items = $input.getAll();
const lastCheck = new Date(Date.now() - 24 * 60 * 60 * 1000);

return items.filter(item => {
  const pubDate = new Date(item.json.pubDate);
  return pubDate > lastCheck;
}).map(item => ({
  json: {
    title: item.json.title,
    link: item.json.link,
    description: item.json.description,
    pubDate: item.json.pubDate,
    summary: item.json.description.substring(0, 280)
  }
}));
```

#### 生成社交媒体文本
```javascript
const item = $input.item.json;

return [{
  json: {
    twitter: `📰 ${item.title}\n\n${item.link}`,
    linkedin: `Check out this article: ${item.title}\n\n${item.description}\n\nRead more: ${item.link}`,
    slack: `New article: <${item.link}|${item.title}>`
  }
}];
```

---

## 项目 3：数据爬取与处理

**目标**：定期爬取网站数据，进行处理和分析

### 工作流架构

```
[Schedule: 每天 8:00]
    ↓
[HTTP Request: 爬取数据]
    ↓
[Function: 解析 HTML]
    ↓
[Function: 数据清洗]
    ↓
[Batch: 批量处理]
    ↓
[Database: 保存数据]
    ↓
[Function: 生成报告]
    ↓
[Email: 发送报告]
```

### 实现代码

#### HTML 解析
```javascript
const cheerio = require('cheerio');
const html = $input.item.json.body;
const $ = cheerio.load(html);

const data = [];
$('.product-item').each((index, element) => {
  data.push({
    title: $(element).find('.title').text(),
    price: $(element).find('.price').text(),
    url: $(element).find('a').attr('href'),
    rating: $(element).find('.rating').text()
  });
});

return data.map(item => ({ json: item }));
```

#### 数据清洗
```javascript
const item = $input.item.json;

return [{
  json: {
    title: item.title.trim(),
    price: parseFloat(item.price.replace(/[^\d.]/g, '')),
    url: item.url.startsWith('http') ? item.url : 'https://example.com' + item.url,
    rating: parseFloat(item.rating) || 0,
    timestamp: new Date().toISOString()
  }
}];
```

---

## 项目 4：CRM 集成系统

**目标**：同步客户数据，自动化销售流程

### 工作流架构

```
[Webhook: 新客户]
    ↓
[Validate: 验证数据]
    ↓
[CRM: 创建联系人]
    ↓
[并行处理]
    ├→ [Email: 欢迎邮件]
    ├→ [Slack: 通知销售团队]
    ├→ [Database: 记录]
    └→ [Calendar: 安排跟进]
    ↓
[Return: 确认]
```

### 验证与创建

#### 数据验证
```javascript
const data = $input.item.json;
const errors = [];

if (!data.email || !data.email.includes('@')) {
  errors.push('Invalid email');
}
if (!data.name || data.name.length < 2) {
  errors.push('Invalid name');
}
if (!data.phone) {
  errors.push('Phone required');
}

if (errors.length > 0) {
  throw new Error(errors.join(', '));
}

return [{ json: { valid: true, data } }];
```

#### CRM 创建
```javascript
const contact = $input.item.json.data;

return [{
  json: {
    firstName: contact.name.split(' ')[0],
    lastName: contact.name.split(' ').slice(1).join(' '),
    email: contact.email,
    phone: contact.phone,
    company: contact.company || 'Unknown',
    source: contact.source || 'web',
    createdAt: new Date().toISOString()
  }
}];
```

---

## 项目 5：AI 驱动的客服机器人

**目标**：使用 AI 自动回复客户问题

### 工作流架构

```
[Webhook: 客户消息]
    ↓
[Function: 提取问题]
    ↓
[OpenAI: 生成回复]
    ↓
[Function: 格式化]
    ↓
[并行处理]
    ├→ [Slack: 发送回复]
    ├→ [Database: 保存对话]
    └→ [Email: 发送确认]
    ↓
[Return: 响应]
```

### AI 集成代码

#### 调用 OpenAI API
```javascript
const message = $input.item.json.message;

return [{
  json: {
    model: 'gpt-4',
    messages: [
      {
        role: 'system',
        content: 'You are a helpful customer service representative.'
      },
      {
        role: 'user',
        content: message
      }
    ],
    temperature: 0.7,
    max_tokens: 500
  }
}];
```

#### 处理 AI 响应
```javascript
const response = $input.item.json;
const reply = response.choices[0].message.content;

return [{
  json: {
    originalMessage: $node["Webhook"].json.message,
    aiReply: reply,
    confidence: 0.95,
    timestamp: new Date().toISOString(),
    requiresHumanReview: reply.length > 1000
  }
}];
```

#### 保存对话记录
```sql
INSERT INTO conversations 
(customer_id, message, ai_reply, timestamp, requires_review)
VALUES 
({{ $node["Webhook"].json.customerId }},
 '{{ $node["Webhook"].json.message }}',
 '{{ $node["Function"].json.aiReply }}',
 '{{ $node["Function"].json.timestamp }}',
 {{ $node["Function"].json.requiresHumanReview }})
```

---

## 项目 6：定时数据备份系统

**目标**：定期备份数据库数据到云存储

### 工作流架构

```
[Schedule: 每天 2:00]
    ↓
[Database: 查询数据]
    ↓
[Function: 格式化数据]
    ↓
[AWS S3: 上传备份]
    ↓
[Email: 发送备份确认]
```

### 实现步骤

#### 1. 添加 Schedule 节点
- 触发时间：每天 2:00 AM
- 时区：UTC

#### 2. 数据库查询
```sql
SELECT * FROM users
WHERE updated_at > DATE_SUB(NOW(), INTERVAL 1 DAY)
ORDER BY updated_at DESC
```

#### 3. 数据格式化
```javascript
const items = $input.getAll();
const timestamp = new Date().toISOString();
const filename = `backup_${timestamp.split('T')[0]}.json`;

return [{
  json: {
    filename: filename,
    data: items.map(i => i.json),
    count: items.length,
    timestamp: timestamp
  }
}];
```

#### 4. 上传到 S3
- 配置 AWS 凭证
- 设置 Bucket 名称
- 文件名：`{{ $node["Function"].json.filename }}`

---

## 🎯 项目最佳实践

### 错误处理
```javascript
try {
  // 主要逻辑
  const result = await processData();
  return [{ json: result }];
} catch (error) {
  console.error('Error occurred:', error);
  return [{
    json: {
      error: error.message,
      timestamp: new Date().toISOString(),
      retryable: true,
      stack: error.stack
    }
  }];
}
```

### 日志记录
```javascript
const startTime = Date.now();

console.log('Processing started', {
  itemCount: $input.getAll().length,
  timestamp: new Date().toISOString(),
  workflowId: $workflow.id
});

// 处理逻辑...

console.log('Processing completed', {
  status: 'success',
  duration: Date.now() - startTime,
  processedCount: result.length
});
```

### 性能优化
- 使用 Batch 处理大量数据
- 实现缓存机制
- 优化 API 调用
- 使用异步处理
- 监控执行时间

### 调试技巧

#### 技巧 1：添加中间检查点
```javascript
// 在关键步骤添加日志
console.log('After validation:', validatedData);
console.log('After transformation:', transformedData);
console.log('Before sending:', finalData);
```

#### 技巧 2：使用条件节点测试
```
[Process] → [If] → [Log Success]
              ↓
           [Log Error]
```

#### 技巧 3：保存中间结果
```javascript
// 保存到工作流变量便于调试
$workflow.variables.debugData = intermediateResult;
```

---

## 📚 相关资源

- [n8n 官方文档](https://docs.n8n.io)
- [工作流模板](https://n8n.io/workflows)
- [社区论坛](https://community.n8n.io)
- [GitHub 仓库](https://github.com/n8n-io/n8n)
- [API 参考](https://docs.n8n.io/api/)

---

## 🚀 下一步

完成这些项目后，你可以：
1. 尝试组合多个项目的功能
2. 集成更多的第三方服务
3. 优化工作流性能
4. 部署到生产环境
5. 开发自定义节点

---

**开始构建你的自动化工作流！🚀**

