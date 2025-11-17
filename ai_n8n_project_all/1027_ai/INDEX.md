# n8n 教程完整索引

快速查找你需要的内容！

---

## 🔍 按主题查找

### 基础概念
| 主题 | 文件 | 位置 |
|------|------|------|
| n8n 是什么 | n8n_tutorial_beginner.md | 第一部分 1.1 |
| 安装与启动 | n8n_tutorial_beginner.md | 第一部分 1.2 |
| 界面导览 | n8n_tutorial_beginner.md | 第一部分 1.3 |
| 核心术语 | n8n_tutorial_beginner.md | 第一部分 1.4 |
| 节点类型 | n8n_tutorial_beginner.md | 第二部分 2.1 |
| 数据流 | n8n_tutorial_beginner.md | 第二部分 2.2 |
| 表达式 | n8n_tutorial_beginner.md | 第二部分 2.3 |
| 错误处理 | n8n_tutorial_beginner.md | 第二部分 2.4 |

### 实战项目
| 项目 | 文件 | 难度 |
|------|------|------|
| Webhook 到 Slack | n8n_tutorial_beginner.md | ⭐ 初级 |
| 定时任务 | n8n_tutorial_beginner.md | ⭐ 初级 |
| 数据库同步 | n8n_tutorial_beginner.md | ⭐ 初级 |
| GitHub 问题监控 | n8n_practical_projects.md | ⭐⭐ 中级 |
| 自动化内容发布 | n8n_practical_projects.md | ⭐⭐ 中级 |
| 数据爬取与处理 | n8n_practical_projects.md | ⭐⭐ 中级 |
| CRM 集成系统 | n8n_practical_projects.md | ⭐⭐⭐ 高级 |
| AI 客服机器人 | n8n_practical_projects.md | ⭐⭐⭐ 高级 |

### 高级技巧
| 主题 | 文件 | 位置 |
|------|------|------|
| 复杂数据转换 | n8n_tutorial_advanced.md | 高级工作流 1.1 |
| 错误处理与重试 | n8n_tutorial_advanced.md | 高级工作流 1.2 |
| 并行处理 | n8n_tutorial_advanced.md | 高级工作流 1.3 |
| 工作流编排 | n8n_tutorial_advanced.md | 高级工作流 1.4 |
| 自定义节点开发 | n8n_tutorial_advanced.md | 自定义节点 2.1-2.3 |
| 性能优化 | n8n_tutorial_advanced.md | 性能优化 3.1-3.3 |
| 企业部署 | n8n_tutorial_advanced.md | 企业部署 4.1-4.3 |

### 代码示例
| 类型 | 文件 | 位置 |
|------|------|------|
| Function 基础 | n8n_quick_reference.md | 常用代码片段 |
| 数据转换 | n8n_quick_reference.md | 常用代码片段 |
| 数据过滤 | n8n_quick_reference.md | 常用代码片段 |
| 数据聚合 | n8n_quick_reference.md | 常用代码片段 |
| 错误处理 | n8n_quick_reference.md | 常用代码片段 |
| 复杂转换 | n8n_tutorial_advanced.md | 高级工作流 1.1 |
| Python 代码 | n8n_tutorial_advanced.md | 高级工作流 1.1 |
| 重试逻辑 | n8n_tutorial_advanced.md | 高级工作流 1.2 |

### 表达式与变量
| 表达式 | 说明 | 文件 |
|--------|------|------|
| `$node["Name"].json.field` | 访问节点输出 | n8n_quick_reference.md |
| `$input.item.json.field` | 访问当前输入 | n8n_quick_reference.md |
| `$env.VARIABLE` | 环境变量 | n8n_quick_reference.md |
| `$workflow.name` | 工作流信息 | n8n_quick_reference.md |
| `$execution.id` | 执行信息 | n8n_quick_reference.md |

### 节点速查
| 节点 | 用途 | 文件 |
|------|------|------|
| Webhook | HTTP 触发 | n8n_quick_reference.md |
| Schedule | 定时触发 | n8n_quick_reference.md |
| HTTP Request | API 调用 | n8n_quick_reference.md |
| Database | 数据库操作 | n8n_quick_reference.md |
| Function | JavaScript 代码 | n8n_quick_reference.md |
| Set | 设置变量 | n8n_quick_reference.md |
| If | 条件分支 | n8n_quick_reference.md |
| Merge | 合并数据 | n8n_quick_reference.md |

### 集成与认证
| 主题 | 文件 | 位置 |
|------|------|------|
| API Key 认证 | n8n_quick_reference.md | 认证配置 |
| Basic Auth | n8n_quick_reference.md | 认证配置 |
| OAuth 2.0 | n8n_quick_reference.md | 认证配置 |
| 自定义 Header | n8n_quick_reference.md | 认证配置 |
| 常用集成 | n8n_quick_reference.md | 常用集成 |

### 部署与运维
| 主题 | 文件 | 位置 |
|------|------|------|
| Docker 部署 | n8n_tutorial_advanced.md | 企业部署 4.1 |
| Docker Compose | n8n_tutorial_advanced.md | 企业部署 4.1 |
| Kubernetes | n8n_tutorial_advanced.md | 企业部署 4.2 |
| 监控与日志 | n8n_tutorial_advanced.md | 企业部署 4.3 |

---

## 📚 按学习阶段查找

### 初级（1-2 周）
- 📖 主教程：`n8n_tutorial_beginner.md`
- 🎯 项目：前 3 个初级项目
- 📋 参考：`n8n_quick_reference.md`

### 中级（2-4 周）
- 📖 主教程：`n8n_tutorial_beginner.md` 第四部分
- 🎯 项目：`n8n_practical_projects.md` 中级项目
- 📋 参考：`n8n_quick_reference.md`

### 高级（4-8 周）
- 📖 主教程：`n8n_tutorial_advanced.md`
- 🎯 项目：`n8n_practical_projects.md` 高级项目
- 📋 参考：`n8n_quick_reference.md`

### 精通（8 周+）
- 📖 主教程：`n8n_tutorial_advanced.md` 全部
- 🎯 项目：自定义项目
- 📋 参考：官方文档

---

## 🔗 快速导航

### 我想...

#### 快速开始
→ 查看 `n8n_quick_reference.md` 的"快速启动"部分

#### 学习基础
→ 阅读 `n8n_tutorial_beginner.md` 第一部分

#### 创建第一个工作流
→ 查看 `n8n_tutorial_beginner.md` 第三部分项目 1

#### 学习数据处理
→ 查看 `n8n_tutorial_beginner.md` 第二部分 2.2-2.3

#### 编写 Function 代码
→ 查看 `n8n_quick_reference.md` 的"Function 节点代码片段"

#### 集成 API
→ 查看 `n8n_practical_projects.md` 的相关项目

#### 优化性能
→ 查看 `n8n_tutorial_advanced.md` 第三部分

#### 部署到生产
→ 查看 `n8n_tutorial_advanced.md` 第四部分

#### 开发自定义节点
→ 查看 `n8n_tutorial_advanced.md` 第二部分

#### 处理错误
→ 查看 `n8n_tutorial_beginner.md` 第二部分 2.4 或 `TROUBLESHOOTING.md`

#### 调试工作流
→ 查看 `n8n_quick_reference.md` 的"调试技巧"或 `TROUBLESHOOTING.md`

#### 查找代码示例
→ 查看 `n8n_quick_reference.md` 或 `n8n_practical_projects.md`

#### 遇到常见问题
→ 查看 `FAQ.md`

#### 学习最佳实践
→ 查看 `BEST_PRACTICES.md`

#### 快速排查问题
→ 查看 `TROUBLESHOOTING.md`

---

## 📊 内容统计

| 文件 | 行数 | 代码示例 | 项目 |
|------|------|---------|------|
| n8n_tutorial_beginner.md | ~600 | 20+ | 3 |
| n8n_tutorial_advanced.md | ~480 | 15+ | 3 |
| n8n_practical_projects.md | ~500 | 25+ | 6 |
| n8n_quick_reference.md | ~375 | 30+ | - |
| n8n_learning_roadmap.md | ~348 | - | - |
| FAQ.md | ~300 | - | - |
| BEST_PRACTICES.md | ~300 | 20+ | - |
| TROUBLESHOOTING.md | ~300 | 15+ | - |
| README.md | ~322 | - | - |
| INDEX.md | 本文件 | - | - |

**总计**：3500+ 行内容，125+ 代码示例，9 个完整项目

---

## 🎯 按难度查找

### ⭐ 初级（适合完全初学者）
- n8n_tutorial_beginner.md 全部
- n8n_practical_projects.md 前 3 个项目
- n8n_quick_reference.md 基础部分

### ⭐⭐ 中级（有基础的用户）
- n8n_tutorial_beginner.md 第四部分
- n8n_tutorial_advanced.md 前两部分
- n8n_practical_projects.md 中间 2 个项目

### ⭐⭐⭐ 高级（有经验的用户）
- n8n_tutorial_advanced.md 全部
- n8n_practical_projects.md 后 2 个项目
- 官方文档深入学习

---

## 💡 常见问题快速查找

| 问题 | 答案位置 |
|------|---------|
| 如何安装 n8n？ | n8n_tutorial_beginner.md 1.2 |
| 什么是节点？ | n8n_tutorial_beginner.md 1.4 |
| 如何创建工作流？ | n8n_tutorial_beginner.md 第三部分 |
| 如何映射数据？ | n8n_tutorial_beginner.md 2.2 |
| 如何使用表达式？ | n8n_tutorial_beginner.md 2.3 |
| 如何处理错误？ | n8n_tutorial_beginner.md 2.4 |
| 如何编写代码？ | n8n_quick_reference.md 代码片段 |
| 如何集成 API？ | n8n_practical_projects.md |
| 如何优化性能？ | n8n_tutorial_advanced.md 3 |
| 如何部署？ | n8n_tutorial_advanced.md 4 |

---

## 📖 推荐阅读顺序

### 第一周
1. README.md - 了解教程结构
2. n8n_tutorial_beginner.md 第一部分 - 基础概念
3. n8n_quick_reference.md - 快速参考

### 第二周
1. n8n_tutorial_beginner.md 第二部分 - 核心概念
2. n8n_tutorial_beginner.md 第三部分 - 实战项目
3. n8n_practical_projects.md 前 3 个项目

### 第三周
1. n8n_tutorial_beginner.md 第四部分 - 进阶技巧
2. n8n_tutorial_advanced.md 前两部分
3. n8n_practical_projects.md 中级项目

### 第四周+
1. n8n_tutorial_advanced.md 全部
2. n8n_practical_projects.md 高级项目
3. n8n_learning_roadmap.md - 规划后续学习

---

## 🔗 外部资源链接

### 官方资源
- [官方文档](https://docs.n8n.io)
- [集成列表](https://n8n.io/integrations)
- [工作流模板](https://n8n.io/workflows)
- [GitHub 仓库](https://github.com/n8n-io/n8n)

### 社区资源
- [社区论坛](https://community.n8n.io)
- [社区教程](https://community.n8n.io/c/tutorials/28)
- [YouTube 频道](https://youtube.com/@n8n_io)
- [Discord 社区](https://discord.gg/n8n)

---

## 📝 使用提示

1. **书签此页面**：方便快速查找
2. **Ctrl+F 搜索**：快速定位内容
3. **按顺序学习**：不要跳过基础
4. **边学边练**：理论结合实践
5. **记录笔记**：便于复习

---

**最后更新**：2025-10-23
**版本**：1.1

