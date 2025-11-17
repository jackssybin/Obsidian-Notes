# 并行处理

这个项目演示了 Spring Batch 中的并行处理技术，包括多线程处理、分片处理和异步处理。

## 学习目标

- ✅ 理解多线程处理的原理
- ✅ 学会配置分片处理
- ✅ 学会使用异步处理
- ✅ 理解并行处理的性能优化

## 并行处理方式

### 1. 多线程 Step

在单个 Step 中使用多个线程处理数据。

```
ItemReader (单线程)
  ↓
┌─────────────────────────────────┐
│ ItemProcessor (多线程)           │
│ ├─ 线程 1                        │
│ ├─ 线程 2                        │
│ └─ 线程 3                        │
└─────────────────────────────────┘
  ↓
ItemWriter (单线程)
```

### 2. 分片处理

将数据分成多个分片，每个分片由一个 Step 处理。

```
数据集
  ↓
分片 1 → Step 1 (线程 1)
分片 2 → Step 2 (线程 2)
分片 3 → Step 3 (线程 3)
  ↓
合并结果
```

### 3. 异步处理

使用异步任务处理数据。

```
ItemReader
  ↓
ItemProcessor (异步)
  ↓
ItemWriter
```

## 代码示例

### 1. 多线程 Step

```java
@Configuration
public class MultiThreadedStepConfiguration {
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("batch-thread-");
        executor.initialize();
        return executor;
    }
    
    @Bean
    public Step multiThreadedStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager,
                                  ItemReader<User> reader,
                                  ItemProcessor<User, User> processor,
                                  ItemWriter<User> writer,
                                  TaskExecutor taskExecutor) {
        return new StepBuilder("multiThreadedStep", jobRepository)
                .<User, User>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .taskExecutor(taskExecutor)  // 指定任务执行器
                .throttleLimit(10)           // 限制并发数
                .build();
    }
}
```

**说明**：
- `taskExecutor()` 定义线程池
- `taskExecutor(taskExecutor)` 指定使用多线程
- `throttleLimit(10)` 限制最多 10 个并发任务

### 2. 分片处理

```java
@Configuration
public class PartitioningConfiguration {
    
    @Bean
    public Partitioner partitioner() {
        return new RangePartitioner();
    }
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.initialize();
        return executor;
    }
    
    @Bean
    public Step partitionedStep(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager,
                                ItemReader<User> reader,
                                ItemProcessor<User, User> processor,
                                ItemWriter<User> writer) {
        return new StepBuilder("partitionedStep", jobRepository)
                .<User, User>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }
    
    @Bean
    public Step masterStep(JobRepository jobRepository,
                           Step partitionedStep,
                           Partitioner partitioner,
                           TaskExecutor taskExecutor) {
        return new StepBuilder("masterStep", jobRepository)
                .partitioner("partitionedStep", partitioner)
                .step(partitionedStep)
                .gridSize(4)  // 4 个分片
                .taskExecutor(taskExecutor)
                .build();
    }
}
```

**说明**：
- `partitioner()` 定义分片器
- `gridSize(4)` 创建 4 个分片
- 每个分片由一个线程处理

### 3. 分片器实现

```java
@Component
public class RangePartitioner implements Partitioner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        Map<String, ExecutionContext> result = new HashMap<>();
        
        // 获取数据总数
        long totalCount = userRepository.count();
        
        // 计算每个分片的大小
        long partitionSize = (totalCount + gridSize - 1) / gridSize;
        
        // 创建分片
        for (int i = 0; i < gridSize; i++) {
            ExecutionContext context = new ExecutionContext();
            
            long minId = i * partitionSize + 1;
            long maxId = (i + 1) * partitionSize;
            
            if (i == gridSize - 1) {
                maxId = totalCount;
            }
            
            context.putLong("minId", minId);
            context.putLong("maxId", maxId);
            
            result.put("partition" + i, context);
        }
        
        return result;
    }
}
```

### 4. 分片 Reader

```java
@Bean
@StepScope
public JdbcCursorItemReader<User> partitionedReader(
        DataSource dataSource,
        @Value("#{stepExecutionContext['minId']}") Long minId,
        @Value("#{stepExecutionContext['maxId']}") Long maxId) {
    
    return new JdbcCursorItemReaderBuilder<User>()
            .name("partitionedReader")
            .dataSource(dataSource)
            .sql("SELECT id, name, email FROM users WHERE id BETWEEN ? AND ?")
            .preparedStatementSetter(ps -> {
                ps.setLong(1, minId);
                ps.setLong(2, maxId);
            })
            .rowMapper((rs, rowNum) -> new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email")
            ))
            .build();
}
```

### 5. 异步 ItemProcessor

```java
@Component
public class AsyncItemProcessor<I, O> implements ItemProcessor<I, Future<O>> {
    
    @Autowired
    private TaskExecutor taskExecutor;
    
    private ItemProcessor<I, O> delegate;
    
    public AsyncItemProcessor(ItemProcessor<I, O> delegate) {
        this.delegate = delegate;
    }
    
    @Override
    public Future<O> process(I item) throws Exception {
        return taskExecutor.submit(() -> delegate.process(item));
    }
}
```

### 6. 异步 ItemWriter

```java
@Component
public class AsyncItemWriter<T> implements ItemWriter<Future<T>> {
    
    private ItemWriter<T> delegate;
    
    public AsyncItemWriter(ItemWriter<T> delegate) {
        this.delegate = delegate;
    }
    
    @Override
    public void write(List<? extends Future<T>> items) throws Exception {
        List<T> results = new ArrayList<>();
        
        for (Future<T> future : items) {
            results.add(future.get());  // 等待异步任务完成
        }
        
        delegate.write(results);
    }
}
```

### 7. 异步 Step 配置

```java
@Bean
public Step asyncStep(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager,
                      ItemReader<User> reader,
                      ItemProcessor<User, User> processor,
                      ItemWriter<User> writer) {
    
    AsyncItemProcessor<User, User> asyncProcessor = 
        new AsyncItemProcessor<>(processor);
    
    AsyncItemWriter<User> asyncWriter = 
        new AsyncItemWriter<>(writer);
    
    return new StepBuilder("asyncStep", jobRepository)
            .<User, Future<User>>chunk(100, transactionManager)
            .reader(reader)
            .processor(asyncProcessor)
            .writer(asyncWriter)
            .build();
}
```

## 性能对比

### 单线程处理

```
处理 100 万条数据
处理时间：100 秒
吞吐量：10,000 条/秒
```

### 多线程处理（4 线程）

```
处理 100 万条数据
处理时间：30 秒
吞吐量：33,333 条/秒
性能提升：3.3 倍
```

### 分片处理（4 分片）

```
处理 100 万条数据
处理时间：25 秒
吞吐量：40,000 条/秒
性能提升：4 倍
```

## 并行处理的注意事项

### 1. 线程安全

```java
// 不安全：共享状态
private int counter = 0;

@Override
public User process(User user) {
    counter++;  // 竞态条件
    return user;
}

// 安全：使用 ThreadLocal
private ThreadLocal<Integer> counter = new ThreadLocal<>();

@Override
public User process(User user) {
    Integer count = counter.get();
    if (count == null) {
        count = 0;
    }
    counter.set(count + 1);
    return user;
}
```

### 2. 事务管理

```java
// 每个线程有独立的事务
.taskExecutor(taskExecutor)
.throttleLimit(10)  // 限制并发数，避免事务冲突
```

### 3. 资源管理

```java
@Bean
public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(4);
    executor.setMaxPoolSize(8);
    executor.setQueueCapacity(100);
    executor.setWaitForTasksToCompleteOnShutdown(true);  // 优雅关闭
    executor.setAwaitTerminationSeconds(60);
    executor.initialize();
    return executor;
}
```

## 选择合适的并行方式

| 方式 | 优点 | 缺点 | 适用场景 |
|------|------|------|---------|
| 多线程 Step | 简单易用 | 共享 Reader/Writer | 中等数据量 |
| 分片处理 | 性能最好 | 配置复杂 | 大数据量 |
| 异步处理 | 灵活 | 复杂度高 | 特殊场景 |

## 运行项目

### 1. 编译项目

```bash
cd 12_并行处理
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动不同的 Job

```bash
# 多线程 Step
curl http://localhost:8080/api/parallel/multithread

# 分片处理
curl http://localhost:8080/api/parallel/partitioning

# 异步处理
curl http://localhost:8080/api/parallel/async
```

## 常见问题

### 1. 并行处理导致数据不一致

**原因**：事务隔离级别不足

**解决**：
- 增加 `throttleLimit` 限制并发
- 使用更高的事务隔离级别

### 2. 内存溢出

**原因**：线程过多或 Chunk 大小过大

**解决**：
- 减少线程数
- 减小 Chunk 大小

### 3. 性能没有提升

**原因**：
- 处理逻辑简单，线程切换开销大
- I/O 成为瓶颈

**解决**：
- 优化处理逻辑
- 增加数据库连接池

## 下一步

完成并行处理后，建议：

1. 学习监控和管理
2. 学习性能优化
3. 学习生产环保
4. 进入综合项目

## 参考资源

- [Spring Batch 多线程处理](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html#multithreaded)
- [Spring Batch 分片处理](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html#partitioning)
- [Spring Batch 异步处理](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html#asyncProcessing)

