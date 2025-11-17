# n8n 快速开始指南

欢迎！这个指南将帮助你在 5 分钟内创建第一个 n8n 工作流。

---

## ⚡ 5 分钟快速开始

### 第 1 步：安装 n8n（1 分钟）

```bash
# 最简单的方式 - 使用 npx
npx n8n
```

等待安装完成，你会看到：
```
n8n ready on, http://localhost:5678
```

### 第 2 步：打开 Web 界面（1 分钟）

在浏览器中打开：`http://localhost:5678`

你会看到 n8n 的主界面。

### 第 3 步：创建第一个工作流（3 分钟）

#### 3.1 创建新工作流
- 点击"New Workflow"
- 输入名称：`My First Workflow`
- 点击"Create"

#### 3.2 添加 Webhook 节点
1. 在左侧节点库中搜索"Webhook"
2. 拖拽 Webhook 节点到编辑区
3. 点击 Webhook 节点
4. 在右侧配置面板中，复制 Webhook URL

#### 3.3 添加 Slack 节点
1. 搜索"Slack"
2. 拖拽 Slack 节点到编辑区
3. 连接 Webhook 节点到 Slack 节点
4. 配置 Slack 凭证（需要 Slack 账户）

#### 3.4 测试工作流
1. 点击"Test"按钮
2. 使用 curl 发送测试请求：
```bash
curl -X POST http://localhost:5678/webhook/test \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello n8n!"}'
```

3. 查看 Slack 是否收到消息

#### 3.5 激活工作流
- 点击绿色的"Activate"按钮
- 工作流现在已激活！

---

## 📚 接下来学什么？

### 如果你是完全初学者
👉 阅读 **n8n_tutorial_beginner.md**
- 了解基本概念
- 学习节点类型
- 掌握数据映射

**预计时间**：1-2 周

### 如果你想看实战项目
👉 查看 **n8n_practical_projects.md**
- GitHub 问题监控
- 自动化内容发布
- 数据爬取与处理
- CRM 集成
- AI 客服机器人
- 数据备份系统

**预计时间**：按项目而定

### 如果你遇到问题
👉 查看 **TROUBLESHOOTING.md**
- 快速诊断
- 常见错误解决
- 调试技巧

### 如果你想学习最佳实践
👉 查看 **BEST_PRACTICES.md**
- 工作流设计
- 代码质量
- 安全性
- 性能优化

### 如果你有常见问题
👉 查看 **FAQ.md**
- 25+ 常见问题
- 快速答案

---

## 🎯 学习路径建议

### 路径 A：完全初学者（推荐）
```
1. 完成本快速开始指南 (5 分钟)
   ↓
2. 阅读 n8n_tutorial_beginner.md (3-5 小时)
   ↓
3. 完成 n8n_practical_projects.md 中的初级项目 (2-3 小时)
   ↓
4. 参考 n8n_quick_reference.md 快速查阅 (随时)
   ↓
5. 遇到问题查看 TROUBLESHOOTING.md (随时)
```

### 路径 B：有编程基础
```
1. 快速浏览 n8n_tutorial_beginner.md (30 分钟)
   ↓
2. 直接学习 n8n_tutorial_advanced.md (2-3 小时)
   ↓
3. 完成 n8n_practical_projects.md 中的高级项目 (3-5 小时)
```

### 路径 C：快速上手
```
1. 完成本快速开始指南 (5 分钟)
   ↓
2. 选择感兴趣的项目 (n8n_practical_projects.md)
   ↓
3. 遇到问题时查阅相关文档
```

---

## 💡 常见问题

### Q: 如何停止 n8n？
A: 在终端按 `Ctrl+C`

### Q: 如何重新启动 n8n？
A: 再次运行 `npx n8n`

### Q: 如何修改端口？
A: 使用环境变量：
```bash
N8N_PORT=3000 npx n8n
```

### Q: 如何使用 Docker？
A: 
```bash
docker run -it --rm --name n8n -p 5678:5678 docker.n8n.io/n8nio/n8n
```

### Q: 工作流不执行怎么办？
A: 查看 TROUBLESHOOTING.md 中的"工作流不执行"部分

### Q: 如何保存工作流？
A: n8n 会自动保存，你也可以导出：
```bash
n8n export:workflow --id=workflow_id
```

---

## 🔗 重要链接

### 官方资源
- [官方文档](https://docs.n8n.io)
- [集成列表](https://n8n.io/integrations)
- [工作流模板](https://n8n.io/workflows)

### 社区资源
- [社区论坛](https://community.n8n.io)
- [GitHub](https://github.com/n8n-io/n8n)
- [YouTube](https://youtube.com/@n8n_io)

### 本教程资源
- [完整索引](./INDEX.md)
- [入门教程](./n8n_tutorial_beginner.md)
- [快速参考](./n8n_quick_reference.md)
- [常见问题](./FAQ.md)
- [故障排查](./TROUBLESHOOTING.md)

---

## 🎓 下一步

现在你已经：
- ✅ 安装了 n8n
- ✅ 创建了第一个工作流
- ✅ 测试了工作流

**接下来**：
1. 选择上面的学习路径
2. 阅读相应的教程
3. 创建更复杂的工作流
4. 加入社区分享你的项目

---

## 🚀 祝贺！

你已经开始了 n8n 的学习之旅！

**记住**：
- 从简单开始
- 边学边练
- 不要害怕犯错
- 查阅文档
- 加入社区

**祝你学习愉快！🎉**

---

**最后更新**：2025-10-23
**版本**：1.0

