# Job 和 Step 基础

这个项目演示了 Job 和 Step 的各种配置方式和高级用法。

## 学习目标

- ✅ 理解 Job 的生命周期
- ✅ 学会配置多个 Step
- ✅ 理解 Step 的执行流程
- ✅ 学会使用 Listener 监听 Job 和 Step 的执行
- ✅ 学会配置 Step 的条件执行

## 核心概念

### 1. Job 的生命周期

```
Job 启动
  ↓
JobExecutionListener.beforeJob()
  ↓
Step 1 执行
  ↓
Step 2 执行
  ↓
... (其他 Step)
  ↓
JobExecutionListener.afterJob()
  ↓
Job 完成
```

### 2. Step 的生命周期

```
Step 启动
  ↓
StepExecutionListener.beforeStep()
  ↓
Tasklet 执行 (或 Chunk 处理)
  ↓
StepExecutionListener.afterStep()
  ↓
Step 完成
```

### 3. 多 Step Job

```
Job
├── Step 1 (顺序执行)
├── Step 2 (顺序执行)
├── Step 3 (条件执行)
└── Step 4 (条件执行)
```

## 项目结构

```
src/main/java/com/example/batch/
├── JobStepApplication.java
├── config/
│   ├── MultiStepJobConfiguration.java    # 多 Step Job 配置
│   ├── ConditionalStepJobConfiguration.java  # 条件 Step 配置
│   └── ListenerConfiguration.java        # Listener 配置
├── listener/
│   ├── JobListener.java                  # Job 监听器
│   └── StepListener.java                 # Step 监听器
└── controller/
    └── JobController.java
```

## 代码示例

### 1. 多 Step Job

```java
@Bean
public Job multiStepJob(JobRepository jobRepository,
                        Step step1, Step step2, Step step3) {
    return new JobBuilder("multiStepJob", jobRepository)
            .start(step1)
            .next(step2)
            .next(step3)
            .build();
}
```

**说明**：
- `start()` 指定第一个 Step
- `next()` 指定下一个 Step
- Step 按顺序执行

### 2. 条件执行

```java
@Bean
public Job conditionalJob(JobRepository jobRepository,
                          Step step1, Step step2, Step step3) {
    return new JobBuilder("conditionalJob", jobRepository)
            .start(step1)
            .on("COMPLETED").to(step2)
            .from(step1).on("FAILED").to(step3)
            .end()
            .build();
}
```

**说明**：
- `on()` 指定条件（Step 的执行状态）
- `to()` 指定满足条件时执行的 Step
- `from()` 指定从哪个 Step 开始条件判断

### 3. 使用 Listener

```java
@Bean
public Job jobWithListener(JobRepository jobRepository,
                           Step step1,
                           JobListener jobListener) {
    return new JobBuilder("jobWithListener", jobRepository)
            .listener(jobListener)
            .start(step1)
            .build();
}
```

**说明**：
- `listener()` 添加 Job 监听器
- 监听器会在 Job 执行前后被调用

### 4. Job Listener 实现

```java
@Component
public class JobListener implements JobExecutionListener {
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("Job 开始执行: " + jobExecution.getJobInstance().getJobName());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("Job 执行完成: " + jobExecution.getStatus());
    }
}
```

### 5. Step Listener 实现

```java
@Component
public class StepListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        System.out.println("Step 开始执行: " + stepExecution.getStepName());
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        System.out.println("Step 执行完成: " + stepExecution.getStatus());
        return stepExecution.getExitStatus();
    }
}
```

## 常见 Step 执行状态

| 状态 | 说明 |
|------|------|
| COMPLETED | 成功完成 |
| FAILED | 执行失败 |
| STOPPED | 已停止 |
| ABANDONED | 已放弃 |
| UNKNOWN | 未知状态 |

## 条件执行示例

### 示例 1：根据 Step 状态决定下一步

```java
.start(step1)
.on("COMPLETED").to(step2)
.from(step1).on("FAILED").to(step3)
.end()
```

- 如果 step1 成功，执行 step2
- 如果 step1 失败，执行 step3

### 示例 2：使用通配符

```java
.start(step1)
.on("*").to(step2)
.end()
```

- `*` 表示任何状态都执行 step2

### 示例 3：使用 STOP 停止 Job

```java
.start(step1)
.on("FAILED").stop()
.end()
```

- 如果 step1 失败，停止 Job

## 运行项目

### 1. 编译项目

```bash
cd 03_Job_Step_基础
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动不同的 Job

```bash
# 多 Step Job
curl http://localhost:8080/api/job/run?jobName=multiStepJob

# 条件 Step Job
curl http://localhost:8080/api/job/run?jobName=conditionalJob

# 带 Listener 的 Job
curl http://localhost:8080/api/job/run?jobName=jobWithListener
```

## 预期输出

### 多 Step Job

```
Step 1 执行
Step 2 执行
Step 3 执行
Job 完成
```

### 条件 Step Job

```
Step 1 执行 (成功)
Step 2 执行 (因为 Step 1 成功)
Job 完成
```

或

```
Step 1 执行 (失败)
Step 3 执行 (因为 Step 1 失败)
Job 完成
```

### 带 Listener 的 Job

```
Job 开始执行: jobWithListener
Step 1 开始执行
Step 1 执行完成
Job 执行完成: COMPLETED
```

## 关键概念总结

### Job 的三种执行方式

1. **顺序执行**：Step 按顺序执行
   ```java
   .start(step1).next(step2).next(step3)
   ```

2. **条件执行**：根据 Step 状态决定下一步
   ```java
   .start(step1).on("COMPLETED").to(step2)
   ```

3. **并行执行**：多个 Step 并行执行（高级特性）
   ```java
   .start(step1).split(taskExecutor()).add(step2, step3)
   ```

### Listener 的作用

- **监控**：监控 Job 和 Step 的执行
- **日志**：记录执行过程
- **统计**：统计执行结果
- **通知**：发送执行通知

## 常见问题

### 1. Step 没有按预期执行

**原因**：条件配置不正确

**解决**：检查 `on()` 中的条件是否与 Step 的实际状态匹配

### 2. Listener 没有被调用

**原因**：Listener 没有被正确注册

**解决**：确保 Listener 被添加到 Job 或 Step 中

### 3. Job 执行失败

**原因**：某个 Step 执行失败

**解决**：查看日志，找出失败的 Step，修复问题

## 下一步

完成 Job 和 Step 基础后，建议：

1. 尝试创建更复杂的 Job 流程
2. 使用 Listener 实现自定义逻辑
3. 学习 Reader/Writer/Processor
4. 进入第四阶段：数据处理

## 参考资源

- [Spring Batch Job 配置](https://docs.spring.io/spring-batch/docs/current/reference/html/job.html)
- [Spring Batch Step 配置](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html)
- [Spring Batch Listener](https://docs.spring.io/spring-batch/docs/current/reference/html/listeners.html)

