# Step 事务控制机制

深入理解 Spring Batch 中 Step 的事务管理机制。

## 📚 学习目标

- ✅ 理解 Step 的事务管理
- ✅ 掌握 TransactionManager 的作用
- ✅ 理解 Chunk 级别的事务
- ✅ 掌握事务的提交和回滚
- ✅ 理解事务隔离级别

## 🏗️ 事务管理架构

### 事务处理流程

```
Step.execute()
    ↓
Transaction.begin()
    ↓
ChunkProvider.provide()  ← 读取数据
    ↓
ChunkProcessor.process() ← 处理数据
    ↓
ItemWriter.write()       ← 写入数据
    ↓
Transaction.commit()     ← 提交事务
    ↓
如果异常 → Transaction.rollback()
```

## 🔑 关键类分析

### 1. ChunkOrientedTasklet

**源码位置**：`org.springframework.batch.core.step.item.ChunkOrientedTasklet`

```java
public class ChunkOrientedTasklet<I, O> implements Tasklet {
    
    private ItemReader<? extends I> itemReader;
    private ItemProcessor<? super I, ? extends O> itemProcessor;
    private ItemWriter<? super O> itemWriter;
    private ChunkProvider<I> chunkProvider;
    private ChunkProcessor<I> chunkProcessor;
    private PlatformTransactionManager transactionManager;
    
    @Override
    public RepeatStatus execute(StepContribution contribution, 
                                ChunkContext chunkContext) throws Exception {
        
        Chunk<I> inputs = null;
        Chunk<O> outputs = null;
        
        try {
            // 1. 开始事务
            TransactionStatus status = transactionManager.getTransaction(
                new DefaultTransactionDefinition()
            );
            
            try {
                // 2. 读取数据
                inputs = chunkProvider.provide(contribution);
                
                // 3. 处理数据
                if (inputs != null && inputs.isBusy()) {
                    outputs = chunkProcessor.process(contribution, inputs);
                }
                
                // 4. 写入数据
                chunkProcessor.write(contribution, outputs);
                
                // 5. 提交事务
                transactionManager.commit(status);
                
            } catch (Exception e) {
                // 6. 回滚事务
                transactionManager.rollback(status);
                throw e;
            }
            
        } catch (Exception e) {
            // 处理异常
            contribution.setExitStatus(ExitStatus.FAILED);
        }
        
        return RepeatStatus.CONTINUABLE;
    }
}
```

### 2. TransactionManager 接口

**源码位置**：`org.springframework.transaction.PlatformTransactionManager`

```java
public interface PlatformTransactionManager extends TransactionManager {
    
    /**
     * 开始事务
     */
    TransactionStatus getTransaction(TransactionDefinition definition) 
        throws TransactionException;
    
    /**
     * 提交事务
     */
    void commit(TransactionStatus status) throws TransactionException;
    
    /**
     * 回滚事务
     */
    void rollback(TransactionStatus status) throws TransactionException;
}
```

### 3. TransactionStatus

**源码位置**：`org.springframework.transaction.TransactionStatus`

```java
public interface TransactionStatus extends SavepointManager, Flushable {
    
    /**
     * 返回是否是新事务
     */
    boolean isNewTransaction();
    
    /**
     * 返回是否有保存点
     */
    boolean hasSavepoint();
    
    /**
     * 设置仅回滚标记
     */
    void setRollbackOnly();
    
    /**
     * 返回是否标记为仅回滚
     */
    boolean isRollbackOnly();
    
    /**
     * 刷新底层会话
     */
    void flush();
    
    /**
     * 返回事务是否已完成
     */
    boolean isCompleted();
}
```

### 4. DefaultTransactionDefinition

**源码位置**：`org.springframework.transaction.support.DefaultTransactionDefinition`

```java
public class DefaultTransactionDefinition implements TransactionDefinition, Serializable {
    
    private int propagationBehavior = PROPAGATION_REQUIRED;
    private int isolationLevel = ISOLATION_DEFAULT;
    private int timeout = TIMEOUT_DEFAULT;
    private boolean readOnly = false;
    private String name;
    
    // 传播行为
    public static final int PROPAGATION_REQUIRED = 0;
    public static final int PROPAGATION_SUPPORTS = 1;
    public static final int PROPAGATION_MANDATORY = 2;
    public static final int PROPAGATION_REQUIRES_NEW = 3;
    public static final int PROPAGATION_NOT_SUPPORTED = 4;
    public static final int PROPAGATION_NEVER = 5;
    public static final int PROPAGATION_NESTED = 6;
    
    // 隔离级别
    public static final int ISOLATION_DEFAULT = -1;
    public static final int ISOLATION_READ_UNCOMMITTED = 1;
    public static final int ISOLATION_READ_COMMITTED = 2;
    public static final int ISOLATION_REPEATABLE_READ = 4;
    public static final int ISOLATION_SERIALIZABLE = 8;
}
```

## 💻 事务配置示例

### 1. 基本事务配置

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public Step transactionalStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
        return new StepBuilder("transactionalStep", jobRepository)
                .<String, String>chunk(100, transactionManager)
                .reader(itemReader())
                .processor(itemProcessor())
                .writer(itemWriter())
                .build();
    }
}
```

### 2. 自定义事务定义

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public Step customTransactionStep(JobRepository jobRepository,
                                      PlatformTransactionManager transactionManager) {
        
        DefaultTransactionDefinition transactionDefinition = 
            new DefaultTransactionDefinition();
        
        // 设置隔离级别
        transactionDefinition.setIsolationLevel(
            TransactionDefinition.ISOLATION_READ_COMMITTED
        );
        
        // 设置传播行为
        transactionDefinition.setPropagationBehavior(
            TransactionDefinition.PROPAGATION_REQUIRED
        );
        
        // 设置超时时间（秒）
        transactionDefinition.setTimeout(300);
        
        // 设置只读
        transactionDefinition.setReadOnly(false);
        
        return new StepBuilder("customTransactionStep", jobRepository)
                .<String, String>chunk(100, transactionManager)
                .reader(itemReader())
                .processor(itemProcessor())
                .writer(itemWriter())
                .build();
    }
}
```

### 3. 事务隔离级别配置

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public Step isolationLevelStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager) {
        
        // 创建自定义的 ChunkOrientedTasklet
        ChunkOrientedTasklet<String, String> tasklet = 
            new ChunkOrientedTasklet<>();
        
        // 配置事务定义
        DefaultTransactionDefinition definition = 
            new DefaultTransactionDefinition();
        
        // 设置隔离级别
        definition.setIsolationLevel(
            TransactionDefinition.ISOLATION_SERIALIZABLE
        );
        
        return new StepBuilder("isolationLevelStep", jobRepository)
                .<String, String>chunk(100, transactionManager)
                .reader(itemReader())
                .processor(itemProcessor())
                .writer(itemWriter())
                .build();
    }
}
```

## 🔄 事务传播行为

### 1. PROPAGATION_REQUIRED（默认）

```
如果当前存在事务，则加入该事务
如果当前不存在事务，则创建新事务

Step 事务
    ↓
ItemReader 事务（加入 Step 事务）
    ↓
ItemProcessor 事务（加入 Step 事务）
    ↓
ItemWriter 事务（加入 Step 事务）
```

### 2. PROPAGATION_REQUIRES_NEW

```
总是创建新事务，如果当前存在事务，则挂起

Step 事务
    ↓
ItemReader 事务（新事务）
    ↓
ItemProcessor 事务（新事务）
    ↓
ItemWriter 事务（新事务）
```

### 3. PROPAGATION_NESTED

```
如果当前存在事务，则创建嵌套事务
如果当前不存在事务，则创建新事务

Step 事务
    ├─ ItemReader 事务（嵌套）
    ├─ ItemProcessor 事务（嵌套）
    └─ ItemWriter 事务（嵌套）
```

## 🔒 事务隔离级别

### 1. ISOLATION_READ_UNCOMMITTED

```
允许读取未提交的数据
可能出现脏读、不可重复读、幻读

性能：最高
安全性：最低
```

### 2. ISOLATION_READ_COMMITTED

```
只允许读取已提交的数据
可能出现不可重复读、幻读

性能：中等
安全性：中等
```

### 3. ISOLATION_REPEATABLE_READ

```
在事务期间，多次读取同一数据的结果一致
可能出现幻读

性能：较低
安全性：较高
```

### 4. ISOLATION_SERIALIZABLE

```
完全隔离，事务串行执行
不会出现脏读、不可重复读、幻读

性能：最低
安全性：最高
```

## 💡 事务处理最佳实践

### 1. 合理设置 Chunk 大小

```java
// 太小的 Chunk 会导致频繁的事务提交
.chunk(10, transactionManager)  // ❌ 不推荐

// 合理的 Chunk 大小
.chunk(100, transactionManager) // ✅ 推荐

// 太大的 Chunk 会导致内存溢出
.chunk(10000, transactionManager) // ❌ 不推荐
```

### 2. 设置合理的超时时间

```java
DefaultTransactionDefinition definition = 
    new DefaultTransactionDefinition();

// 设置超时时间为 5 分钟
definition.setTimeout(300);
```

### 3. 使用只读事务

```java
// 对于只读操作，设置只读标记可以提升性能
definition.setReadOnly(true);
```

### 4. 处理异常

```java
@Component
public class ErrorHandlingItemWriter implements ItemWriter<String> {
    
    @Override
    public void write(Chunk<? extends String> items) throws Exception {
        try {
            // 写入数据
            for (String item : items) {
                // 写入操作
            }
        } catch (Exception e) {
            // 记录错误
            logger.error("Error writing items", e);
            
            // 抛出异常，触发事务回滚
            throw new ItemWriterException("Failed to write items", e);
        }
    }
}
```

## 🐛 常见问题

### Q1: 为什么事务没有回滚？

**A**: 可能的原因：
1. 异常被捕获，没有重新抛出
2. 异常类型不是 RuntimeException
3. 事务配置不正确

### Q2: 如何在 ItemProcessor 中手动回滚事务？

**A**: 可以通过 StepContribution 标记为仅回滚：

```java
@Component
public class RollbackItemProcessor implements ItemProcessor<String, String> {
    
    @Override
    public String process(String item) throws Exception {
        if (shouldRollback(item)) {
            // 标记为仅回滚
            throw new RuntimeException("Rollback this chunk");
        }
        return item;
    }
}
```

### Q3: 如何实现部分数据的跳过而不回滚整个事务？

**A**: 使用 Skip 机制：

```java
@Bean
public Step skipStep(JobRepository jobRepository,
                     PlatformTransactionManager transactionManager) {
    return new StepBuilder("skipStep", jobRepository)
            .<String, String>chunk(100, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .faultTolerant()
            .skip(Exception.class)
            .skipLimit(10)
            .build();
}
```

## 📊 事务性能对比

```
隔离级别              | 性能 | 安全性 | 脏读 | 不可重复读 | 幻读
READ_UNCOMMITTED     | 最高 | 最低  | ✓   | ✓        | ✓
READ_COMMITTED       | 中等 | 中等  | ✗   | ✓        | ✓
REPEATABLE_READ      | 较低 | 较高  | ✗   | ✗        | ✓
SERIALIZABLE         | 最低 | 最高  | ✗   | ✗        | ✗
```

## 📚 推荐阅读

- [Spring Transaction Management](https://docs.spring.io/spring-framework/docs/current/reference/html/data-access.html#transaction)
- [Spring Batch Transaction Management](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html#transactionManagement)

---

**下一章**：[Step 线程池使用原理](./03_Step线程池使用原理.md)

**祝你学习愉快！** 🎉

