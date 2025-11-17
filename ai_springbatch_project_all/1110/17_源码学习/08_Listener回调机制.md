# Listener 回调机制

深入理解 Spring Batch 中 Listener 的实现原理。

## 📚 学习目标

- ✅ 理解 Listener 的接口设计
- ✅ 掌握各种 Listener 的实现
- ✅ 理解回调机制的流程
- ✅ 掌握 Listener 的注册方式
- ✅ 掌握 Listener 的执行顺序

## 🏗️ Listener 架构

### 接口层次

```
StepListener
    ├─ StepExecutionListener
    ├─ ItemReadListener<T>
    ├─ ItemProcessListener<I, O>
    ├─ ItemWriteListener<T>
    ├─ SkipListener<T, S>
    └─ ChunkListener

JobListener
    ├─ JobExecutionListener
    └─ ...
```

## 🔑 关键类分析

### 1. StepExecutionListener 接口

**源码位置**：`org.springframework.batch.core.listener.StepExecutionListener`

```java
public interface StepExecutionListener extends StepListener {
    
    /**
     * Step 开始前调用
     */
    void beforeStep(StepExecution stepExecution);
    
    /**
     * Step 完成后调用
     */
    ExitStatus afterStep(StepExecution stepExecution);
}
```

### 2. ItemReadListener 接口

**源码位置**：`org.springframework.batch.core.listener.ItemReadListener`

```java
public interface ItemReadListener<T> extends StepListener {
    
    /**
     * 读取前调用
     */
    void beforeRead();
    
    /**
     * 读取后调用
     */
    void afterRead(T item);
    
    /**
     * 读取异常时调用
     */
    void onReadError(Exception ex);
}
```

### 3. ItemProcessListener 接口

**源码位置**：`org.springframework.batch.core.listener.ItemProcessListener`

```java
public interface ItemProcessListener<I, O> extends StepListener {
    
    /**
     * 处理前调用
     */
    void beforeProcess(I item);
    
    /**
     * 处理后调用
     */
    void afterProcess(I item, O result);
    
    /**
     * 处理异常时调用
     */
    void onProcessError(I item, Exception e);
}
```

### 4. ItemWriteListener 接口

**源码位置**：`org.springframework.batch.core.listener.ItemWriteListener`

```java
public interface ItemWriteListener<T> extends StepListener {
    
    /**
     * 写入前调用
     */
    void beforeWrite(Chunk<? extends T> items);
    
    /**
     * 写入后调用
     */
    void afterWrite(Chunk<? extends T> items);
    
    /**
     * 写入异常时调用
     */
    void onWriteError(Exception exception, Chunk<? extends T> items);
}
```

### 5. SkipListener 接口

**源码位置**：`org.springframework.batch.core.listener.SkipListener`

```java
public interface SkipListener<T, S> extends StepListener {
    
    /**
     * 读取时跳过调用
     */
    void onSkipInRead(Throwable t);
    
    /**
     * 处理时跳过调用
     */
    void onSkipInProcess(T item, Throwable t);
    
    /**
     * 写入时跳过调用
     */
    void onSkipInWrite(S item, Throwable t);
}
```

### 6. ChunkListener 接口

**源码位置**：`org.springframework.batch.core.listener.ChunkListener`

```java
public interface ChunkListener extends StepListener {
    
    /**
     * Chunk 处理前调用
     */
    void beforeChunk(ChunkContext context);
    
    /**
     * Chunk 处理后调用
     */
    void afterChunk(ChunkContext context);
    
    /**
     * Chunk 处理异常时调用
     */
    void afterChunkError(ChunkContext context);
}
```

### 7. JobExecutionListener 接口

**源码位置**：`org.springframework.batch.core.listener.JobExecutionListener`

```java
public interface JobExecutionListener {
    
    /**
     * Job 开始前调用
     */
    void beforeJob(JobExecution jobExecution);
    
    /**
     * Job 完成后调用
     */
    void afterJob(JobExecution jobExecution);
}
```

## 💻 配置示例

### 1. StepExecutionListener 实现

```java
@Component
public class CustomStepExecutionListener implements StepExecutionListener {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomStepExecutionListener.class);
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        logger.info("Step {} started", stepExecution.getStepName());
        logger.info("Job parameters: {}", 
            stepExecution.getJobExecution().getJobParameters());
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        logger.info("Step {} completed", stepExecution.getStepName());
        logger.info("Read count: {}", stepExecution.getReadCount());
        logger.info("Write count: {}", stepExecution.getWriteCount());
        logger.info("Skip count: {}", stepExecution.getSkipCount());
        
        return stepExecution.getExitStatus();
    }
}
```

### 2. ItemReadListener 实现

```java
@Component
public class CustomItemReadListener implements ItemReadListener<User> {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomItemReadListener.class);
    
    @Override
    public void beforeRead() {
        logger.debug("About to read an item");
    }
    
    @Override
    public void afterRead(User item) {
        logger.debug("Successfully read item: {}", item.getId());
    }
    
    @Override
    public void onReadError(Exception ex) {
        logger.error("Error reading item", ex);
    }
}
```

### 3. ItemProcessListener 实现

```java
@Component
public class CustomItemProcessListener 
        implements ItemProcessListener<User, UserDTO> {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomItemProcessListener.class);
    
    @Override
    public void beforeProcess(User item) {
        logger.debug("Processing item: {}", item.getId());
    }
    
    @Override
    public void afterProcess(User item, UserDTO result) {
        logger.debug("Processed item: {} -> {}", item.getId(), result.getId());
    }
    
    @Override
    public void onProcessError(User item, Exception e) {
        logger.error("Error processing item: {}", item.getId(), e);
    }
}
```

### 4. ItemWriteListener 实现

```java
@Component
public class CustomItemWriteListener implements ItemWriteListener<UserDTO> {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomItemWriteListener.class);
    
    @Override
    public void beforeWrite(Chunk<? extends UserDTO> items) {
        logger.info("About to write {} items", items.size());
    }
    
    @Override
    public void afterWrite(Chunk<? extends UserDTO> items) {
        logger.info("Successfully wrote {} items", items.size());
    }
    
    @Override
    public void onWriteError(Exception exception, 
                            Chunk<? extends UserDTO> items) {
        logger.error("Error writing {} items", items.size(), exception);
    }
}
```

### 5. SkipListener 实现

```java
@Component
public class CustomSkipListener implements SkipListener<User, UserDTO> {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomSkipListener.class);
    
    @Override
    public void onSkipInRead(Throwable t) {
        logger.warn("Skipped during read", t);
    }
    
    @Override
    public void onSkipInProcess(User item, Throwable t) {
        logger.warn("Skipped during process: {}", item.getId(), t);
    }
    
    @Override
    public void onSkipInWrite(UserDTO item, Throwable t) {
        logger.warn("Skipped during write: {}", item.getId(), t);
    }
}
```

### 6. ChunkListener 实现

```java
@Component
public class CustomChunkListener implements ChunkListener {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomChunkListener.class);
    
    @Override
    public void beforeChunk(ChunkContext context) {
        logger.info("Chunk started");
    }
    
    @Override
    public void afterChunk(ChunkContext context) {
        logger.info("Chunk completed");
    }
    
    @Override
    public void afterChunkError(ChunkContext context) {
        logger.error("Chunk error");
    }
}
```

### 7. JobExecutionListener 实现

```java
@Component
public class CustomJobExecutionListener implements JobExecutionListener {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(CustomJobExecutionListener.class);
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        logger.info("Job {} started", jobExecution.getJobInstance().getJobName());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        logger.info("Job {} completed with status: {}", 
            jobExecution.getJobInstance().getJobName(),
            jobExecution.getStatus());
    }
}
```

### 8. 注册 Listener

```java
@Bean
public Step processStep(JobRepository jobRepository,
                       PlatformTransactionManager transactionManager,
                       CustomStepExecutionListener stepListener,
                       CustomItemReadListener readListener,
                       CustomItemProcessListener processListener,
                       CustomItemWriteListener writeListener,
                       CustomSkipListener skipListener,
                       CustomChunkListener chunkListener) {
    
    return new StepBuilder("processStep", jobRepository)
            .<User, UserDTO>chunk(100, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .listener(stepListener)
            .listener(readListener)
            .listener(processListener)
            .listener(writeListener)
            .listener(skipListener)
            .listener(chunkListener)
            .faultTolerant()
            .skip(Exception.class)
            .skipLimit(10)
            .build();
}

@Bean
public Job processJob(JobRepository jobRepository,
                     Step processStep,
                     CustomJobExecutionListener jobListener) {
    
    return new JobBuilder("processJob", jobRepository)
            .start(processStep)
            .listener(jobListener)
            .build();
}
```

## 🔄 Listener 执行流程

### 完整的 Listener 调用顺序

```
Job 开始
    ↓
JobExecutionListener.beforeJob()
    ↓
Step 开始
    ↓
StepExecutionListener.beforeStep()
    ↓
Chunk 开始
    ↓
ChunkListener.beforeChunk()
    ↓
读取数据
    ↓
ItemReadListener.beforeRead()
    ↓
ItemReader.read()
    ↓
ItemReadListener.afterRead()
    ↓
处理数据
    ↓
ItemProcessListener.beforeProcess()
    ↓
ItemProcessor.process()
    ↓
ItemProcessListener.afterProcess()
    ↓
写入数据
    ↓
ItemWriteListener.beforeWrite()
    ↓
ItemWriter.write()
    ↓
ItemWriteListener.afterWrite()
    ↓
ChunkListener.afterChunk()
    ↓
重复 Chunk 处理
    ↓
StepExecutionListener.afterStep()
    ↓
Step 完成
    ↓
JobExecutionListener.afterJob()
    ↓
Job 完成
```

## 📊 Listener 对比

### 不同 Listener 的用途

```
Listener 类型              | 触发时机 | 用途
StepExecutionListener      | Step 前后 | 统计信息、初始化
ItemReadListener           | 读取前后 | 日志、监控
ItemProcessListener        | 处理前后 | 日志、监控
ItemWriteListener          | 写入前后 | 日志、监控
SkipListener               | 跳过时 | 记录跳过的数据
ChunkListener              | Chunk 前后 | 事务管理、监控
JobExecutionListener       | Job 前后 | 统计信息、通知
```

## 🎯 最佳实践

### 1. 使用注解方式

```java
@Component
public class AnnotationListener {
    
    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        // ...
    }
    
    @AfterStep
    public ExitStatus afterStep(StepExecution stepExecution) {
        // ...
        return stepExecution.getExitStatus();
    }
}
```

### 2. 监控和统计

```java
@Component
public class MonitoringListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        stepExecution.getExecutionContext()
            .put("startTime", System.currentTimeMillis());
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        long startTime = (long) stepExecution.getExecutionContext()
            .get("startTime");
        long duration = System.currentTimeMillis() - startTime;
        
        logger.info("Step duration: {} ms", duration);
        logger.info("Read: {}, Write: {}, Skip: {}", 
            stepExecution.getReadCount(),
            stepExecution.getWriteCount(),
            stepExecution.getSkipCount());
        
        return stepExecution.getExitStatus();
    }
}
```

### 3. 错误处理

```java
@Component
public class ErrorHandlingListener implements SkipListener<User, UserDTO> {
    
    @Override
    public void onSkipInRead(Throwable t) {
        logger.error("Read error, skipping", t);
        // 记录到数据库或发送告警
    }
    
    @Override
    public void onSkipInProcess(User item, Throwable t) {
        logger.error("Process error for item: {}", item.getId(), t);
        // 记录到数据库或发送告警
    }
    
    @Override
    public void onSkipInWrite(UserDTO item, Throwable t) {
        logger.error("Write error for item: {}", item.getId(), t);
        // 记录到数据库或发送告警
    }
}
```

## 🐛 常见问题

### Q1: Listener 的执行顺序是什么？

**A**: 按照注册顺序执行，同一类型的 Listener 按注册顺序调用。

### Q2: 如何在 Listener 中访问 ExecutionContext？

**A**: 通过 StepExecution 或 ChunkContext 获取 ExecutionContext。

### Q3: Listener 中的异常如何处理？

**A**: Listener 中的异常会导致 Step 失败，需要在 Listener 中处理。

## 📚 推荐阅读

- [Spring Batch Listener 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/listeners.html)

---

**下一章**：[错误处理和重试机制](./09_错误处理和重试机制.md)

**祝你学习愉快！** 🎉

