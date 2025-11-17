# n8n 工作流自动化 - 从入门到精通教程

## 📚 目录
1. [第一部分：入门基础](#第一部分入门基础)
2. [第二部分：核心概念](#第二部分核心概念)
3. [第三部分：实战项目](#第三部分实战项目)
4. [第四部分：进阶技巧](#第四部分进阶技巧)
5. [第五部分：精通阶段](#第五部分精通阶段)

---

## 第一部分：入门基础

### 1.1 什么是n8n？

**n8n** (nodemation) 是一个开源的工作流自动化平台，具有以下特点：

- **Fair-Code 许可证**：源代码可见，可自托管
- **400+ 集成**：支持与各种第三方服务集成
- **代码与无代码结合**：既可视化构建，也可编写代码
- **AI 原生**：支持 LangChain 和 AI 工作流
- **企业级**：支持 SSO、权限管理、空气隙部署

### 1.2 安装与启动

#### 方式一：使用 npx（推荐快速体验）
```bash
npx n8n
```

#### 方式二：使用 Docker
```bash
# 创建数据卷
docker volume create n8n_data

# 运行容器
docker run -it --rm --name n8n \
  -p 5678:5678 \
  -v n8n_data:/home/node/.n8n \
  docker.n8n.io/n8nio/n8n
```

#### 方式三：使用 npm 全局安装
```bash
npm install -g n8n
n8n
```

启动后访问：`http://localhost:5678`

### 1.3 界面导览

n8n 编辑器主要包含以下区域：

```
┌─────────────────────────────────────────────────┐
│  工具栏（保存、执行、调试）                      │
├──────────────┬──────────────────────────────────┤
│              │                                  │
│  节点库      │      工作流编辑区                │
│  (左侧)      │      (中央)                      │
│              │                                  │
├──────────────┼──────────────────────────────────┤
│              │  执行结果/日志                   │
│              │  (底部)                         │
└──────────────┴──────────────────────────────────┘
```

### 1.4 核心术语

| 术语 | 说明 |
|------|------|
| **Node** | 工作流中的单个操作单元 |
| **Workflow** | 由多个节点连接而成的自动化流程 |
| **Trigger** | 触发工作流执行的事件 |
| **Connection** | 节点之间的数据流连接 |
| **Execution** | 工作流的一次运行 |
| **Data** | 在节点间传递的信息 |

---

## 第二部分：核心概念

### 2.1 节点类型

#### 触发节点 (Trigger Nodes)
启动工作流的节点：
- **Webhook**：通过 HTTP 请求触发
- **Schedule**：按时间表触发
- **Polling**：定期检查数据源

#### 操作节点 (Action Nodes)
执行具体操作：
- **HTTP Request**：发送 HTTP 请求
- **Database**：数据库操作
- **Email**：发送邮件
- **Slack**：发送 Slack 消息

#### 转换节点 (Transform Nodes)
处理和转换数据：
- **Function**：执行 JavaScript 代码
- **Set**：设置变量
- **Merge**：合并数据
- **Split**：分割数据

### 2.2 数据流与映射

n8n 使用 JSON 格式传递数据。每个节点的输出成为下一个节点的输入。

**示例：**
```
[Webhook] → [Function] → [HTTP Request] → [Slack]
   ↓          ↓            ↓               ↓
  JSON      处理数据      发送请求       发送消息
```

### 2.3 表达式与变量

在 n8n 中使用表达式访问数据：

```javascript
// 访问前一个节点的输出
{{ $node["Node Name"].json.fieldName }}

// 访问环境变量
{{ $env.VARIABLE_NAME }}

// 访问工作流变量
{{ $workflow.name }}

// 访问当前节点的输入
{{ $input.item.json.fieldName }}
```

### 2.4 错误处理

n8n 提供多种错误处理方式：

- **Try-Catch**：捕获错误并继续
- **Error Output**：处理错误分支
- **Retry**：失败重试
- **Conditional**：条件判断

---

## 第三部分：实战项目

### 项目 1：简单的 Webhook 到 Slack 通知

**目标**：接收 Webhook 请求，发送 Slack 消息

**步骤**：
1. 添加 **Webhook** 节点（POST 方法）
2. 添加 **Slack** 节点
3. 配置 Slack 连接和消息内容
4. 测试工作流

### 项目 2：定时任务 - 每日数据汇总

**目标**：每天早上 9 点从 API 获取数据并发送邮件

**步骤**：
1. 添加 **Schedule** 节点（每天 9:00）
2. 添加 **HTTP Request** 节点（GET 请求）
3. 添加 **Function** 节点（处理数据）
4. 添加 **Email** 节点（发送邮件）

### 项目 3：数据库同步工作流

**目标**：监听 Webhook，将数据保存到数据库

**步骤**：
1. 添加 **Webhook** 节点
2. 添加 **Database** 节点（INSERT）
3. 添加 **HTTP Request** 节点（返回确认）

---

## 第四部分：进阶技巧

### 4.1 使用 Function 节点编写代码

Function 节点支持 JavaScript，可以进行复杂的数据处理：

```javascript
// 示例：处理数据并返回
return [
  {
    json: {
      name: $input.item.json.firstName + ' ' + $input.item.json.lastName,
      email: $input.item.json.email.toLowerCase(),
      timestamp: new Date().toISOString()
    }
  }
];
```

#### 常见 Function 节点模式

**模式 1：单项处理**
```javascript
// 处理单个输入项
const item = $input.item.json;
return [{
  json: {
    processed: true,
    original: item,
    timestamp: new Date().toISOString()
  }
}];
```

**模式 2：批量处理**
```javascript
// 处理所有输入项
const items = $input.getAll();
return items.map(item => ({
  json: {
    ...item.json,
    processed: true
  }
}));
```

**模式 3：条件处理**
```javascript
// 根据条件处理数据
const item = $input.item.json;
if (item.status === 'active') {
  return [{
    json: {
      ...item,
      action: 'process'
    }
  }];
} else {
  return [{
    json: {
      ...item,
      action: 'skip'
    }
  }];
}
```

**模式 4：数据聚合**
```javascript
// 聚合多个项
const items = $input.getAll();
const summary = {
  total: items.length,
  items: items.map(i => i.json),
  timestamp: new Date().toISOString()
};
return [{ json: summary }];
```

### 4.2 条件分支与循环

使用 **If** 节点创建条件分支：
```
[Webhook] → [If] → [Branch A]
              ↓
           [Branch B]
```

使用 **Loop** 节点处理数组数据。

### 4.3 工作流变量与状态管理

- 使用 **Set** 节点存储变量
- 在后续节点中引用：`{{ $workflow.variables.variableName }}`

### 4.4 API 集成最佳实践

- 使用 **HTTP Request** 节点
- 配置认证（API Key、OAuth、Basic Auth）
- 处理速率限制和重试
- 验证响应数据

---

## 第五部分：精通阶段

### 5.1 自定义节点开发

创建自定义节点以扩展 n8n 功能：

```bash
# 克隆 n8n 仓库
git clone https://github.com/n8n-io/n8n.git

# 创建自定义节点
npm run dev
```

### 5.2 性能优化

- 使用 **Batch** 处理大量数据
- 实现缓存机制
- 优化 API 调用
- 监控执行时间

### 5.3 安全最佳实践

- 使用环境变量存储敏感信息
- 启用 SSL/TLS
- 实现访问控制
- 定期审计工作流

### 5.4 企业部署

- **自托管**：Docker Compose 部署
- **Kubernetes**：容器编排
- **监控与日志**：集成 ELK Stack
- **备份与恢复**：定期备份工作流

---

## 📚 学习资源

### 官方资源
- 📖 [官方文档](https://docs.n8n.io)
- 🔧 [集成列表](https://n8n.io/integrations)
- 💡 [工作流模板](https://n8n.io/workflows)
- 🤖 [AI & LangChain 指南](https://docs.n8n.io/advanced-ai/)

### 社区资源
- 👥 [社区论坛](https://community.n8n.io)
- 📖 [社区教程](https://community.n8n.io/c/tutorials/28)
- 🐙 [GitHub 仓库](https://github.com/n8n-io/n8n)

### 推荐学习路径

```
1. 安装 n8n
   ↓
2. 创建第一个 Webhook 工作流
   ↓
3. 学习数据映射和表达式
   ↓
4. 实现 API 集成
   ↓
5. 掌握 Function 节点编程
   ↓
6. 构建复杂的多步骤工作流
   ↓
7. 学习错误处理和日志
   ↓
8. 部署到生产环境
   ↓
9. 开发自定义节点
   ↓
10. 成为 n8n 专家！
```

---

## 第六部分：常见错误与解决方案

### 6.1 数据映射错误

**错误**：`Cannot read property 'json' of undefined`

**原因**：节点名称拼写错误或节点未执行

**解决方案**：
```javascript
// ❌ 错误
{{ $node["Webhook Node"].json.data }}

// ✅ 正确 - 检查节点名称
{{ $node["Webhook"].json.data }}

// ✅ 安全方式 - 添加默认值
{{ $node["Webhook"]?.json?.data || 'default' }}
```

### 6.2 表达式语法错误

**错误**：`Expression is not valid`

**原因**：表达式语法不正确

**解决方案**：
```javascript
// ❌ 错误 - 缺少引号
{{ $node[Webhook].json.data }}

// ✅ 正确
{{ $node["Webhook"].json.data }}

// ❌ 错误 - 混淆了 JSON 和字符串
{{ $node["Webhook"].json.data.toUpperCase() }}  // 如果 data 是对象

// ✅ 正确
{{ $node["Webhook"].json.name.toUpperCase() }}  // 如果 name 是字符串
```

### 6.3 工作流不执行

**原因**：
1. 触发节点未正确配置
2. 工作流未激活
3. 触发条件不满足

**解决方案**：
```
1. 检查工作流状态 - 确保已激活（绿色按钮）
2. 检查触发节点 - Webhook 路径、Schedule 时间等
3. 查看执行日志 - 点击"Executions"查看历史
4. 手动测试 - 使用"Test"按钮测试工作流
```

### 6.4 API 请求失败

**错误**：`401 Unauthorized` 或 `403 Forbidden`

**原因**：认证信息不正确

**解决方案**：
```javascript
// 检查 API Key
{{ $env.API_KEY }}

// 检查 Authorization Header
Authorization: Bearer {{ $env.API_TOKEN }}

// 检查基本认证
Username: {{ $env.API_USER }}
Password: {{ $env.API_PASSWORD }}
```

### 6.5 性能问题

**症状**：工作流执行缓慢

**解决方案**：
```javascript
// 1. 减少数据量
return $input.getAll().slice(0, 100);  // 只处理前 100 条

// 2. 优化循环
// ❌ 低效 - 多次 API 调用
for (let i = 0; i < items.length; i++) {
  await fetch(url + items[i].id);
}

// ✅ 高效 - 批量处理
const results = await Promise.all(
  items.map(item => fetch(url + item.id))
);

// 3. 使用缓存
const cache = {};
function getData(key) {
  if (cache[key]) return cache[key];
  // 获取数据...
  cache[key] = data;
  return data;
}
```

---

## 第七部分：实践练习

### 练习 1：数据转换

**任务**：将以下数据转换为指定格式

**输入**：
```json
{
  "first_name": "john",
  "last_name": "doe",
  "email_address": "john@example.com"
}
```

**期望输出**：
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "created_at": "2025-10-23T10:00:00Z"
}
```

**解决方案**：
```javascript
const item = $input.item.json;
return [{
  json: {
    name: item.first_name.charAt(0).toUpperCase() +
          item.first_name.slice(1) + ' ' +
          item.last_name.charAt(0).toUpperCase() +
          item.last_name.slice(1),
    email: item.email_address,
    created_at: new Date().toISOString()
  }
}];
```

### 练习 2：条件判断

**任务**：根据年龄判断是否成年

**输入**：
```json
{
  "name": "Alice",
  "age": 25
}
```

**期望输出**：
```json
{
  "name": "Alice",
  "age": 25,
  "is_adult": true,
  "category": "adult"
}
```

**解决方案**：
```javascript
const item = $input.item.json;
return [{
  json: {
    ...item,
    is_adult: item.age >= 18,
    category: item.age >= 18 ? 'adult' : 'minor'
  }
}];
```

### 练习 3：数据过滤

**任务**：过滤出活跃用户

**输入**：
```json
[
  { "id": 1, "name": "User1", "status": "active" },
  { "id": 2, "name": "User2", "status": "inactive" },
  { "id": 3, "name": "User3", "status": "active" }
]
```

**期望输出**：只返回 active 用户

**解决方案**：
```javascript
return $input.getAll()
  .filter(item => item.json.status === 'active')
  .map(item => ({ json: item.json }));
```

---

## 🎯 常见问题 (FAQ)

**Q: n8n 与 Zapier 的区别？**
A: n8n 是开源的，可自托管，提供更多代码控制，而 Zapier 是 SaaS 服务。

**Q: 如何处理大量数据？**
A: 使用 Batch 节点、分页、缓存和异步处理。

**Q: 支持哪些数据库？**
A: MySQL、PostgreSQL、MongoDB、SQLite 等。

**Q: 如何保护敏感信息？**
A: 使用环境变量、加密凭证、SSL/TLS。

**Q: 如何调试工作流？**
A: 使用执行历史查看日志、使用 console.log 输出调试信息、单独测试节点。

**Q: 工作流执行失败怎么办？**
A: 查看执行日志、检查错误信息、验证数据映射、测试 API 连接。

---

## 📞 获取帮助

- 🐛 [报告 Bug](https://github.com/n8n-io/n8n/issues)
- 💬 [社区讨论](https://community.n8n.io)
- 📧 [企业支持](mailto:license@n8n.io)
- 📚 [官方文档](https://docs.n8n.io)

---

**祝你学习愉快！🚀**

