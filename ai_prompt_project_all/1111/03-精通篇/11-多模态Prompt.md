# 第11章：多模态Prompt

## 学习目标

- 理解多模态AI的工作原理
- 掌握文生图Prompt的设计技巧
- 学会图生文的应用场景
- 了解视频和音频生成的Prompt方法
- 能够设计跨模态的复杂应用

---

## 11.1 多模态AI概述

### 11.1.1 什么是多模态

**定义：** 能够处理和生成多种类型数据（文本、图像、音频、视频）的AI系统。

**常见模态组合：**
- 文本 ↔ 图像
- 文本 ↔ 音频
- 文本 ↔ 视频
- 图像 ↔ 音频
- 多模态融合

### 11.1.2 主流多模态模型

**文本+图像：**
- GPT-4V (Vision)
- Gemini
- Claude 3 (支持图像输入)

**文生图：**
- DALL-E 3
- Midjourney
- Stable Diffusion
- Adobe Firefly

**图生文：**
- GPT-4V
- LLaVA
- BLIP-2

**文生视频：**
- Sora (OpenAI)
- Runway Gen-2
- Pika

**文生音频：**
- MusicGen
- AudioLDM
- Bark

---

## 11.2 文生图（Text-to-Image）

### 11.2.1 文生图Prompt结构

**基本结构：**
```
[主体] + [风格] + [细节] + [参数]
```

**完整模板：**
```
[主体描述]
[风格和艺术家]
[环境和背景]
[光线和氛围]
[视角和构图]
[质量和技术参数]
[负面提示]
```

### 11.2.2 Midjourney Prompt设计

**基础示例：**
```
a cute cat sitting on a windowsill, 
watercolor painting style, 
soft morning light, 
cozy atmosphere, 
detailed fur texture,
--ar 16:9 --v 6
```

**高级示例：**
```
主体：
A futuristic cityscape at sunset

风格：
cyberpunk style, neon lights, inspired by Blade Runner

细节：
flying cars, holographic advertisements, 
rain-slicked streets reflecting neon signs,
towering skyscrapers with glowing windows

光线：
dramatic sunset lighting, purple and orange sky,
volumetric light rays through buildings

构图：
wide angle shot, street level perspective,
depth of field with bokeh effect

质量参数：
ultra detailed, 8k resolution, photorealistic,
cinematic composition

参数：
--ar 21:9 --v 6 --style raw --s 750

负面提示：
--no people, cars on ground, daytime, flat lighting
```

**Midjourney参数说明：**

| 参数 | 说明 | 示例 |
|------|------|------|
| --ar | 宽高比 | --ar 16:9, --ar 1:1 |
| --v | 版本 | --v 6, --v 5.2 |
| --s | 风格化程度 | --s 0-1000（默认100） |
| --c | 创意度 | --c 0-100 |
| --q | 质量 | --q 0.25, 0.5, 1, 2 |
| --style | 风格模式 | --style raw, --style cute |
| --no | 负面提示 | --no text, watermark |

### 11.2.3 Stable Diffusion Prompt设计

**Prompt结构：**
```
正面Prompt：
[主体], [风格], [质量词], [细节描述]

负面Prompt：
[不想要的元素]

参数：
Steps, CFG Scale, Sampler, Seed
```

**示例：**

**正面Prompt：**
```
masterpiece, best quality, ultra detailed,
a beautiful anime girl with long silver hair,
blue eyes, wearing a white dress,
standing in a flower field,
cherry blossoms falling,
soft sunlight, bokeh background,
Studio Ghibli style,
8k wallpaper, highly detailed face
```

**负面Prompt：**
```
lowres, bad anatomy, bad hands, text, error,
missing fingers, extra digit, fewer digits,
cropped, worst quality, low quality,
normal quality, jpeg artifacts, signature,
watermark, username, blurry, bad feet
```

**参数设置：**
```
Steps: 30-50
CFG Scale: 7-12
Sampler: DPM++ 2M Karras / Euler a
Size: 512x768 或 768x512
```

### 11.2.4 DALL-E 3 Prompt设计

**特点：**
- 更好的文本理解
- 自动优化Prompt
- 更准确的细节控制

**示例：**
```
Create an image of a cozy coffee shop interior.
The scene should include:
- Warm, ambient lighting from vintage Edison bulbs
- A wooden counter with an espresso machine
- Shelves filled with coffee beans in glass jars
- A few customers sitting at small tables
- Large windows showing a rainy street outside
- Plants hanging from the ceiling
- Chalkboard menu on the wall
- Warm color palette with browns, creams, and soft yellows
- Photorealistic style with attention to textures
```

### 11.2.5 文生图最佳实践

**1. 主体描述要具体**
```
❌ "a dog"
✅ "a golden retriever puppy with fluffy fur, 
    sitting on grass, tongue out, happy expression"
```

**2. 使用质量词**
```
高质量词汇：
- masterpiece, best quality, ultra detailed
- 8k, 4k, high resolution
- professional photography
- award winning
- highly detailed
```

**3. 指定艺术风格**
```
风格参考：
- 艺术家：in the style of Van Gogh, Monet
- 艺术运动：impressionism, surrealism
- 媒介：oil painting, watercolor, digital art
- 时代：Renaissance, Art Nouveau
```

**4. 控制光线和氛围**
```
光线描述：
- golden hour lighting
- soft diffused light
- dramatic side lighting
- neon lights
- volumetric lighting

氛围描述：
- cozy atmosphere
- mysterious mood
- energetic vibe
- peaceful ambiance
```

**5. 指定视角和构图**
```
视角：
- bird's eye view（俯视）
- worm's eye view（仰视）
- eye level（平视）
- close-up, medium shot, wide shot

构图：
- rule of thirds
- centered composition
- symmetrical
- dynamic angle
```

**6. 使用权重控制**
```
Stable Diffusion权重语法：
(keyword:1.5)  # 增强
(keyword:0.8)  # 减弱

示例：
(beautiful face:1.3), (detailed eyes:1.2), 
(background:0.7)
```

---

## 11.3 图生文（Image-to-Text）

### 11.3.1 图像理解

**应用场景：**
- 图像描述生成
- 图像问答
- 视觉内容分析
- 辅助视障人士

**Prompt模板：**

```
请分析这张图片：

[上传图片]

分析要求：
1. 整体描述：场景、主体、背景
2. 细节观察：颜色、纹理、光线
3. 情感氛围：传达的感觉和情绪
4. 技术分析：构图、视角、技法
5. 应用建议：适合用于什么场景

输出格式：
## 整体描述
## 细节分析
## 情感氛围
## 技术评价
## 应用建议
```

### 11.3.2 图像问答

**示例1：产品分析**
```
[上传产品图片]

请分析这个产品：
1. 产品类别和名称
2. 主要特征和卖点
3. 目标用户群
4. 价格定位（基于外观判断）
5. 营销建议
```

**示例2：场景理解**
```
[上传场景图片]

请描述这个场景：
1. 地点和环境
2. 时间（白天/夜晚/季节）
3. 人物活动（如有）
4. 氛围和情绪
5. 可能的故事背景
```

### 11.3.3 图像转文案

**Prompt模板：**
```
[上传图片]

请为这张图片撰写{类型}文案：

文案类型：{社交媒体/广告/产品描述}

要求：
- 长度：{字数}
- 风格：{风格描述}
- 重点：{突出什么}
- 受众：{目标受众}
- 包含：{必须包含的元素}

输出格式：
{指定格式}
```

**实战示例：**
```
[上传咖啡店照片]

请为这张图片撰写Instagram文案：

文案类型：社交媒体推广

要求：
- 长度：100-150字
- 风格：温暖、文艺、生活化
- 重点：突出氛围和体验
- 受众：25-35岁都市白领
- 包含：
  * 场景描述
  * 情感共鸣
  * 行动号召
  * 3-5个相关hashtag

输出格式：
[文案正文]
[Hashtags]
```

---

## 11.4 视频生成

### 11.4.1 文生视频Prompt

**Sora Prompt示例：**

```
A stylish woman walks down a Tokyo street 
filled with warm glowing neon and animated city signage. 
She wears a black leather jacket, a long red dress, and black boots, 
and carries a black purse. 
She wears sunglasses and red lipstick. 
She walks confidently and casually. 
The street is damp and reflective, 
creating a mirror effect of the colorful lights. 
Many pedestrians walk about.
```

**Prompt结构：**
```
[主体动作] + [环境描述] + [视觉细节] + [氛围] + [镜头运动]
```

**完整模板：**
```
主体和动作：
{谁在做什么，动作要具体}

环境和场景：
{在哪里，周围有什么}

视觉风格：
{色彩、光线、质感}

镜头运动：
{摄像机如何移动}

时长和节奏：
{快慢节奏}

技术参数：
{分辨率、帧率等}
```

### 11.4.2 视频编辑Prompt

**Runway Gen-2示例：**

```
输入：[上传视频]

编辑要求：
Transform this video into a watercolor painting style.
Maintain the original motion and composition.
Use soft, pastel colors.
Add a dreamy, artistic atmosphere.
Keep the duration at 5 seconds.
```

---

## 11.5 音频生成

### 11.5.1 文生音乐

**MusicGen Prompt：**

```
Genre: Lo-fi hip hop
Mood: Relaxing, peaceful, contemplative
Instruments: Piano, soft drums, vinyl crackle
Tempo: 80-90 BPM
Style: Similar to Nujabes, chill beats
Duration: 2 minutes
```

### 11.5.2 文生语音

**Prompt模板：**
```
Text: {要转换的文本}

Voice characteristics:
- Gender: {male/female}
- Age: {young/middle-aged/elderly}
- Accent: {accent type}
- Tone: {friendly/professional/energetic}
- Speed: {slow/normal/fast}
- Emotion: {happy/sad/neutral/excited}
```

---

## 11.6 跨模态应用

### 11.6.1 图文结合

**场景：生成配图文章**

**步骤1：规划内容**
```
请为"{主题}"规划一篇图文并茂的文章：

要求：
- 文章长度：1000字
- 配图数量：5张
- 为每张配图提供：
  * 位置（在文章的哪个部分）
  * 作用（说明什么）
  * 图片Prompt（用于生成图片）
```

**步骤2：生成文本**
```
请撰写文章正文...
```

**步骤3：生成图片**
```
使用步骤1中的图片Prompt生成配图
```

**步骤4：整合**
```
将文本和图片整合成完整文章
```

### 11.6.2 视频脚本到成片

**工作流：**

```
1. 文本脚本
   ↓
2. 分镜头脚本（文本描述每个镜头）
   ↓
3. 生成关键帧图片（文生图）
   ↓
4. 生成视频片段（图生视频）
   ↓
5. 生成配音（文生语音）
   ↓
6. 生成背景音乐（文生音乐）
   ↓
7. 整合成片
```

**分镜头Prompt示例：**
```
请将以下视频脚本转换为分镜头描述：

脚本：
{视频脚本}

要求：
每个镜头包含：
1. 镜头编号
2. 时长
3. 画面描述（详细，可用于生成图片）
4. 镜头运动
5. 音效/配乐建议
6. 旁白/对白

输出格式：
## 镜头1（0:00-0:05）
**画面：** ...
**运动：** ...
**音效：** ...
**旁白：** ...
```

---

## 💡 本章要点

1. **理解模态特点**：不同模态有不同的Prompt方式
2. **文生图重细节**：越具体越好，使用质量词和风格词
3. **图生文重分析**：明确分析维度和输出要求
4. **跨模态需规划**：复杂应用需要工作流设计
5. **持续实验**：多模态Prompt需要大量实践

---

## 🎯 实战练习

### 练习1：文生图
为以下场景设计Midjourney Prompt：
"一个未来感的图书馆"

### 练习2：图生文
上传一张图片，让AI生成3种不同风格的文案。

### 练习3：跨模态项目
设计一个短视频项目的完整工作流。

---

[← 上一章](./10-Prompt安全与伦理.md) | [返回目录](../README.md) | [下一章：Prompt工程最佳实践 →](./12-Prompt工程最佳实践.md)

