# Spring Boot 3.x 系统学习项目

> 从 Spring Boot 2.5.15 到 3.x 的完整学习指南

## 📚 项目概述

本项目旨在帮助有 Spring Boot 2.5.15 使用经验的开发者系统学习 Spring Boot 3.x 的新特性、变更和最佳实践。

### 🎯 学习重点

1. **迁移指南**（最高优先级）- 从 Spring Boot 2.5.15 到 3.x 的完整迁移策略
2. **虚拟线程**（性能优化）- Java 21 虚拟线程在 Spring Boot 中的应用
3. **Docker Compose**（开发体验）- 本地开发环境自动化

### 📖 学习方式

- **70% 详细教程文档** - 深入的原理解析和最佳实践
- **30% 可执行代码示例** - 实际可运行的示例项目

### 🎓 深度级别

**深度专精级别** - 包含所有特性、原理分析和性能调优

---

## 📂 项目结构

```
springboot3-learning/
├── docs/                                    # 📚 教程文档
│   ├── 01-migration-guide/                 # ✅ 迁移指南（已完成）
│   │   ├── 01-迁移策略总览.md
│   │   ├── 02-Java 17 升级指南.md
│   │   ├── 03-Jakarta EE 迁移指南.md
│   │   ├── 04-依赖升级指南.md
│   │   ├── 05-Spring Security 6 迁移指南.md
│   │   ├── 06-配置属性迁移对照表.md
│   │   └── 07-常见问题FAQ.md
│   ├── 02-virtual-threads/                 # 🚧 虚拟线程（待开发）
│   ├── 03-docker-compose/                  # 🚧 Docker Compose（待开发）
│   └── 04-other-features/                  # 🚧 其他特性（待开发）
│
├── examples/                                # 💻 代码示例
│   └── migration-demo/                     # 🚧 迁移示例（待开发）
│
├── migration-tools/                         # 🛠️ 迁移工具
│
├── Spring Boot 3.x 学习项目需求说明书.md   # 📋 需求文档
└── README.md                                # 📖 本文件
```

---

## 🚀 快速开始

### 第一阶段：迁移指南（✅ 已完成）

#### 📚 文档列表

1. **[迁移策略总览](./docs/01-migration-guide/01-迁移策略总览.md)**
   - 为什么要迁移到 Spring Boot 3.x
   - 完整的迁移路线图
   - 复杂度评估和风险分析
   - 分步迁移策略

2. **[Java 17 升级指南](./docs/01-migration-guide/02-Java%2017%20升级指南.md)**
   - Java 9-17 新特性详解
   - Records、Sealed Classes、Pattern Matching
   - Text Blocks、Switch 表达式
   - 升级步骤和配置

3. **[Jakarta EE 迁移指南](./docs/01-migration-guide/03-Jakarta%20EE%20迁移指南.md)**
   - javax.* 到 jakarta.* 包名迁移
   - 使用 OpenRewrite 自动化迁移
   - 详细的代码迁移示例
   - 第三方依赖处理

4. **[依赖升级指南](./docs/01-migration-guide/04-依赖升级指南.md)**
   - 核心依赖版本对照表
   - Hibernate 6.x、MyBatis 3.x 升级
   - Swagger 迁移到 SpringDoc
   - Sleuth 迁移到 Micrometer Tracing

5. **[Spring Security 6 迁移指南](./docs/01-migration-guide/05-Spring%20Security%206%20迁移指南.md)**
   - WebSecurityConfigurerAdapter 废弃
   - Lambda DSL 配置风格
   - 方法安全配置变更
   - JWT、OAuth2 配置示例

6. **[配置属性迁移对照表](./docs/01-migration-guide/06-配置属性迁移对照表.md)**
   - 废弃和移除的配置属性
   - 新增的配置属性
   - 完整的配置对照表
   - 使用 Properties Migrator 工具

7. **[常见问题 FAQ](./docs/01-migration-guide/07-常见问题FAQ.md)**
   - 编译和构建问题
   - 运行时问题
   - 测试问题
   - 依赖、Security、数据库问题

#### 🎯 学习路径

**推荐阅读顺序**：
```
01-迁移策略总览.md
    ↓
02-Java 17 升级指南.md
    ↓
03-Jakarta EE 迁移指南.md
    ↓
04-依赖升级指南.md
    ↓
05-Spring Security 6 迁移指南.md
    ↓
06-配置属性迁移对照表.md
    ↓
07-常见问题FAQ.md
```

---

## 📅 开发进度

### ✅ 已完成

- [x] **第一阶段：迁移指南**
  - [x] 迁移策略总览文档
  - [x] Java 17 升级指南
  - [x] Jakarta EE 迁移指南
  - [x] 依赖升级指南
  - [x] Spring Security 6 迁移指南
  - [x] 配置属性迁移对照表
  - [x] 常见问题 FAQ

### 🚧 进行中

- [ ] **第一阶段：迁移指南（代码示例）**
  - [ ] Spring Boot 2.5.15 示例项目
  - [ ] Spring Boot 3.x 示例项目
  - [ ] 迁移前后对比

### 📋 待开发

- [ ] **第二阶段：虚拟线程深度解析**
  - [ ] Java 21 虚拟线程原理
  - [ ] Spring Boot 3.2+ 集成
  - [ ] 性能优化和最佳实践
  - [ ] 高并发示例项目

- [ ] **第三阶段：Docker Compose 开发体验**
  - [ ] Spring Boot 3.1+ Docker Compose 支持
  - [ ] 本地开发环境自动化
  - [ ] 完整的微服务开发环境示例

- [ ] **第四阶段：其他核心特性**
  - [ ] GraalVM Native Image
  - [ ] 可观测性（Micrometer Tracing）
  - [ ] RestClient
  - [ ] 其他新特性

- [ ] **第五阶段：综合实战项目**
  - [ ] 微服务完整案例
  - [ ] 整合所有学习的特性

---

## 🎓 核心知识点

### Spring Boot 3.0 核心变更

| 变更点 | 说明 | 影响 |
|--------|------|------|
| **Java 17** | 最低要求 | 必须升级 |
| **Jakarta EE** | javax.* → jakarta.* | 包名全面变更 |
| **Spring Framework 6** | 核心框架升级 | API 变更 |
| **Spring Security 6** | 安全框架重构 | 配置方式变更 |
| **Hibernate 6** | JPA 实现升级 | Criteria API 变更 |
| **Native Image** | GraalVM 支持 | 云原生优化 |
| **Micrometer Tracing** | 替代 Sleuth | 分布式追踪 |

### Spring Boot 3.1 新特性

- ✨ Docker Compose 支持
- ✨ Testcontainers 集成
- ✨ SSL Bundles

### Spring Boot 3.2 新特性

- ✨ 虚拟线程支持（Java 21）
- ✨ RestClient（现代化 HTTP 客户端）
- ✨ JdbcClient

### Spring Boot 3.3 新特性

- ✨ SBOM（软件物料清单）
- ✨ 结构化日志
- ✨ 增强的可观测性

---

## 🛠️ 工具和资源

### 自动化迁移工具

1. **OpenRewrite**
   - 自动化代码重构
   - 包名替换
   - API 升级

2. **Spring Boot Properties Migrator**
   - 配置属性迁移检测
   - 自动提示替代方案

### 官方资源

- [Spring Boot 3.0 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Release-Notes)
- [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [Spring Framework 6.0 What's New](https://docs.spring.io/spring-framework/reference/6.0/whatsnew.html)
- [Spring Security 6.0 Migration](https://docs.spring.io/spring-security/reference/6.0/migration/index.html)

---

## 💡 使用建议

### 对于初学者

1. 先阅读 **迁移策略总览**，了解整体思路
2. 按顺序学习各个迁移指南
3. 遇到问题查阅 **常见问题 FAQ**

### 对于有经验的开发者

1. 直接查看 **配置属性迁移对照表** 和 **常见问题 FAQ**
2. 针对性学习感兴趣的特性
3. 参考示例代码快速上手

### 对于团队迁移

1. 使用 **迁移策略总览** 制定团队迁移计划
2. 使用自动化工具（OpenRewrite）批量迁移
3. 建立内部知识库，记录团队特有的问题和解决方案

---

## 📊 学习时间估算

| 学习路径 | 时间 | 适合人群 |
|----------|------|----------|
| **快速入门** | 1-2 周 | 只需了解核心变更 |
| **全面学习** | 4-6 周 | 系统学习所有特性 |
| **深度专精** | 8-12 周 | 深入研究和实战 |

---

## 🤝 贡献指南

本项目持续更新中，欢迎：
- 提出问题和建议
- 分享迁移经验
- 贡献示例代码

---

## 📝 更新日志

### 2025-11-02

#### ✅ 第一阶段完成
- 完成迁移指南全部 7 份文档
- 涵盖从 Spring Boot 2.5.15 到 3.x 的完整迁移路径
- 包含 Java 17、Jakarta EE、依赖升级、Security 6 等核心内容
- 提供详细的配置对照表和常见问题解答

#### 📊 文档统计
- 文档数量：7 份
- 总字数：约 30,000+ 字
- 代码示例：100+ 个
- 配置对照：50+ 项

---

## 📧 联系方式

如有问题或建议，欢迎通过以下方式联系：
- 项目 Issues
- 邮件咨询

---

## 📄 许可证

本项目采用 MIT 许可证。

---

**开始您的 Spring Boot 3.x 学习之旅吧！** 🚀

建议从 [迁移策略总览](./docs/01-migration-guide/01-迁移策略总览.md) 开始阅读。

