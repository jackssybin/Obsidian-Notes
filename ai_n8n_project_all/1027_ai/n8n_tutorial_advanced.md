# n8n 进阶教程 - 高级工作流与自定义开发

## 📚 目录
1. [高级工作流设计](#高级工作流设计)
2. [自定义节点开发](#自定义节点开发)
3. [性能优化](#性能优化)
4. [企业部署](#企业部署)
5. [实战案例](#实战案例)

---

## 高级工作流设计

### 1.1 复杂数据转换

#### 使用 Function 节点进行高级数据处理

```javascript
// 示例：复杂的数据聚合和转换
const items = $input.getAll();
const result = items.map(item => {
  const data = item.json;
  return {
    json: {
      id: data.id,
      fullName: `${data.firstName} ${data.lastName}`,
      email: data.email.toLowerCase(),
      isActive: data.status === 'active',
      joinDate: new Date(data.createdAt).toISOString().split('T')[0],
      tags: Array.isArray(data.tags) ? data.tags : []
    }
  };
});
return result;
```

#### 使用 Code 节点（Python）

```python
# 支持 Python 代码执行
import json
from datetime import datetime

items = input_data
processed = []

for item in items:
    processed.append({
        'id': item['id'],
        'timestamp': datetime.now().isoformat(),
        'processed': True
    })

return processed
```

### 1.2 错误处理与重试机制

#### Try-Catch 模式

```
[HTTP Request] → [Try] → [Success Path]
                   ↓
                [Catch] → [Error Handler]
                   ↓
                [Retry Logic]
```

#### 实现重试逻辑

```javascript
// 在 Function 节点中实现重试
let retries = 0;
const maxRetries = 3;

async function executeWithRetry(fn) {
  while (retries < maxRetries) {
    try {
      return await fn();
    } catch (error) {
      retries++;
      if (retries >= maxRetries) throw error;
      await new Promise(r => setTimeout(r, 1000 * retries));
    }
  }
}
```

### 1.3 并行处理与异步操作

#### 使用 Merge 节点合并多个数据流

```
[API 1] ─┐
         ├→ [Merge] → [Process]
[API 2] ─┘
```

#### 并行执行多个 HTTP 请求

```javascript
// 使用 Promise.all 并行请求
const urls = ['url1', 'url2', 'url3'];
const requests = urls.map(url => 
  fetch(url).then(r => r.json())
);
const results = await Promise.all(requests);
return results.map(r => ({ json: r }));
```

### 1.4 工作流编排与子工作流

#### 调用子工作流

```
[Main Workflow]
      ↓
[Execute Workflow] → [Sub Workflow]
      ↓
[Continue Processing]
```

#### 工作流间通信

```javascript
// 在子工作流中接收参数
const params = $input.item.json;
const result = {
  processed: true,
  input: params,
  timestamp: new Date().toISOString()
};
return [{ json: result }];
```

---

## 自定义节点开发

### 2.1 开发环境设置

```bash
# 克隆 n8n 仓库
git clone https://github.com/n8n-io/n8n.git
cd n8n

# 安装依赖
npm install

# 启动开发环境
npm run dev
```

### 2.2 创建自定义节点

#### 节点结构

```typescript
// packages/nodes-base/nodes/MyCustom/MyCustom.node.ts
import {
  INodeType,
  INodeTypeDescription,
  IExecuteFunctions,
  INodeExecutionData,
} from 'n8n-workflow';

export class MyCustomNode implements INodeType {
  description: INodeTypeDescription = {
    displayName: 'My Custom Node',
    name: 'myCustomNode',
    group: ['transform'],
    version: 1,
    description: 'A custom node for processing data',
    defaults: {
      name: 'My Custom Node',
      color: '#772244',
    },
    inputs: ['main'],
    outputs: ['main'],
    properties: [
      {
        displayName: 'Operation',
        name: 'operation',
        type: 'options',
        options: [
          {
            name: 'Transform',
            value: 'transform',
          },
          {
            name: 'Validate',
            value: 'validate',
          },
        ],
        default: 'transform',
      },
    ],
  };

  async execute(this: IExecuteFunctions): Promise<INodeExecutionData[][]> {
    const items = this.getInputData();
    const operation = this.getNodeParameter('operation', 0) as string;

    const returnData: INodeExecutionData[] = [];

    for (let i = 0; i < items.length; i++) {
      const item = items[i];
      
      if (operation === 'transform') {
        // 处理逻辑
        returnData.push({
          json: {
            ...item.json,
            transformed: true,
          },
        });
      }
    }

    return [returnData];
  }
}
```

### 2.3 创建自定义凭证

```typescript
// packages/nodes-base/credentials/MyCustom.credentials.ts
import { ICredentialType, INodeProperties } from 'n8n-workflow';

export class MyCustomCredentials implements ICredentialType {
  name = 'myCustomApi';
  displayName = 'My Custom API';
  properties: INodeProperties[] = [
    {
      displayName: 'API Key',
      name: 'apiKey',
      type: 'string',
      typeOptions: {
        password: true,
      },
      default: '',
    },
    {
      displayName: 'API URL',
      name: 'apiUrl',
      type: 'string',
      default: 'https://api.example.com',
    },
  ];
}
```

---

## 性能优化

### 3.1 批量处理

```javascript
// 使用 Batch 节点处理大量数据
// 配置：Batch Size = 100

// 在 Function 节点中处理批次
const batchSize = 100;
const items = $input.getAll();
const batches = [];

for (let i = 0; i < items.length; i += batchSize) {
  batches.push(items.slice(i, i + batchSize));
}

return batches.map(batch => ({
  json: { items: batch, count: batch.length }
}));
```

### 3.2 缓存策略

```javascript
// 实现简单的缓存机制
const cache = {};

function getCachedData(key) {
  if (cache[key] && Date.now() - cache[key].timestamp < 3600000) {
    return cache[key].data;
  }
  return null;
}

function setCachedData(key, data) {
  cache[key] = {
    data: data,
    timestamp: Date.now()
  };
}
```

### 3.3 数据库查询优化

```javascript
// 使用索引和分页
const query = `
  SELECT * FROM users 
  WHERE status = 'active' 
  ORDER BY created_at DESC 
  LIMIT 100 OFFSET 0
`;

// 使用连接池
const pool = mysql.createPool({
  connectionLimit: 10,
  host: 'localhost',
  user: 'root',
  password: 'password',
  database: 'mydb'
});
```

---

## 企业部署

### 4.1 Docker Compose 部署

```yaml
# docker-compose.yml
version: '3.8'

services:
  n8n:
    image: docker.n8n.io/n8nio/n8n:latest
    ports:
      - "5678:5678"
    environment:
      - N8N_BASIC_AUTH_ACTIVE=true
      - N8N_BASIC_AUTH_USER=admin
      - N8N_BASIC_AUTH_PASSWORD=password
      - DB_TYPE=postgre
      - DB_POSTGRE_HOST=postgres
      - DB_POSTGRE_PORT=5432
      - DB_POSTGRE_DATABASE=n8n
      - DB_POSTGRE_USER=n8n
      - DB_POSTGRE_PASSWORD=n8n_password
    volumes:
      - n8n_data:/home/node/.n8n
    depends_on:
      - postgres

  postgres:
    image: postgres:13
    environment:
      - POSTGRES_DB=n8n
      - POSTGRES_USER=n8n
      - POSTGRES_PASSWORD=n8n_password
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  n8n_data:
  postgres_data:
```

### 4.2 Kubernetes 部署

```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: n8n
spec:
  replicas: 2
  selector:
    matchLabels:
      app: n8n
  template:
    metadata:
      labels:
        app: n8n
    spec:
      containers:
      - name: n8n
        image: docker.n8n.io/n8nio/n8n:latest
        ports:
        - containerPort: 5678
        env:
        - name: DB_TYPE
          value: "postgre"
        - name: DB_POSTGRE_HOST
          value: "postgres-service"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

### 4.3 监控与日志

```javascript
// 集成 ELK Stack
const winston = require('winston');

const logger = winston.createLogger({
  level: 'info',
  format: winston.format.json(),
  transports: [
    new winston.transports.File({ filename: 'error.log', level: 'error' }),
    new winston.transports.File({ filename: 'combined.log' })
  ]
});

logger.info('Workflow executed', {
  workflowId: 'workflow-123',
  status: 'success',
  duration: 1234
});
```

---

## 实战案例

### 5.1 案例：电商订单处理系统

```
[Webhook: 新订单] 
    ↓
[验证订单数据]
    ↓
[保存到数据库]
    ↓
[并行处理]
    ├→ [发送确认邮件]
    ├→ [更新库存]
    └→ [发送 Slack 通知]
    ↓
[返回确认]
```

### 5.2 案例：数据同步工作流

```
[Source API] → [Transform] → [Target DB]
                    ↓
              [Error Handler]
                    ↓
              [Retry Logic]
```

### 5.3 案例：AI 驱动的内容生成

```
[Webhook: 内容请求]
    ↓
[调用 OpenAI API]
    ↓
[处理响应]
    ↓
[保存到数据库]
    ↓
[发送通知]
```

---

## 🔗 相关资源

- [n8n 官方文档](https://docs.n8n.io)
- [节点开发指南](https://docs.n8n.io/integrations/creating-nodes/)
- [API 参考](https://docs.n8n.io/api/)
- [社区论坛](https://community.n8n.io)

---

**继续深入学习，成为 n8n 大师！🚀**

