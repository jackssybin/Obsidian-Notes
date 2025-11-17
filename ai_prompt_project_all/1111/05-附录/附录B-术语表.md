# 附录B：术语表

## A

### AIGC (AI Generated Content)
**人工智能生成内容**
- 定义：利用人工智能技术自动生成文本、图像、音频、视频等内容
- 示例：ChatGPT生成的文章、Midjourney生成的图片

### API (Application Programming Interface)
**应用程序编程接口**
- 定义：允许程序之间相互通信的接口
- 在AI中的应用：通过API调用AI模型的能力

---

## C

### Chain-of-Thought (CoT)
**思维链**
- 定义：引导AI展示推理过程，逐步得出结论的Prompt技术
- 优势：提高复杂问题的准确率，使推理过程可追溯
- 示例：要求AI"一步步思考"

### Context
**上下文**
- 定义：影响AI理解和生成的背景信息
- 重要性：提供充分的上下文可以显著提高输出质量
- 包含：背景信息、历史对话、相关数据等

### Context Window
**上下文窗口**
- 定义：AI模型一次能处理的最大文本长度
- 单位：通常用token数量表示
- 示例：GPT-4的上下文窗口为8K-128K tokens

### CRISPE框架
**Prompt工程方法论**
- C: Capacity and Role (能力与角色)
- R: Insight (洞察/背景)
- I: Statement (指令)
- S: Personality (个性/风格)
- E: Experiment (实验/示例)

---

## E

### Embedding
**嵌入/向量化**
- 定义：将文本转换为数值向量的过程
- 用途：用于语义搜索、相似度计算
- 应用：RAG系统中的文本检索

---

## F

### Few-shot Learning
**少样本学习**
- 定义：通过提供少量示例让AI学习模式的技术
- 对比：Zero-shot（无示例）、One-shot（单示例）
- 优势：帮助AI理解期望的输出格式和风格

### Fine-tuning
**微调**
- 定义：在预训练模型基础上，用特定数据进行进一步训练
- 目的：使模型适应特定任务或领域
- 对比：与Prompt工程相比，需要更多技术和资源

---

## H

### Hallucination
**幻觉**
- 定义：AI模型生成看似合理但实际不准确或虚构的信息
- 原因：模型基于概率预测，而非真实知识检索
- 应对：要求提供来源、交叉验证、使用RAG等

---

## I

### Instruction
**指令**
- 定义：告诉AI要执行什么任务的核心命令
- 特点：应该清晰、具体、明确
- 示例："请总结以下文章"、"翻译为英文"

---

## L

### LLM (Large Language Model)
**大语言模型**
- 定义：在海量文本数据上训练的深度学习模型
- 能力：理解和生成人类语言
- 示例：GPT-4、Claude、Gemini

---

## M

### Multi-modal
**多模态**
- 定义：能够处理多种类型数据（文本、图像、音频等）的AI模型
- 示例：GPT-4V（视觉）、Gemini（多模态）
- 应用：图文理解、视频分析

---

## O

### One-shot Learning
**单样本学习**
- 定义：提供一个示例让AI学习模式
- 用途：快速展示期望的输出格式
- 对比：介于Zero-shot和Few-shot之间

---

## P

### Prompt
**提示词/提示**
- 定义：用户输入给AI模型的文本指令
- 作用：告诉AI做什么、如何做
- 质量：直接影响AI的输出质量

### Prompt Engineering
**提示工程/Prompt工程**
- 定义：设计和优化Prompt以获得最佳AI输出的技术和方法
- 包含：技巧、框架、最佳实践
- 重要性：决定AI应用的效果

### Prompt Chaining
**提示链**
- 定义：将多个Prompt串联，前一个的输出作为后一个的输入
- 用途：处理复杂任务
- 优势：分解任务、提高准确性

### Prompt Injection
**提示注入**
- 定义：恶意用户通过特殊构造的输入绕过Prompt限制的攻击方式
- 风险：可能导致AI执行非预期操作
- 防御：输入验证、输出过滤、系统级限制

---

## R

### RAG (Retrieval-Augmented Generation)
**检索增强生成**
- 定义：结合信息检索和文本生成的技术
- 工作流程：检索相关信息 → 作为上下文 → 生成回答
- 优势：减少幻觉、提供最新信息、可追溯来源

### Role Playing
**角色扮演**
- 定义：让AI扮演特定角色（如专家、顾问）的Prompt技术
- 优势：获得更专业、更有针对性的回答
- 示例："你是一位资深的产品经理..."

---

## S

### System Prompt
**系统提示**
- 定义：在对话开始前设置的全局指令
- 作用：定义AI的行为、角色、约束
- 特点：对整个对话持续生效

---

## T

### Temperature
**温度参数**
- 定义：控制AI输出随机性的参数
- 范围：通常0-2，0最确定，2最随机
- 应用：
  - 低温度（0-0.3）：事实性任务、代码生成
  - 中温度（0.5-0.8）：一般对话
  - 高温度（0.9-2）：创意写作

### Token
**令牌/标记**
- 定义：文本的最小处理单元
- 换算：英文约1个单词=1-2个tokens，中文约1个字=2-3个tokens
- 重要性：API计费、上下文限制都基于token数

### Top-p (Nucleus Sampling)
**核采样**
- 定义：控制AI输出多样性的参数
- 范围：0-1
- 作用：从累积概率达到p的最小词集中采样

---

## Z

### Zero-shot Learning
**零样本学习**
- 定义：不提供示例，直接让AI执行任务
- 适用：简单任务、AI已经熟悉的任务
- 示例："请翻译：Hello" （不提供翻译示例）

---

## 中文术语

### 幻觉 → Hallucination
### 上下文 → Context
### 提示词 → Prompt
### 思维链 → Chain-of-Thought
### 少样本学习 → Few-shot Learning
### 角色扮演 → Role Playing
### 提示工程 → Prompt Engineering
### 大语言模型 → Large Language Model (LLM)
### 多模态 → Multi-modal
### 微调 → Fine-tuning

---

## 常用缩写

| 缩写 | 全称 | 中文 |
|------|------|------|
| AI | Artificial Intelligence | 人工智能 |
| AIGC | AI Generated Content | AI生成内容 |
| LLM | Large Language Model | 大语言模型 |
| NLP | Natural Language Processing | 自然语言处理 |
| API | Application Programming Interface | 应用程序接口 |
| CoT | Chain-of-Thought | 思维链 |
| RAG | Retrieval-Augmented Generation | 检索增强生成 |
| GPT | Generative Pre-trained Transformer | 生成式预训练转换器 |

---

## 框架和方法论

### CRISPE
- Capacity, Role, Insight, Statement, Personality, Experiment

### BROKE
- Background, Role, Objectives, Key Information, Expectations

### RODES
- Role, Objective, Details, Examples, Sense

### AIDA (营销)
- Attention, Interest, Desire, Action

### PAS (营销)
- Problem, Agitate, Solution

### FAB (营销)
- Features, Advantages, Benefits

---

## 技术概念

### Transformer
**转换器架构**
- 定义：现代LLM的基础架构
- 特点：基于注意力机制
- 代表：GPT系列、BERT等

### Attention Mechanism
**注意力机制**
- 定义：让模型关注输入中最相关部分的技术
- 作用：提高模型理解能力
- 类型：自注意力、交叉注意力

### Pre-training
**预训练**
- 定义：在大规模数据上训练模型的初始阶段
- 目的：学习语言的通用知识
- 后续：可进行微调或直接使用

---

## 应用场景术语

### Content Generation
**内容生成**
- 包含：文章、代码、图像、音频等

### Sentiment Analysis
**情感分析**
- 定义：识别文本的情感倾向
- 分类：正面、负面、中性

### Summarization
**摘要/总结**
- 类型：抽取式、生成式
- 应用：文档摘要、新闻总结

### Translation
**翻译**
- 类型：机器翻译、风格转换
- 应用：多语言转换、本地化

---

## 💡 使用建议

1. **初学者**：重点掌握基础术语（Prompt、LLM、Context等）
2. **进阶者**：理解技术术语（CoT、RAG、Few-shot等）
3. **专业者**：熟悉所有术语，能够准确使用

---

[← 上一章](./附录A-常用工具和资源.md) | [返回目录](../README.md) | [附录C：参考文献 →](./附录C-参考文献.md)

