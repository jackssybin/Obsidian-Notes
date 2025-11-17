# 性能优化

这个项目演示了 Spring Batch 的性能优化技术，包括 Chunk 大小调整、数据库优化、缓存等。

## 学习目标

- ✅ 理解影响性能的关键因素
- ✅ 学会调整 Chunk 大小
- ✅ 学会优化数据库操作
- ✅ 学会使用缓存
- ✅ 学会进行性能测试

## 性能优化的关键因素

### 1. Chunk 大小

```
Chunk 大小 = 每次处理的记录数

太小（如 10）：
  - 事务提交次数多
  - 数据库操作频繁
  - 性能低

太大（如 10000）：
  - 内存占用多
  - 容易 OOM
  - 事务时间长

最优值：100-1000
```

### 2. 数据库连接池

```
连接池大小 = CPU 核心数 × 2-4

太小：
  - 连接等待时间长
  - 性能低

太大：
  - 内存占用多
  - 数据库压力大
```

### 3. 批量操作

```
单条操作：1000 万条 × 1 次 = 1000 万次数据库操作
批量操作：1000 万条 ÷ 100 = 10 万次数据库操作

性能提升：100 倍
```

### 4. 索引优化

```
有索引：O(log n)
无索引：O(n)

对于 1000 万条数据：
  - 有索引：~23 次查询
  - 无索引：~500 万次查询
```

## 代码示例

### 1. Chunk 大小优化

```java
@Bean
public Step optimizedStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          ItemReader<User> reader,
                          ItemProcessor<User, User> processor,
                          ItemWriter<User> writer) {
    return new StepBuilder("optimizedStep", jobRepository)
            .<User, User>chunk(500, transactionManager)  // 最优 Chunk 大小
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
}
```

### 2. 数据库连接池优化

```properties
# HikariCP 配置
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
spring.datasource.hikari.auto-commit=false
```

### 3. 批量 ItemWriter

```java
@Bean
public JdbcBatchItemWriter<User> batchItemWriter(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<User>()
            .dataSource(dataSource)
            .sql("INSERT INTO users (id, name, email) VALUES (?, ?, ?)")
            .itemPreparedStatementSetter((user, ps) -> {
                ps.setLong(1, user.getId());
                ps.setString(2, user.getName());
                ps.setString(3, user.getEmail());
            })
            .assertUpdates(false)  // 不检查更新数，提高性能
            .build();
}
```

### 4. 缓存优化

```java
@Component
public class CachedUserProcessor implements ItemProcessor<User, User> {
    
    @Autowired
    private UserService userService;
    
    // 使用 Map 作为本地缓存
    private Map<Long, UserDetail> cache = new ConcurrentHashMap<>();
    
    @Override
    public User process(User user) throws Exception {
        // 先查缓存
        UserDetail detail = cache.get(user.getId());
        
        if (detail == null) {
            // 缓存未命中，查询数据库
            detail = userService.getUserDetail(user.getId());
            cache.put(user.getId(), detail);
        }
        
        // 使用缓存数据
        user.setDetail(detail);
        return user;
    }
}
```

### 5. 使用 Spring Cache

```java
@Component
public class CachedUserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Cacheable(value = "users", key = "#id")
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    @CacheEvict(value = "users", key = "#user.id")
    public void updateUser(User user) {
        userRepository.save(user);
    }
}
```

### 6. 数据库查询优化

```java
@Bean
public JdbcCursorItemReader<User> optimizedReader(DataSource dataSource) {
    return new JdbcCursorItemReaderBuilder<User>()
            .name("optimizedReader")
            .dataSource(dataSource)
            // 只查询需要的字段
            .sql("SELECT id, name, email FROM users WHERE status = 'ACTIVE'")
            .fetchSize(1000)  // 每次从数据库读取 1000 条
            .rowMapper((rs, rowNum) -> new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email")
            ))
            .build();
}
```

### 7. 并行处理优化

```java
@Bean
public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
    executor.setMaxPoolSize(Runtime.getRuntime().availableProcessors() * 2);
    executor.setQueueCapacity(100);
    executor.initialize();
    return executor;
}

@Bean
public Step parallelStep(JobRepository jobRepository,
                         PlatformTransactionManager transactionManager,
                         ItemReader<User> reader,
                         ItemProcessor<User, User> processor,
                         ItemWriter<User> writer,
                         TaskExecutor taskExecutor) {
    return new StepBuilder("parallelStep", jobRepository)
            .<User, User>chunk(500, transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .taskExecutor(taskExecutor)
            .throttleLimit(10)
            .build();
}
```

### 8. 性能测试

```java
@Component
public class PerformanceMonitor {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitor.class);
    
    /**
     * 测量执行时间
     */
    public void measureExecutionTime(String taskName, Runnable task) {
        long startTime = System.currentTimeMillis();
        
        task.run();
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        logger.info("任务 {} 执行时间: {} ms", taskName, duration);
    }
    
    /**
     * 测量吞吐量
     */
    public void measureThroughput(String taskName, int itemCount, long duration) {
        double throughput = (double) itemCount / duration * 1000;
        logger.info("任务 {} 吞吐量: {:.2f} 条/秒", taskName, throughput);
    }
    
    /**
     * 测量内存使用
     */
    public void measureMemoryUsage(String taskName) {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        logger.info("任务 {} 内存使用: {} MB", taskName, usedMemory / 1024 / 1024);
    }
}
```

## 性能优化检查清单

### 1. Chunk 大小
- [ ] 测试不同的 Chunk 大小（100, 500, 1000, 5000）
- [ ] 选择最优的 Chunk 大小
- [ ] 记录性能指标

### 2. 数据库优化
- [ ] 检查是否有合适的索引
- [ ] 优化 SQL 查询
- [ ] 调整连接池大小
- [ ] 使用批量操作

### 3. 内存优化
- [ ] 调整 JVM 堆内存
- [ ] 检查是否有内存泄漏
- [ ] 使用对象池

### 4. 并行处理
- [ ] 评估是否需要并行处理
- [ ] 调整线程数
- [ ] 测试性能提升

### 5. 缓存
- [ ] 识别热点数据
- [ ] 实现缓存策略
- [ ] 测试缓存效果

## 性能对比

### 优化前

```
处理 100 万条数据
Chunk 大小：10
处理时间：500 秒
吞吐量：2,000 条/秒
内存使用：500 MB
```

### 优化后

```
处理 100 万条数据
Chunk 大小：500
处理时间：50 秒
吞吐量：20,000 条/秒
内存使用：200 MB
性能提升：10 倍
```

## 常见性能问题

### 1. 处理速度慢

**原因**：
- Chunk 大小过小
- 没有使用批量操作
- 没有使用索引

**解决**：
- 增加 Chunk 大小
- 使用批量操作
- 添加数据库索引

### 2. 内存溢出

**原因**：
- Chunk 大小过大
- 缓存过大
- 内存泄漏

**解决**：
- 减小 Chunk 大小
- 限制缓存大小
- 检查内存泄漏

### 3. 数据库连接超时

**原因**：
- 连接池大小不足
- 处理时间过长
- 数据库压力大

**解决**：
- 增加连接池大小
- 优化处理逻辑
- 分散处理时间

## 性能测试工具

### 1. JMH（Java Microbenchmark Harness）

```java
@Benchmark
public void testChunkSize() {
    // 性能测试代码
}
```

### 2. JProfiler

- 内存分析
- CPU 分析
- 线程分析

### 3. YourKit

- 性能分析
- 内存分析
- CPU 分析

## 运行项目

### 1. 编译项目

```bash
cd 14_性能优化
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动性能测试

```bash
curl http://localhost:8080/api/performance/test
```

## 下一步

完成性能优化后，建议：

1. 学习生产环保
2. 进入综合项目
3. 实践优化技术

## 参考资源

- [Spring Batch 性能优化](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html)
- [HikariCP 配置](https://github.com/brettwooldridge/HikariCP/wiki/Configuration)
- [JVM 性能优化](https://docs.oracle.com/javase/8/docs/technotes/guides/vm/performance-tuning-guide.html)

