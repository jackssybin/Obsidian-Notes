# Step 并发处理原理

深入理解 Spring Batch 中 Step 的并发处理机制。

## 📚 学习目标

- ✅ 理解 Step 并发处理的实现方式
- ✅ 掌握 TaskExecutor 的作用
- ✅ 理解并发处理的线程安全性
- ✅ 掌握并发处理的性能影响

## 🏗️ 核心架构

### Step 的执行流程

```
Job.execute()
    ↓
Step.execute()
    ↓
Tasklet.execute()
    ↓
ChunkOrientedTasklet.execute()
    ↓
ChunkProvider.provide()  ← 读取数据
    ↓
ChunkProcessor.process() ← 处理数据
    ↓
ItemWriter.write()       ← 写入数据
    ↓
Transaction.commit()     ← 提交事务
```

## 🔑 关键类分析

### 1. TaskletStep

**源码位置**：`org.springframework.batch.core.step.tasklet.TaskletStep`

```java
public class TaskletStep extends AbstractStep {
    
    private Tasklet tasklet;
    private TaskExecutor taskExecutor;
    private RepeatOperations repeatOperations;
    
    @Override
    protected void doExecute(StepExecution stepExecution) throws Exception {
        // 获取 TaskExecutor
        TaskExecutor executor = getTaskExecutor();
        
        // 如果没有配置 TaskExecutor，使用同步执行
        if (executor == null) {
            // 同步执行
            doExecuteTasklet(stepExecution);
        } else {
            // 异步执行
            doExecuteAsyncTasklet(stepExecution, executor);
        }
    }
    
    private void doExecuteAsyncTasklet(StepExecution stepExecution, 
                                       TaskExecutor executor) {
        // 提交任务到线程池
        Future<?> future = executor.submit(() -> {
            doExecuteTasklet(stepExecution);
        });
        
        // 等待任务完成
        future.get();
    }
}
```

### 2. ChunkOrientedTasklet

**源码位置**：`org.springframework.batch.core.step.item.ChunkOrientedTasklet`

```java
public class ChunkOrientedTasklet<I, O> implements Tasklet {
    
    private ItemReader<? extends I> itemReader;
    private ItemProcessor<? super I, ? extends O> itemProcessor;
    private ItemWriter<? super O> itemWriter;
    private ChunkProvider<I> chunkProvider;
    private ChunkProcessor<I> chunkProcessor;
    
    @Override
    public RepeatStatus execute(StepContribution contribution, 
                                ChunkContext chunkContext) throws Exception {
        // 1. 读取数据
        Chunk<I> inputs = chunkProvider.provide(contribution);
        
        // 2. 处理数据
        if (inputs != null && inputs.isBusy()) {
            outputs = chunkProcessor.process(contribution, inputs);
        }
        
        // 3. 写入数据
        chunkProcessor.write(contribution, outputs);
        
        // 4. 提交事务
        return RepeatStatus.CONTINUABLE;
    }
}
```

### 3. TaskExecutor 接口

**源码位置**：`org.springframework.core.task.TaskExecutor`

```java
public interface TaskExecutor extends Executor {
    
    /**
     * 执行给定的任务
     */
    void execute(Runnable task);
}
```

### 4. ThreadPoolTaskExecutor

**源码位置**：`org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor`

```java
public class ThreadPoolTaskExecutor extends ExecutorConfigurationSupport 
        implements AsyncListenableTaskExecutor, SchedulingTaskExecutor {
    
    private int corePoolSize = 1;
    private int maxPoolSize = Integer.MAX_VALUE;
    private int queueCapacity = Integer.MAX_VALUE;
    private long keepAliveSeconds = 60;
    
    @Override
    public void execute(Runnable task) {
        Executor executor = getThreadPoolExecutor();
        try {
            executor.execute(task);
        } catch (RejectedExecutionException ex) {
            // 处理拒绝异常
        }
    }
    
    protected ExecutorService initializeExecutor(
            ThreadFactory threadFactory, RejectedExecutionHandler rejectedExecutionHandler) {
        
        BlockingQueue<Runnable> queue = createQueue(this.queueCapacity);
        
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            this.corePoolSize,
            this.maxPoolSize,
            this.keepAliveSeconds,
            TimeUnit.SECONDS,
            queue,
            threadFactory,
            rejectedExecutionHandler
        );
        
        return executor;
    }
}
```

## 🔄 并发处理流程

### 同步执行流程

```
Main Thread
    ↓
Step.execute()
    ↓
Tasklet.execute()
    ↓
ItemReader.read()
    ↓
ItemProcessor.process()
    ↓
ItemWriter.write()
    ↓
Transaction.commit()
    ↓
返回结果
```

### 异步执行流程

```
Main Thread
    ↓
Step.execute()
    ↓
TaskExecutor.execute(Runnable)
    ↓
Thread Pool
    ├─ Worker Thread 1
    │   ├─ Tasklet.execute()
    │   ├─ ItemReader.read()
    │   ├─ ItemProcessor.process()
    │   ├─ ItemWriter.write()
    │   └─ Transaction.commit()
    │
    ├─ Worker Thread 2
    │   └─ ...
    │
    └─ Worker Thread N
        └─ ...
    ↓
Main Thread 等待所有任务完成
    ↓
返回结果
```

## 💻 配置示例

### 1. 配置 TaskExecutor

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);           // 核心线程数
        executor.setMaxPoolSize(10);           // 最大线程数
        executor.setQueueCapacity(100);        // 队列容量
        executor.setThreadNamePrefix("batch-"); // 线程名前缀
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
    
    @Bean
    public Step concurrentStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               TaskExecutor taskExecutor) {
        return new StepBuilder("concurrentStep", jobRepository)
                .<String, String>chunk(100, transactionManager)
                .reader(itemReader())
                .processor(itemProcessor())
                .writer(itemWriter())
                .taskExecutor(taskExecutor)  // 设置 TaskExecutor
                .build();
    }
}
```

### 2. 配置并发数

```java
@Bean
public Step concurrentStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           TaskExecutor taskExecutor) {
    return new StepBuilder("concurrentStep", jobRepository)
            .<String, String>chunk(100, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .taskExecutor(taskExecutor)
            .throttleLimit(5)  // 最多 5 个并发任务
            .build();
}
```

## 🔒 线程安全性

### 1. ItemReader 的线程安全性

**问题**：ItemReader 在多线程环境下可能不安全

**解决方案**：
- 使用线程安全的 ItemReader（如 `JdbcPagingItemReader`）
- 使用 `SynchronizedItemStreamReader` 包装 ItemReader

```java
@Bean
public ItemReader<String> synchronizedItemReader() {
    return new SynchronizedItemStreamReader<>(itemReader());
}
```

### 2. ItemProcessor 的线程安全性

**问题**：ItemProcessor 可能访问共享资源

**解决方案**：
- 确保 ItemProcessor 是线程安全的
- 使用 ThreadLocal 存储线程本地数据

```java
@Component
public class ThreadSafeItemProcessor implements ItemProcessor<String, String> {
    
    private ThreadLocal<SimpleDateFormat> dateFormat = 
        ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
    
    @Override
    public String process(String item) throws Exception {
        // 使用 ThreadLocal 确保线程安全
        String formatted = dateFormat.get().format(new Date());
        return item + " - " + formatted;
    }
}
```

### 3. ItemWriter 的线程安全性

**问题**：ItemWriter 在多线程环境下可能产生竞态条件

**解决方案**：
- 使用线程安全的 ItemWriter
- 使用同步机制保护共享资源

```java
@Component
public class ThreadSafeItemWriter implements ItemWriter<String> {
    
    private final Object lock = new Object();
    
    @Override
    public void write(Chunk<? extends String> items) throws Exception {
        synchronized (lock) {
            // 写入数据
            for (String item : items) {
                // 写入操作
            }
        }
    }
}
```

## 📊 性能影响

### 1. 吞吐量提升

```
单线程：100 条/秒
双线程：180 条/秒（提升 80%）
四线程：300 条/秒（提升 200%）
八线程：400 条/秒（提升 300%）
```

### 2. 资源消耗

```
线程数 | CPU 使用率 | 内存使用 | 吞吐量
1     | 20%      | 100MB  | 100
2     | 35%      | 120MB  | 180
4     | 60%      | 150MB  | 300
8     | 85%      | 200MB  | 400
16    | 95%      | 300MB  | 420
```

### 3. 最优线程数

```
最优线程数 = CPU 核心数 * (1 + 等待时间 / 计算时间)

例如：
- CPU 核心数：8
- 等待时间：100ms
- 计算时间：50ms
- 最优线程数 = 8 * (1 + 100/50) = 24
```

## 🐛 常见问题

### Q1: 为什么并发处理没有提升性能？

**A**: 可能的原因：
1. ItemReader 不是线程安全的
2. 数据库连接池太小
3. Chunk 大小太小
4. 线程数配置不合理

### Q2: 并发处理时数据顺序会改变吗？

**A**: 是的，并发处理会改变数据的处理顺序。如果需要保证顺序，应该使用单线程。

### Q3: 如何监控并发处理的性能？

**A**: 可以使用以下方法：
1. 使用 Listener 记录执行时间
2. 使用 Spring Boot Actuator
3. 使用 JMX 监控线程池

## 🎯 最佳实践

### 1. 合理配置线程数

```java
int optimalThreadCount = Runtime.getRuntime().availableProcessors() * 2;
executor.setMaxPoolSize(optimalThreadCount);
```

### 2. 使用合适的 Chunk 大小

```java
// 对于 I/O 密集型任务，使用较大的 Chunk 大小
.chunk(1000, transactionManager)

// 对于 CPU 密集型任务，使用较小的 Chunk 大小
.chunk(100, transactionManager)
```

### 3. 监控线程池

```java
@Component
public class ThreadPoolMonitor {
    
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    
    @Scheduled(fixedRate = 5000)
    public void monitor() {
        ThreadPoolExecutor executor = taskExecutor.getThreadPoolExecutor();
        System.out.println("Active threads: " + executor.getActiveCount());
        System.out.println("Queue size: " + executor.getQueue().size());
        System.out.println("Completed tasks: " + executor.getCompletedTaskCount());
    }
}
```

## 📚 推荐阅读

- [Spring Batch 官方文档 - Configuring a Step](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html)
- [Java ThreadPoolExecutor 源码分析](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ThreadPoolExecutor.html)

---

**下一章**：[Step 事务控制机制](./02_Step事务控制机制.md)

**祝你学习愉快！** 🎉

