# 第四阶段：实践应用

> 预计学习时间：2-3个月  
> 难度：⭐⭐⭐⭐☆

## 📋 本阶段目标

- 熟练使用主流LLM API
- 掌握Prompt Engineering技巧
- 学会微调（Fine-tuning）模型
- 理解模型评估方法
- 能够部署LLM应用

## 📚 学习内容

### 1. 使用现有LLM

#### 1.1 API调用

**OpenAI API**
- **模型选择**
  - GPT-4: 最强能力
  - GPT-3.5-turbo: 性价比高
  - GPT-4-turbo: 长上下文
  
- **基础使用**
  ```python
  from openai import OpenAI
  client = OpenAI(api_key="your-key")
  
  response = client.chat.completions.create(
      model="gpt-3.5-turbo",
      messages=[{"role": "user", "content": "Hello!"}]
  )
  ```
  
- **高级参数**
  - temperature: 控制随机性
  - max_tokens: 限制输出长度
  - top_p: 核采样
  - frequency_penalty: 频率惩罚
  - presence_penalty: 存在惩罚

**Anthropic Claude API**
- Claude 3 系列
- 长上下文能力（200K tokens）
- 安全性优势

**开源模型API**
- **Hugging Face Inference API**
- **Together AI**
- **Replicate**

**实践项目**
- [API调用封装](./code/01_api_wrapper.py)
- [多模型对比工具](./code/02_model_comparison.py)
- [成本优化策略](./code/03_cost_optimization.py)

#### 1.2 本地部署开源模型

**Hugging Face Transformers**
```python
from transformers import AutoModelForCausalLM, AutoTokenizer

model = AutoModelForCausalLM.from_pretrained("meta-llama/Llama-2-7b-hf")
tokenizer = AutoTokenizer.from_pretrained("meta-llama/Llama-2-7b-hf")
```

**推理优化框架**
- **vLLM**: 高吞吐量推理
- **Text Generation Inference (TGI)**: Hugging Face官方
- **llama.cpp**: CPU推理优化
- **Ollama**: 本地运行工具

**量化技术**
- **GPTQ**: 4-bit量化
- **GGUF**: llama.cpp格式
- **AWQ**: 激活感知量化

**实践项目**
- [本地模型部署](./projects/01_local_deployment/)
- [量化模型对比](./projects/02_quantization_comparison/)
- [推理性能优化](./projects/03_inference_optimization/)

### 2. Prompt Engineering

#### 2.1 Prompt基础

**Prompt结构**
- **指令（Instruction）**: 告诉模型做什么
- **上下文（Context）**: 提供背景信息
- **输入（Input）**: 具体问题或数据
- **输出指示（Output Indicator）**: 期望的输出格式

**基本原则**
1. 清晰明确
2. 提供示例
3. 指定格式
4. 分步骤引导
5. 设置角色

#### 2.2 高级Prompt技巧

**Zero-shot Prompting**
```
任务：将以下文本分类为正面或负面情感。
文本：这部电影真是太棒了！
分类：
```

**Few-shot Prompting**
```
文本：这部电影很无聊。 -> 负面
文本：我非常喜欢这本书。 -> 正面
文本：服务态度很差。 -> 负面
文本：产品质量超出预期。 -> 
```

**Chain-of-Thought (CoT) Prompting**
```
问题：Roger有5个网球。他又买了2罐网球。每罐有3个网球。他现在有多少个网球？

让我们一步步思考：
1. Roger最初有5个网球
2. 他买了2罐，每罐3个，所以是2×3=6个
3. 总共：5+6=11个网球

答案：11个网球
```

**Self-Consistency**
- 多次采样
- 投票选择最一致答案

**Tree of Thoughts (ToT)**
- 探索多个推理路径
- 评估和选择最佳路径

**ReAct (Reasoning + Acting)**
- 交替推理和行动
- 适合需要工具调用的任务

#### 2.3 Prompt优化技巧

**迭代优化**
1. 从简单prompt开始
2. 分析失败案例
3. 添加约束和示例
4. 测试和验证

**常见问题解决**
- **输出格式不稳定**: 明确指定格式，使用JSON Schema
- **幻觉问题**: 要求引用来源，添加"不知道就说不知道"
- **指令遵循差**: 使用更强模型，或微调
- **上下文长度限制**: 总结压缩，分段处理

**实践项目**
- [Prompt模板库](./projects/04_prompt_templates/)
- [Prompt优化工具](./projects/05_prompt_optimizer/)
- [CoT推理实验](./projects/06_cot_reasoning/)

### 3. 模型微调（Fine-tuning）

#### 3.1 微调基础

**为什么需要微调**
- 适应特定领域
- 改善特定任务性能
- 减少prompt长度
- 降低推理成本

**微调类型**
- **全参数微调（Full Fine-tuning）**: 更新所有参数
- **参数高效微调（PEFT）**: 只更新部分参数

#### 3.2 参数高效微调方法

**LoRA (Low-Rank Adaptation)**
- **原理**
  - 冻结原始权重
  - 添加低秩矩阵
  - 只训练低秩矩阵
  
- **优势**
  - 参数量少（<1%）
  - 训练快速
  - 可合并到原模型
  
- **实现**
  ```python
  from peft import LoraConfig, get_peft_model
  
  config = LoraConfig(
      r=8,  # 秩
      lora_alpha=32,
      target_modules=["q_proj", "v_proj"],
      lora_dropout=0.1
  )
  model = get_peft_model(model, config)
  ```

**QLoRA**
- 4-bit量化 + LoRA
- 更低显存需求
- 可在消费级GPU微调大模型

**Prefix Tuning**
- 在输入前添加可训练前缀
- 冻结模型参数

**Adapter Tuning**
- 在Transformer层间插入adapter
- 只训练adapter参数

**P-Tuning / Prompt Tuning**
- 将prompt转换为可训练参数
- 软提示优化

#### 3.3 微调实践

**数据准备**
- **数据格式**
  - 指令微调：instruction-input-output
  - 对话微调：multi-turn conversations
  
- **数据质量**
  - 高质量 > 大数量
  - 多样性很重要
  - 清洗和过滤
  
- **数据量建议**
  - LoRA: 1000-10000条
  - 全参数: 10000+条

**训练流程**
1. 数据准备和预处理
2. 选择基座模型
3. 配置训练参数
4. 训练和监控
5. 评估和迭代

**训练框架**
- **Hugging Face Transformers + PEFT**
- **Axolotl**: 配置化微调
- **LLaMA-Factory**: 一站式微调平台
- **Unsloth**: 加速微调

**实践项目**
- [LoRA微调实战](./projects/07_lora_finetuning/)
- [指令微调数据集构建](./projects/08_instruction_dataset/)
- [对话模型微调](./projects/09_chat_model_finetuning/)
- [领域模型微调](./projects/10_domain_finetuning/)

#### 3.4 微调最佳实践

**超参数选择**
- Learning rate: 1e-5 到 5e-5
- Batch size: 根据显存调整
- Epochs: 3-5轮（避免过拟合）
- LoRA rank: 8-64

**防止过拟合**
- Early stopping
- Dropout
- 数据增强
- 正则化

**显存优化**
- Gradient checkpointing
- 混合精度训练
- Gradient accumulation
- DeepSpeed ZeRO

### 4. 模型评估

#### 4.1 自动评估指标

**生成质量指标**
- **BLEU**: 机器翻译
- **ROUGE**: 文本摘要
- **METEOR**: 考虑同义词
- **BERTScore**: 语义相似度

**任务特定指标**
- 分类：Accuracy, F1, Precision, Recall
- 问答：Exact Match, F1
- 代码：Pass@k

**困惑度（Perplexity）**
- 语言模型质量
- 越低越好

#### 4.2 人工评估

**评估维度**
- 准确性（Accuracy）
- 相关性（Relevance）
- 流畅性（Fluency）
- 一致性（Consistency）
- 安全性（Safety）

**评估方法**
- 人工打分
- A/B测试
- 排序评估

#### 4.3 LLM-as-Judge

**使用强模型评估弱模型**
```python
evaluation_prompt = f"""
请评估以下回答的质量（1-10分）：

问题：{question}
回答：{answer}

评分标准：
- 准确性
- 完整性
- 清晰度

评分：
```

**优势**
- 可扩展
- 一致性好
- 成本低

**局限**
- 可能有偏见
- 不能完全替代人工

**实践项目**
- [评估框架搭建](./projects/11_evaluation_framework/)
- [LLM评估器](./projects/12_llm_judge/)

### 5. 应用开发框架

#### 5.1 LangChain

**核心概念**
- **Chains**: 组合多个组件
- **Agents**: 自主决策和行动
- **Memory**: 对话历史管理
- **Tools**: 外部工具集成

**常用功能**
- 文档加载和处理
- 向量存储集成
- 提示模板管理
- 输出解析

#### 5.2 LlamaIndex

**专注于数据索引和检索**
- 文档索引
- 查询引擎
- 多种索引类型

#### 5.3 其他框架
- **Semantic Kernel**: 微软开发
- **Haystack**: 问答系统
- **Guidance**: 结构化输出

**实践项目**
- [LangChain应用开发](./projects/13_langchain_app/)
- [文档问答系统](./projects/14_doc_qa_system/)

## ✅ 阶段检验

完成本阶段后，你应该能够：

- [ ] 熟练调用各种LLM API
- [ ] 编写高质量的Prompt
- [ ] 使用LoRA微调模型
- [ ] 构建指令微调数据集
- [ ] 评估模型性能
- [ ] 使用LangChain开发应用
- [ ] 本地部署开源模型

## 📝 学习建议

1. **多实践**: 每个技术都要亲手实现
2. **对比实验**: 对比不同方法的效果
3. **成本意识**: 注意API调用成本
4. **版本管理**: 记录实验参数和结果
5. **关注社区**: Hugging Face、GitHub

## 🔗 下一步

完成本阶段后，进入 [第五阶段：进阶主题](../05-进阶主题/README.md)

