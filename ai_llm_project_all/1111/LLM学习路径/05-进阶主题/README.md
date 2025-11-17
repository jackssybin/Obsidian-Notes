# 第五阶段：进阶主题

> 预计学习时间：3-6个月  
> 难度：⭐⭐⭐⭐⭐

## 📋 本阶段目标

- 掌握RLHF训练方法
- 实现RAG系统
- 开发LLM Agent
- 了解多模态大模型
- 掌握模型压缩与部署技术

## 📚 学习内容

### 1. RLHF（人类反馈强化学习）

#### 1.1 RLHF基础

**为什么需要RLHF**
- 预训练模型可能产生有害内容
- 需要对齐人类价值观
- 提升指令遵循能力
- 减少幻觉和偏见

**RLHF三阶段**
1. **监督微调（SFT）**
   - 使用高质量人工标注数据
   - 微调预训练模型
   - 学习期望的行为模式

2. **奖励模型训练（Reward Modeling）**
   - 收集人类偏好数据
   - 训练奖励模型
   - 预测人类偏好分数

3. **强化学习优化（RL Optimization）**
   - 使用PPO算法
   - 最大化奖励模型分数
   - 保持与原模型的KL散度约束

#### 1.2 核心技术

**PPO (Proximal Policy Optimization)**
- 策略梯度方法
- 限制策略更新幅度
- 稳定训练过程

**奖励模型设计**
- 成对比较数据
- Bradley-Terry模型
- 排序损失函数

**KL散度约束**
- 防止模型偏离太远
- 保持生成质量
- 平衡探索与利用

#### 1.3 RLHF变体

**RLAIF (RL from AI Feedback)**
- 使用AI反馈替代人类
- 降低成本
- 可扩展性强

**DPO (Direct Preference Optimization)**
- 直接优化偏好
- 无需训练奖励模型
- 简化训练流程
- 更稳定

**Constitutional AI**
- Anthropic提出
- 基于原则的AI对齐
- 自我批评和修正

#### 1.4 实践项目
- [奖励模型训练](./projects/01_reward_model/)
- [DPO实现](./projects/02_dpo_training/)
- [RLHF完整流程](./projects/03_rlhf_pipeline/)

### 2. RAG（检索增强生成）

#### 2.1 RAG基础

**什么是RAG**
- Retrieval-Augmented Generation
- 结合检索和生成
- 动态获取外部知识
- 减少幻觉

**RAG vs 微调**
- RAG: 动态知识，易更新
- 微调: 静态知识，需重训练
- 可以结合使用

**RAG架构**
```
用户查询 → 检索相关文档 → 构建Prompt → LLM生成 → 返回答案
```

#### 2.2 RAG核心组件

**文档处理**
- **加载**: 支持多种格式（PDF, Word, HTML等）
- **分块（Chunking）**
  - 固定大小分块
  - 语义分块
  - 重叠窗口
  - 最佳chunk size: 512-1024 tokens
  
- **元数据提取**
  - 标题、作者、日期
  - 文档结构信息

**向量化（Embedding）**
- **Embedding模型选择**
  - OpenAI text-embedding-3
  - Sentence-Transformers
  - BGE (BAAI General Embedding)
  - M3E (中文优化)
  
- **维度选择**
  - 768维: 平衡性能和速度
  - 1536维: 更高精度
  
- **批量处理**
  - 提高效率
  - 注意rate limit

**向量数据库**
- **Pinecone**: 托管服务，易用
- **Weaviate**: 开源，功能丰富
- **Qdrant**: 高性能，Rust编写
- **Milvus**: 大规模场景
- **Chroma**: 轻量级，适合原型
- **FAISS**: Facebook开源，本地使用

**检索策略**
- **语义检索**
  - 向量相似度搜索
  - Cosine similarity
  - Top-k检索
  
- **混合检索**
  - 语义检索 + 关键词检索
  - BM25 + 向量检索
  - 重排序（Reranking）
  
- **高级检索**
  - 多查询检索
  - 查询改写
  - 假设性文档嵌入（HyDE）
  - 父文档检索

**生成增强**
- **Prompt构建**
  ```
  基于以下上下文回答问题：
  
  上下文：
  {retrieved_documents}
  
  问题：{user_question}
  
  要求：
  1. 只基于上下文回答
  2. 如果上下文中没有答案，说"我不知道"
  3. 引用来源
  ```
  
- **上下文压缩**
  - 相关性过滤
  - 摘要压缩
  - 适应上下文窗口

#### 2.3 RAG优化技巧

**检索质量优化**
- **查询优化**
  - 查询扩展
  - 查询改写
  - 多查询生成
  
- **重排序（Reranking）**
  - 使用Cross-Encoder
  - Cohere Rerank API
  - 提升Top结果质量
  
- **元数据过滤**
  - 时间范围
  - 文档类型
  - 权限控制

**生成质量优化**
- **引用来源**
  - 增加可信度
  - 便于验证
  
- **答案验证**
  - 自我一致性检查
  - 事实核查
  
- **多轮对话**
  - 对话历史管理
  - 上下文压缩

**性能优化**
- **缓存策略**
  - 查询缓存
  - Embedding缓存
  
- **异步处理**
  - 并行检索
  - 流式生成
  
- **索引优化**
  - 定期更新
  - 增量索引

#### 2.4 高级RAG技术

**Graph RAG**
- 知识图谱增强
- 实体关系检索
- 多跳推理

**Agentic RAG**
- Agent决定何时检索
- 多次迭代检索
- 工具调用集成

**Self-RAG**
- 自我反思检索
- 动态决策检索时机
- 评估检索质量

#### 2.5 实践项目
- [基础RAG系统](./projects/04_basic_rag/)
- [高级RAG优化](./projects/05_advanced_rag/)
- [多模态RAG](./projects/06_multimodal_rag/)
- [企业级RAG系统](./projects/07_enterprise_rag/)

### 3. LLM Agent开发

#### 3.1 Agent基础

**什么是Agent**
- 自主决策和行动
- 使用工具完成任务
- 多步骤推理
- 目标导向

**Agent核心能力**
- **感知（Perception）**: 理解环境和任务
- **规划（Planning）**: 制定行动计划
- **行动（Action）**: 执行具体操作
- **记忆（Memory）**: 存储和检索信息
- **反思（Reflection）**: 评估和改进

#### 3.2 Agent架构

**ReAct (Reasoning + Acting)**
```
思考: 我需要查找最新的天气信息
行动: search("北京天气")
观察: 北京今天晴，温度15-25度
思考: 我已经获得了天气信息
行动: finish("北京今天晴，温度15-25度")
```

**Plan-and-Execute**
- 先制定完整计划
- 再逐步执行
- 适合复杂任务

**AutoGPT模式**
- 自主设定子目标
- 循环执行直到完成
- 需要强大的模型

#### 3.3 工具使用（Tool Use）

**工具定义**
```python
tools = [
    {
        "name": "search",
        "description": "搜索互联网获取信息",
        "parameters": {
            "query": "搜索关键词"
        }
    },
    {
        "name": "calculator",
        "description": "执行数学计算",
        "parameters": {
            "expression": "数学表达式"
        }
    }
]
```

**Function Calling**
- OpenAI Function Calling
- 结构化工具调用
- 参数验证

**常用工具类型**
- 搜索引擎
- 计算器
- 代码执行器
- 数据库查询
- API调用
- 文件操作

#### 3.4 Agent框架

**LangGraph**
- 状态图定义Agent
- 灵活的控制流
- 易于调试

**AutoGen**
- 微软开源
- 多Agent协作
- 对话式编程

**CrewAI**
- 角色分工
- 任务协作
- 企业应用

#### 3.5 实践项目
- [ReAct Agent实现](./projects/08_react_agent/)
- [多工具Agent](./projects/09_multi_tool_agent/)
- [多Agent协作系统](./projects/10_multi_agent_system/)

### 4. 多模态大模型

#### 4.1 视觉-语言模型

**CLIP (Contrastive Language-Image Pre-training)**
- 图文对比学习
- Zero-shot图像分类
- 图像检索

**GPT-4V / GPT-4o**
- 图像理解
- 视觉问答
- OCR能力

**LLaVA**
- 开源视觉语言模型
- 指令微调
- 可本地部署

**Gemini**
- Google多模态模型
- 原生多模态设计

#### 4.2 实践项目
- [图像描述生成](./projects/11_image_captioning/)
- [视觉问答系统](./projects/12_visual_qa/)

### 5. 模型压缩与部署

#### 5.1 模型压缩

**量化（Quantization）**
- INT8量化
- INT4量化
- GPTQ, AWQ, GGUF

**剪枝（Pruning）**
- 结构化剪枝
- 非结构化剪枝

**蒸馏（Distillation）**
- 知识蒸馏
- 小模型学习大模型

#### 5.2 推理优化

**KV Cache优化**
- 缓存注意力计算
- 减少重复计算

**Flash Attention**
- 内存高效注意力
- 加速训练和推理

**Speculative Decoding**
- 投机解码
- 加速生成

#### 5.3 部署方案

**云端部署**
- AWS SageMaker
- Google Cloud AI
- Azure ML

**边缘部署**
- ONNX Runtime
- TensorRT
- 移动端部署

**实践项目**
- [模型量化实战](./projects/13_model_quantization/)
- [生产环境部署](./projects/14_production_deployment/)

## ✅ 阶段检验

完成本阶段后，你应该能够：

- [ ] 理解RLHF的完整流程
- [ ] 实现DPO训练
- [ ] 构建企业级RAG系统
- [ ] 开发具有工具使用能力的Agent
- [ ] 使用多模态模型
- [ ] 优化模型推理性能
- [ ] 部署生产级LLM应用

## 🔗 下一步

完成本阶段后，进入 [第六阶段：前沿研究](../06-前沿研究/README.md)

