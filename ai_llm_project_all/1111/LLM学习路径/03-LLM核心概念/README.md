# 第三阶段：LLM核心概念

> 预计学习时间：2-3个月  
> 难度：⭐⭐⭐⭐☆

## 📋 本阶段目标

- 深入理解预训练语言模型的原理
- 掌握主流LLM架构（GPT、BERT、T5等）
- 理解大规模训练的技术细节
- 了解Tokenization的高级技术

## 📚 学习内容

### 1. 预训练语言模型基础

#### 1.1 语言模型概念
- **什么是语言模型**
  - 概率分布建模
  - 下一个词预测
  - 困惑度（Perplexity）评估
  
- **预训练的意义**
  - 迁移学习思想
  - 通用语言表示
  - 下游任务适配

#### 1.2 预训练任务
- **自回归语言建模（Autoregressive LM）**
  - 从左到右预测
  - GPT系列使用
  
- **掩码语言建模（Masked LM）**
  - 随机掩码预测
  - BERT使用
  - [MASK]标记
  
- **去噪自编码（Denoising Autoencoding）**
  - 文本破坏与重建
  - T5、BART使用
  
- **其他预训练任务**
  - Next Sentence Prediction (NSP)
  - Sentence Order Prediction (SOP)
  - Replaced Token Detection (RTD)

#### 1.3 实践项目
- [简单语言模型实现](./code/01_simple_language_model.py)
- [Masked LM训练](./code/02_masked_lm.py)

### 2. 主流LLM架构详解

#### 2.1 BERT系列（编码器架构）

**BERT (Bidirectional Encoder Representations from Transformers)**
- **核心特点**
  - 双向编码器
  - Masked Language Model + NSP
  - 适合理解任务
  
- **模型结构**
  - BERT-Base: 12层, 768维, 12头, 110M参数
  - BERT-Large: 24层, 1024维, 16头, 340M参数
  
- **预训练数据**
  - BooksCorpus (800M词)
  - English Wikipedia (2,500M词)
  
- **下游任务微调**
  - 分类任务：添加分类头
  - 序列标注：Token级别预测
  - 问答任务：Span预测

**BERT变体**
- **RoBERTa**：优化训练策略
  - 去除NSP任务
  - 动态掩码
  - 更大batch size
  - 更多训练数据
  
- **ALBERT**：参数共享
  - 跨层参数共享
  - 因式分解嵌入参数化
  - SOP替代NSP
  
- **ELECTRA**：判别式预训练
  - Replaced Token Detection
  - 更高效的预训练
  
- **DeBERTa**：解耦注意力
  - 内容与位置解耦
  - 增强的掩码解码器

**实践项目**
- [BERT文本分类](./projects/01_bert_classification/)
- [BERT命名实体识别](./projects/02_bert_ner/)
- [BERT问答系统](./projects/03_bert_qa/)

#### 2.2 GPT系列（解码器架构）

**GPT-1 (Generative Pre-trained Transformer)**
- **核心思想**
  - 无监督预训练 + 有监督微调
  - 单向Transformer解码器
  
- **模型规模**
  - 12层, 117M参数
  - BooksCorpus数据集

**GPT-2**
- **改进点**
  - 更大规模：1.5B参数
  - 更多数据：WebText (40GB)
  - Zero-shot学习能力
  
- **争议与影响**
  - 分阶段发布
  - 生成质量惊人

**GPT-3**
- **突破性进展**
  - 175B参数（史无前例）
  - In-context Learning
  - Few-shot Learning
  - Prompt Engineering兴起
  
- **模型规模**
  - 96层, 96头
  - 12,288维隐藏层
  - 训练数据：300B tokens
  
- **能力涌现（Emergent Abilities）**
  - 算术推理
  - 代码生成
  - 多语言理解

**GPT-3.5 & GPT-4**
- **GPT-3.5 (ChatGPT)**
  - 基于GPT-3微调
  - RLHF训练
  - 对话能力
  
- **GPT-4**
  - 多模态能力
  - 更强推理能力
  - 更长上下文

**实践项目**
- [GPT-2文本生成](./projects/04_gpt2_generation/)
- [GPT微调实践](./projects/05_gpt_finetuning/)
- [Prompt Engineering实验](./projects/06_prompt_engineering/)

#### 2.3 T5系列（编码器-解码器架构）

**T5 (Text-to-Text Transfer Transformer)**
- **核心思想**
  - 统一的Text-to-Text框架
  - 所有任务转换为文本生成
  
- **预训练任务**
  - Span Corruption
  - 多任务学习
  
- **模型规模**
  - T5-Small: 60M
  - T5-Base: 220M
  - T5-Large: 770M
  - T5-3B: 3B
  - T5-11B: 11B
  
- **C4数据集**
  - Colossal Clean Crawled Corpus
  - 750GB文本

**T5变体**
- **mT5**：多语言T5
- **ByT5**：字节级T5
- **UL2**：统一语言学习

**实践项目**
- [T5文本摘要](./projects/07_t5_summarization/)
- [T5多任务学习](./projects/08_t5_multitask/)

#### 2.4 其他重要架构

**BART (Bidirectional and Auto-Regressive Transformers)**
- 结合BERT和GPT优势
- 去噪自编码器
- 适合生成任务

**XLNet**
- 排列语言建模
- 解决BERT的预训练-微调差异

**ERNIE**
- 知识增强预训练
- 实体级和短语级掩码

### 3. Tokenization技术

#### 3.1 Tokenization方法对比

**字符级（Character-level）**
- 优点：词表小，无OOV问题
- 缺点：序列长，训练困难

**词级（Word-level）**
- 优点：语义完整
- 缺点：词表大，OOV问题

**子词级（Subword-level）** ⭐推荐
- 平衡词表大小和语义完整性

#### 3.2 主流Tokenization算法

**Byte Pair Encoding (BPE)**
- **原理**
  - 从字符开始
  - 迭代合并高频对
  - 构建子词词表
  
- **使用模型**
  - GPT-2, GPT-3
  - RoBERTa
  
- **实践**
  - [BPE算法实现](./code/03_bpe_tokenizer.py)

**WordPiece**
- **原理**
  - 基于似然最大化
  - 贪心合并
  
- **使用模型**
  - BERT
  - ELECTRA
  
- **特殊标记**
  - `##`前缀表示子词

**SentencePiece**
- **特点**
  - 语言无关
  - 直接从原始文本训练
  - 支持BPE和Unigram
  
- **使用模型**
  - T5
  - XLNet
  - ALBERT

**Unigram Language Model**
- 概率化子词选择
- 从大词表剪枝

#### 3.3 实践项目
- [Tokenizer对比实验](./projects/09_tokenizer_comparison/)
- [自定义Tokenizer训练](./projects/10_custom_tokenizer/)

### 4. 大规模训练技术

#### 4.1 分布式训练
- **数据并行（Data Parallelism）**
  - 多GPU复制模型
  - 分割batch
  
- **模型并行（Model Parallelism）**
  - 模型切分到多GPU
  - 适合超大模型
  
- **流水线并行（Pipeline Parallelism）**
  - 层级切分
  - 微批次流水线

#### 4.2 混合精度训练
- **FP16训练**
- **梯度缩放**
- **动态损失缩放**

#### 4.3 优化技术
- **梯度累积**
- **梯度检查点（Gradient Checkpointing）**
- **ZeRO优化器**（DeepSpeed）

## ✅ 阶段检验

完成本阶段后，你应该能够：

- [ ] 理解BERT、GPT、T5的核心差异
- [ ] 解释Masked LM和Autoregressive LM的区别
- [ ] 使用Hugging Face加载和使用预训练模型
- [ ] 训练自定义Tokenizer
- [ ] 理解In-context Learning和Few-shot Learning
- [ ] 了解大规模训练的基本技术

## 📖 必读论文

1. **BERT**: [BERT: Pre-training of Deep Bidirectional Transformers](https://arxiv.org/abs/1810.04805)
2. **GPT-2**: [Language Models are Unsupervised Multitask Learners](https://d4mucfpksywv.cloudfront.net/better-language-models/language_models_are_unsupervised_multitask_learners.pdf)
3. **GPT-3**: [Language Models are Few-Shot Learners](https://arxiv.org/abs/2005.14165)
4. **T5**: [Exploring the Limits of Transfer Learning](https://arxiv.org/abs/1910.10683)

## 🔗 下一步

完成本阶段后，进入 [第四阶段：实践应用](../04-实践应用/README.md)

