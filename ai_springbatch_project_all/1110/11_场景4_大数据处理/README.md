# 场景 4：大数据处理

这是一个常见的场景：处理大量数据（百万级、千万级），需要考虑性能、内存、事务等问题。

## 场景描述

### 业务需求

- 处理百万级以上的数据
- 保证处理性能和内存占用
- 支持断点续传（从失败点重新开始）
- 支持数据分片处理（并行处理）
- 提供详细的处理统计

### 实现方式

```
大数据集
  ↓
分页读取 (避免一次性加载所有数据)
  ↓
分片处理 (并行处理多个分片)
  ↓
批量写入 (提高写入性能)
  ↓
事务管理 (保证数据一致性)
  ↓
断点续传 (支持失败重启)
```

## 项目结构

```
src/main/java/com/example/batch/
├── LargeDataApplication.java
├── config/
│   ├── LargeDataJobConfiguration.java    # Job 配置
│   └── PartitioningConfiguration.java    # 分片配置
├── model/
│   ├── LargeData.java                    # 大数据模型
│   └── ProcessingStatistics.java         # 处理统计
├── processor/
│   └── LargeDataProcessor.java           # 大数据处理器
├── partitioner/
│   └── RangePartitioner.java             # 范围分片器
├── service/
│   └── LargeDataService.java             # 大数据服务
└── controller/
    └── LargeDataController.java
```

## 核心概念

### 1. 分页读取

```
总数据量：1000 万条
Page Size：1000 条

第 1 页：读取 1-1000 条
第 2 页：读取 1001-2000 条
...
第 10000 页：读取 9999001-10000000 条
```

### 2. 分片处理

```
总数据量：1000 万条
分片数：10

分片 1：处理 1-100 万条
分片 2：处理 100-200 万条
...
分片 10：处理 900-1000 万条

所有分片并行处理
```

### 3. 批量操作

```
单条插入：1000 万条 × 1 次 = 1000 万次数据库操作
批量插入：1000 万条 ÷ 100 = 10 万次数据库操作

性能提升：100 倍
```

## 代码示例

### 1. 分页 ItemReader

```java
@Bean
public JdbcPagingItemReader<LargeData> largeDataReader(DataSource dataSource) {
    JdbcPagingItemReader<LargeData> reader = new JdbcPagingItemReader<>();
    
    reader.setDataSource(dataSource);
    reader.setFetchSize(1000);  // 每次从数据库读取 1000 条
    reader.setPageSize(1000);   // 每个 Page 1000 条
    
    // SQL 查询
    reader.setSelectClause("SELECT id, name, email, age");
    reader.setFromClause("FROM large_data");
    reader.setWhereClause("WHERE status = 'ACTIVE'");
    reader.setSortKey("id");
    
    // 行映射
    reader.setRowMapper((rs, rowNum) -> {
        LargeData data = new LargeData();
        data.setId(rs.getLong("id"));
        data.setName(rs.getString("name"));
        data.setEmail(rs.getString("email"));
        data.setAge(rs.getInt("age"));
        return data;
    });
    
    return reader;
}
```

### 2. 分片器

```java
@Component
public class RangePartitioner implements Partitioner {
    
    @Autowired
    private LargeDataService largeDataService;
    
    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        Map<String, ExecutionContext> result = new HashMap<>();
        
        // 获取数据总数
        long totalCount = largeDataService.getTotalCount();
        
        // 计算每个分片的大小
        long partitionSize = (totalCount + gridSize - 1) / gridSize;
        
        // 创建分片
        for (int i = 0; i < gridSize; i++) {
            ExecutionContext context = new ExecutionContext();
            
            long minId = i * partitionSize + 1;
            long maxId = (i + 1) * partitionSize;
            
            // 最后一个分片包含所有剩余数据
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

### 3. 分片 ItemReader

```java
@Bean
@StepScope
public JdbcCursorItemReader<LargeData> partitionedReader(
        DataSource dataSource,
        @Value("#{stepExecutionContext['minId']}") Long minId,
        @Value("#{stepExecutionContext['maxId']}") Long maxId) {
    
    return new JdbcCursorItemReaderBuilder<LargeData>()
            .name("partitionedReader")
            .dataSource(dataSource)
            .sql("SELECT id, name, email, age FROM large_data " +
                 "WHERE id BETWEEN ? AND ? " +
                 "ORDER BY id")
            .preparedStatementSetter(ps -> {
                ps.setLong(1, minId);
                ps.setLong(2, maxId);
            })
            .rowMapper((rs, rowNum) -> {
                LargeData data = new LargeData();
                data.setId(rs.getLong("id"));
                data.setName(rs.getString("name"));
                data.setEmail(rs.getString("email"));
                data.setAge(rs.getInt("age"));
                return data;
            })
            .build();
}
```

### 4. 大数据处理器

```java
@Component
public class LargeDataProcessor implements ItemProcessor<LargeData, LargeData> {
    
    @Override
    public LargeData process(LargeData data) throws Exception {
        // 数据转换
        data.setName(data.getName().toUpperCase());
        data.setEmail(data.getEmail().toLowerCase());
        
        // 数据验证
        if (data.getId() == null || data.getId() <= 0) {
            return null;  // 跳过无效数据
        }
        
        // 数据增强
        data.setProcessedTime(LocalDateTime.now());
        
        return data;
    }
}
```

### 5. 批量 ItemWriter

```java
@Bean
public JdbcBatchItemWriter<LargeData> largeDataWriter(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<LargeData>()
            .dataSource(dataSource)
            .sql("INSERT INTO large_data_processed (id, name, email, age, processed_time) " +
                 "VALUES (?, ?, ?, ?, ?)")
            .itemPreparedStatementSetter((data, ps) -> {
                ps.setLong(1, data.getId());
                ps.setString(2, data.getName());
                ps.setString(3, data.getEmail());
                ps.setInt(4, data.getAge());
                ps.setTimestamp(5, Timestamp.valueOf(data.getProcessedTime()));
            })
            .assertUpdates(false)  // 不检查更新数
            .build();
}
```

### 6. 分片 Step

```java
@Bean
public Step partitionedStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            JdbcCursorItemReader<LargeData> partitionedReader,
                            LargeDataProcessor processor,
                            JdbcBatchItemWriter<LargeData> largeDataWriter) {
    return new StepBuilder("partitionedStep", jobRepository)
            .<LargeData, LargeData>chunk(1000, transactionManager)  // 大 chunk 大小
            .reader(partitionedReader)
            .processor(processor)
            .writer(largeDataWriter)
            .build();
}
```

### 7. 主 Step（分片管理）

```java
@Bean
public Step masterStep(JobRepository jobRepository,
                       Step partitionedStep,
                       RangePartitioner partitioner,
                       TaskExecutor taskExecutor) {
    return new StepBuilder("masterStep", jobRepository)
            .partitioner("partitionedStep", partitioner)
            .step(partitionedStep)
            .gridSize(10)  // 10 个分片
            .taskExecutor(taskExecutor)
            .build();
}
```

### 8. 任务执行器配置

```java
@Configuration
public class PartitioningConfiguration {
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);      // 核心线程数
        executor.setMaxPoolSize(20);       // 最大线程数
        executor.setQueueCapacity(100);    // 队列容量
        executor.setThreadNamePrefix("batch-partition-");
        executor.initialize();
        return executor;
    }
}
```

### 9. Job 配置

```java
@Bean
public Job largeDataJob(JobRepository jobRepository,
                        Step masterStep) {
    return new JobBuilder("largeDataJob", jobRepository)
            .start(masterStep)
            .build();
}
```

### 10. 大数据服务

```java
@Service
public class LargeDataService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * 获取数据总数
     */
    public long getTotalCount() {
        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM large_data WHERE status = 'ACTIVE'",
            Long.class
        );
        return count != null ? count : 0;
    }
    
    /**
     * 获取处理统计
     */
    public ProcessingStatistics getStatistics() {
        ProcessingStatistics stats = new ProcessingStatistics();
        
        // 总数据数
        stats.setTotalCount(getTotalCount());
        
        // 已处理数
        Long processedCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM large_data_processed",
            Long.class
        );
        stats.setProcessedCount(processedCount != null ? processedCount : 0);
        
        // 处理进度
        if (stats.getTotalCount() > 0) {
            stats.setProgress((double) stats.getProcessedCount() / stats.getTotalCount() * 100);
        }
        
        return stats;
    }
}
```

## 性能优化建议

### 1. 调整 Chunk 大小

```java
.chunk(1000, transactionManager)  // 大数据处理建议 500-2000
```

- 更大的 chunk 大小 → 更快的处理速度
- 但需要更多的内存

### 2. 调整分片数

```java
.gridSize(10)  // 分片数 = CPU 核心数 × 2-4
```

- 分片数过少 → 无法充分利用 CPU
- 分片数过多 → 线程切换开销大

### 3. 调整线程池大小

```java
executor.setCorePoolSize(10);
executor.setMaxPoolSize(20);
```

- 核心线程数 = CPU 核心数
- 最大线程数 = CPU 核心数 × 2

### 4. 使用批量操作

```java
.itemPreparedStatementSetter((data, ps) -> {
    // 批量插入
})
```

- 比逐条插入快 100 倍以上

### 5. 调整数据库连接池

```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```

## 断点续传

### 实现原理

Spring Batch 自动保存 Job 和 Step 的执行状态到数据库。如果 Job 失败，可以从失败点重新开始。

### 使用方式

```java
// 第一次运行
JobExecution execution1 = jobLauncher.run(job, jobParameters);

// 如果失败，使用相同的 JobParameters 重新运行
// Spring Batch 会自动从失败点继续
JobExecution execution2 = jobLauncher.run(job, jobParameters);
```

### 注意事项

- JobParameters 必须相同
- 不能修改 Job 配置
- 数据库中的执行记录不能删除

## 数据库表结构

```sql
CREATE TABLE large_data (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    age INT,
    status VARCHAR(20),
    create_time TIMESTAMP
);

CREATE TABLE large_data_processed (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100),
    age INT,
    processed_time TIMESTAMP
);

-- Spring Batch 表（自动创建）
-- BATCH_JOB_INSTANCE
-- BATCH_JOB_EXECUTION
-- BATCH_STEP_EXECUTION
-- BATCH_JOB_EXECUTION_CONTEXT
-- BATCH_STEP_EXECUTION_CONTEXT
```

## 运行项目

### 1. 编译项目

```bash
cd 11_场景4_大数据处理
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动 Job

```bash
curl http://localhost:8080/api/largedata/process
```

### 4. 查看进度

```bash
curl http://localhost:8080/api/largedata/statistics
```

## 预期输出

### 处理统计

```json
{
  "totalCount": 10000000,
  "processedCount": 5000000,
  "progress": 50.0,
  "duration": "2m 30s"
}
```

## 常见问题

### 1. 内存溢出

**原因**：Chunk 大小过大

**解决**：
- 减小 Chunk 大小
- 增加 JVM 堆内存：`java -Xmx2048m -jar app.jar`

### 2. 处理速度慢

**原因**：
- Chunk 大小过小
- 分片数不足
- 数据库连接不足

**解决**：
- 增加 Chunk 大小
- 增加分片数
- 增加数据库连接池大小

### 3. 数据库连接超时

**原因**：处理时间过长

**解决**：
- 增加连接超时时间
- 优化处理逻辑
- 增加数据库连接池大小

### 4. 分片处理不均衡

**原因**：数据分布不均匀

**解决**：
- 使用自定义分片器
- 根据实际数据分布调整分片范围

## 下一步

完成大数据处理场景后，建议：

1. 学习并行处理和多线程
2. 学习监控和管理
3. 学习性能优化
4. 进入第六阶段：高级特性

## 参考资源

- [Spring Batch Partitioning](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html#partitioning)
- [Spring Batch Pagination](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html#database)
- [Spring Batch 性能优化](https://docs.spring.io/spring-batch/docs/current/reference/html/scalability.html)

