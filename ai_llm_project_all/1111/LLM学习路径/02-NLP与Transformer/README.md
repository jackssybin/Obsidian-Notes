# 第二阶段：NLP与Transformer

> 预计学习时间：1-2个月  
> 难度：⭐⭐⭐☆☆

## 📋 本阶段目标

- 掌握自然语言处理基础概念
- 深入理解Transformer架构
- 掌握注意力机制原理
- 能够从零实现简单的Transformer模型

## 📚 学习内容

### 1. 自然语言处理基础

#### 1.1 文本预处理
- **分词（Tokenization）**
  - 基于规则的分词
  - 基于统计的分词
  - 子词分词（Subword Tokenization）
  
- **文本清洗**
  - 去除停用词
  - 词干提取（Stemming）
  - 词形还原（Lemmatization）
  
- **实践项目**
  - [文本预处理工具包](./code/01_text_preprocessing.py)
  - [中英文分词对比](./code/02_tokenization_comparison.py)

#### 1.2 文本表示方法
- **传统方法**
  - 词袋模型（Bag of Words）
  - TF-IDF
  - N-gram模型
  
- **词嵌入（Word Embeddings）**
  - Word2Vec（CBOW & Skip-gram）
  - GloVe
  - FastText
  
- **实践项目**
  - [Word2Vec训练与可视化](./code/03_word2vec.py)
  - [词向量相似度计算](./code/04_word_similarity.py)

#### 1.3 经典NLP任务
- 文本分类
- 命名实体识别（NER）
- 情感分析
- 机器翻译基础
- 文本生成基础

#### 1.4 序列模型
- **循环神经网络（RNN）**
  - 基本RNN结构
  - 梯度消失与梯度爆炸问题
  
- **长短期记忆网络（LSTM）**
  - 遗忘门、输入门、输出门
  - LSTM的优势
  
- **门控循环单元（GRU）**
  - GRU vs LSTM
  
- **Seq2Seq模型**
  - 编码器-解码器架构
  - 机器翻译应用

- **实践项目**
  - [LSTM文本分类](./projects/01_lstm_text_classification/)
  - [Seq2Seq机器翻译](./projects/02_seq2seq_translation/)

### 2. 注意力机制（Attention Mechanism）

#### 2.1 注意力机制基础
- **为什么需要注意力机制**
  - Seq2Seq的局限性
  - 信息瓶颈问题
  
- **注意力机制原理**
  - Query、Key、Value概念
  - 注意力权重计算
  - 加权求和
  
- **注意力机制类型**
  - 加性注意力（Additive Attention）
  - 乘性注意力（Multiplicative Attention）
  - 缩放点积注意力（Scaled Dot-Product Attention）

#### 2.2 自注意力（Self-Attention）
- **自注意力机制原理**
  - 为什么叫"自"注意力
  - 计算流程详解
  - 并行化优势
  
- **多头注意力（Multi-Head Attention）**
  - 多头的作用
  - 不同头学习不同模式
  - 拼接与线性变换

#### 2.3 实践项目
- [注意力机制可视化](./code/05_attention_visualization.py)
- [自注意力从零实现](./code/06_self_attention_from_scratch.py)
- [多头注意力实现](./code/07_multi_head_attention.py)

### 3. Transformer架构详解

#### 3.1 Transformer整体架构
- **编码器-解码器结构**
  - 6层编码器堆叠
  - 6层解码器堆叠
  - 残差连接与层归一化
  
- **核心组件**
  - Multi-Head Attention
  - Position-wise Feed-Forward Networks
  - Add & Norm

#### 3.2 位置编码（Positional Encoding）
- **为什么需要位置编码**
  - Transformer没有循环结构
  - 需要显式编码位置信息
  
- **位置编码方法**
  - 正弦余弦位置编码
  - 可学习位置编码
  - 相对位置编码
  
- **实践项目**
  - [位置编码可视化](./code/08_positional_encoding.py)

#### 3.3 编码器（Encoder）
- **编码器层结构**
  - Self-Attention层
  - Feed-Forward层
  - 残差连接
  - Layer Normalization
  
- **编码器堆叠**
  - 多层编码器的作用
  - 信息逐层抽象

#### 3.4 解码器（Decoder）
- **解码器层结构**
  - Masked Self-Attention
  - Cross-Attention（编码器-解码器注意力）
  - Feed-Forward层
  
- **掩码机制（Masking）**
  - Padding Mask
  - Look-Ahead Mask
  - 防止信息泄露

#### 3.5 训练技巧
- **Teacher Forcing**
- **学习率调度（Warmup）**
- **标签平滑（Label Smoothing）**
- **Dropout正则化**

#### 3.6 实践项目
- [Transformer从零实现](./projects/03_transformer_from_scratch/)
- [机器翻译任务](./projects/04_transformer_translation/)
- [Transformer可视化工具](./projects/05_transformer_visualization/)

### 4. Transformer变体

#### 4.1 仅编码器架构
- **BERT思想预览**
  - 双向编码
  - Masked Language Model
  
#### 4.2 仅解码器架构
- **GPT思想预览**
  - 自回归生成
  - 单向注意力

#### 4.3 编码器-解码器架构
- **T5思想预览**
  - Text-to-Text框架

## ✅ 阶段检验

完成本阶段后，你应该能够：

- [ ] 理解并实现各种文本预处理方法
- [ ] 训练Word2Vec词向量模型
- [ ] 从零实现LSTM文本分类器
- [ ] 深入理解注意力机制的数学原理
- [ ] 从零实现完整的Transformer模型
- [ ] 使用Transformer完成机器翻译任务
- [ ] 理解位置编码的作用和实现方式
- [ ] 掌握Masked Attention的原理

## 📖 推荐阅读

### 必读论文
1. **Attention Is All You Need** (Vaswani et al., 2017)
   - Transformer原始论文
   - [论文链接](https://arxiv.org/abs/1706.03762)
   
2. **Neural Machine Translation by Jointly Learning to Align and Translate** (Bahdanau et al., 2014)
   - 注意力机制开创性论文

### 推荐资源
- 📖 [The Illustrated Transformer - Jay Alammar](http://jalammar.github.io/illustrated-transformer/)
- 📖 [Attention? Attention! - Lilian Weng](https://lilianweng.github.io/posts/2018-06-24-attention/)
- 💻 [Annotated Transformer](http://nlp.seas.harvard.edu/annotated-transformer/)
- 🎥 [Stanford CS224N: NLP with Deep Learning](https://web.stanford.edu/class/cs224n/)

## 📝 学习建议

1. **先理解再实现**：不要急于写代码，先理解原理
2. **可视化帮助理解**：注意力权重、位置编码都要可视化
3. **对比学习**：对比RNN、LSTM、Transformer的优缺点
4. **阅读原始论文**：《Attention Is All You Need》必读
5. **调试技巧**：学会打印中间结果，检查维度

## 🔗 下一步

完成本阶段后，进入 [第三阶段：LLM核心概念](../03-LLM核心概念/README.md)

