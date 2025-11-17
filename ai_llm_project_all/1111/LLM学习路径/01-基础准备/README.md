# 第一阶段：基础准备

> 预计学习时间：1-2个月  
> 难度：⭐⭐☆☆☆

## 📋 本阶段目标

- 掌握Python编程基础
- 理解机器学习核心概念
- 熟悉深度学习基本原理
- 建立数学基础（线性代数、概率论、微积分）

## 📚 学习内容

### 1. 数学基础

#### 1.1 线性代数
- **必学内容**
  - 向量与矩阵运算
  - 矩阵乘法与转置
  - 特征值与特征向量
  - 奇异值分解（SVD）
  
- **学习资源**
  - 📖 [3Blue1Brown - 线性代数的本质](https://www.3blue1brown.com/topics/linear-algebra)
  - 📖 《线性代数及其应用》- Gilbert Strang
  - 💻 实践：使用NumPy实现矩阵运算

- **实践项目**
  - [矩阵运算实现](./code/01_matrix_operations.py)
  - [图像变换应用](./code/02_image_transformation.py)

#### 1.2 概率论与统计
- **必学内容**
  - 概率分布（正态分布、伯努利分布等）
  - 期望、方差、协方差
  - 贝叶斯定理
  - 最大似然估计
  
- **学习资源**
  - 📖 《概率论与数理统计》
  - 💻 实践：使用Python模拟概率分布

- **实践项目**
  - [概率分布可视化](./code/03_probability_distributions.py)
  - [贝叶斯推断示例](./code/04_bayesian_inference.py)

#### 1.3 微积分基础
- **必学内容**
  - 导数与偏导数
  - 梯度与梯度下降
  - 链式法则（反向传播的基础）
  - 泰勒展开
  
- **学习资源**
  - 📖 [3Blue1Brown - 微积分的本质](https://www.3blue1brown.com/topics/calculus)
  - 💻 实践：手动实现梯度下降算法

- **实践项目**
  - [梯度下降可视化](./code/05_gradient_descent.py)
  - [反向传播手动实现](./code/06_backpropagation.py)

### 2. Python编程基础

#### 2.1 Python核心语法
- 数据类型与结构（列表、字典、元组、集合）
- 函数与类
- 文件操作
- 异常处理
- 装饰器与生成器

#### 2.2 科学计算库
- **NumPy**：数组运算、广播机制
- **Pandas**：数据处理与分析
- **Matplotlib/Seaborn**：数据可视化

#### 2.3 实践项目
- [Python基础练习](./code/07_python_basics.py)
- [NumPy实战](./code/08_numpy_practice.py)
- [数据分析小项目](./code/09_data_analysis_project.py)

### 3. 机器学习基础

#### 3.1 核心概念
- **监督学习 vs 无监督学习**
- **训练集、验证集、测试集**
- **过拟合与欠拟合**
- **偏差-方差权衡**
- **交叉验证**

#### 3.2 经典算法
- 线性回归
- 逻辑回归
- 决策树
- 随机森林
- K-近邻（KNN）
- 支持向量机（SVM）
- K-means聚类

#### 3.3 学习资源
- 📖 Andrew Ng - Machine Learning (Coursera)
- 📖 《机器学习实战》
- 💻 Scikit-learn官方文档

#### 3.4 实践项目
- [线性回归房价预测](./projects/01_house_price_prediction/)
- [分类问题：鸢尾花识别](./projects/02_iris_classification/)
- [聚类分析：客户分群](./projects/03_customer_segmentation/)

### 4. 深度学习基础

#### 4.1 神经网络基础
- **感知机模型**
- **多层感知机（MLP）**
- **激活函数**（ReLU, Sigmoid, Tanh）
- **损失函数**（MSE, Cross-Entropy）
- **优化器**（SGD, Adam, RMSprop）
- **反向传播算法**

#### 4.2 深度学习框架
- **PyTorch基础**
  - Tensor操作
  - 自动微分（Autograd）
  - nn.Module使用
  - 数据加载（DataLoader）
  
- **TensorFlow/Keras**（可选）

#### 4.3 常见网络结构
- 全连接网络（FCN）
- 卷积神经网络（CNN）基础
- 循环神经网络（RNN）基础

#### 4.4 学习资源
- 📖 [Deep Learning Specialization - Andrew Ng](https://www.coursera.org/specializations/deep-learning)
- 📖 《动手学深度学习》（Dive into Deep Learning）
- 💻 [PyTorch官方教程](https://pytorch.org/tutorials/)

#### 4.5 实践项目
- [手写数字识别（MNIST）](./projects/04_mnist_classification/)
- [图像分类（CIFAR-10）](./projects/05_cifar10_classification/)
- [简单RNN文本生成](./projects/06_simple_text_generation/)

## ✅ 阶段检验

完成本阶段后，你应该能够：

- [ ] 熟练使用Python和NumPy进行数值计算
- [ ] 理解梯度下降和反向传播的数学原理
- [ ] 使用Scikit-learn实现经典机器学习算法
- [ ] 使用PyTorch搭建简单的神经网络
- [ ] 训练一个CNN模型进行图像分类
- [ ] 理解过拟合问题并知道如何缓解

## 📝 学习建议

1. **数学不要怕**：不需要成为数学家，理解核心概念即可
2. **多动手编码**：每个概念都要通过代码实现
3. **可视化理解**：使用图表帮助理解抽象概念
4. **循序渐进**：先理解简单模型，再学习复杂模型
5. **做笔记**：记录重要概念和代码片段

## 🔗 下一步

完成本阶段后，进入 [第二阶段：NLP与Transformer](../02-NLP与Transformer/README.md)

