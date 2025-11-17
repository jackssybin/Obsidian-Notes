# JobRepository 源码分析

深入理解 Spring Batch 中 JobRepository 的实现原理。

## 📚 学习目标

- ✅ 理解 JobRepository 的接口设计
- ✅ 掌握 JobRepository 的实现
- ✅ 理解执行信息的存储
- ✅ 掌握数据库表结构
- ✅ 掌握执行上下文的管理

## 🏗️ JobRepository 架构

### 接口层次

```
JobRepository
    ├─ SimpleJobRepository
    └─ 其他实现

JobInstanceDao
    ├─ JdbcJobInstanceDao
    └─ ...

JobExecutionDao
    ├─ JdbcJobExecutionDao
    └─ ...

StepExecutionDao
    ├─ JdbcStepExecutionDao
    └─ ...

ExecutionContextDao
    ├─ JdbcExecutionContextDao
    └─ ...
```

## 🔑 关键类分析

### 1. JobRepository 接口

**源码位置**：`org.springframework.batch.core.repository.JobRepository`

```java
public interface JobRepository {
    
    /**
     * 检查 Job 是否已存在
     */
    boolean isJobInstanceExists(String jobName, JobParameters jobParameters);
    
    /**
     * 创建 JobExecution
     */
    JobExecution createJobExecution(String jobName, JobParameters jobParameters)
            throws JobExecutionAlreadyRunningException,
                   JobRestartException,
                   JobInstanceAlreadyCompleteException;
    
    /**
     * 更新 JobExecution
     */
    void update(JobExecution jobExecution);
    
    /**
     * 更新 StepExecution
     */
    void update(StepExecution stepExecution);
    
    /**
     * 添加 StepExecution
     */
    void add(StepExecution stepExecution);
    
    /**
     * 保存 ExecutionContext
     */
    void saveExecutionContext(StepExecution stepExecution);
    
    /**
     * 保存 ExecutionContext
     */
    void saveExecutionContext(JobExecution jobExecution);
    
    /**
     * 获取最后一个 JobExecution
     */
    JobExecution getLastJobExecution(String jobName, JobParameters jobParameters);
}
```

### 2. SimpleJobRepository

**源码位置**：`org.springframework.batch.core.repository.support.SimpleJobRepository`

```java
public class SimpleJobRepository implements JobRepository {
    
    private JobInstanceDao jobInstanceDao;
    private JobExecutionDao jobExecutionDao;
    private StepExecutionDao stepExecutionDao;
    private ExecutionContextDao executionContextDao;
    
    @Override
    public JobExecution createJobExecution(String jobName, 
                                          JobParameters jobParameters)
            throws JobExecutionAlreadyRunningException,
                   JobRestartException,
                   JobInstanceAlreadyCompleteException {
        
        // 获取或创建 JobInstance
        JobInstance jobInstance = jobInstanceDao.getJobInstance(
            jobName, jobParameters);
        
        if (jobInstance == null) {
            jobInstance = new JobInstance(
                jobInstanceDao.getNextId(), jobName);
            jobInstanceDao.saveJobInstance(jobInstance);
        }
        
        // 检查是否已有运行中的 JobExecution
        JobExecution lastExecution = jobExecutionDao.getLastJobExecution(
            jobInstance.getId());
        
        if (lastExecution != null && 
            lastExecution.isRunning()) {
            throw new JobExecutionAlreadyRunningException(
                "Job is already running");
        }
        
        // 创建新的 JobExecution
        JobExecution jobExecution = new JobExecution(
            jobInstance, jobExecutionDao.getNextId(), jobParameters);
        
        jobExecution.setStartTime(new Date());
        jobExecution.setStatus(BatchStatus.STARTING);
        
        jobExecutionDao.saveJobExecution(jobExecution);
        
        return jobExecution;
    }
    
    @Override
    public void update(JobExecution jobExecution) {
        jobExecutionDao.updateJobExecution(jobExecution);
    }
    
    @Override
    public void update(StepExecution stepExecution) {
        stepExecutionDao.updateStepExecution(stepExecution);
    }
    
    @Override
    public void add(StepExecution stepExecution) {
        stepExecutionDao.saveStepExecution(stepExecution);
    }
    
    @Override
    public void saveExecutionContext(StepExecution stepExecution) {
        executionContextDao.saveExecutionContext(stepExecution);
    }
    
    @Override
    public void saveExecutionContext(JobExecution jobExecution) {
        executionContextDao.saveExecutionContext(jobExecution);
    }
}
```

### 3. JdbcJobInstanceDao

**源码位置**：`org.springframework.batch.core.repository.dao.JdbcJobInstanceDao`

```java
public class JdbcJobInstanceDao implements JobInstanceDao {
    
    private JdbcOperations jdbcOperations;
    private String getJobInstanceQuery = 
        "SELECT ID, VERSION, JOB_NAME, JOB_KEY FROM BATCH_JOB_INSTANCE " +
        "WHERE JOB_NAME = ? AND JOB_KEY = ?";
    
    @Override
    public JobInstance getJobInstance(String jobName, JobParameters jobParameters) {
        
        // 生成 Job Key
        String jobKey = jobKeyGenerator.generateKey(jobParameters);
        
        // 查询数据库
        List<JobInstance> instances = jdbcOperations.query(
            getJobInstanceQuery,
            new Object[] { jobName, jobKey },
            new RowMapper<JobInstance>() {
                @Override
                public JobInstance mapRow(ResultSet rs, int rowNum) 
                        throws SQLException {
                    JobInstance instance = new JobInstance(
                        rs.getLong("ID"), jobName);
                    instance.setVersion(rs.getInt("VERSION"));
                    return instance;
                }
            }
        );
        
        return instances.isEmpty() ? null : instances.get(0);
    }
    
    @Override
    public void saveJobInstance(JobInstance jobInstance) {
        String jobKey = jobKeyGenerator.generateKey(
            jobInstance.getJobParameters());
        
        jdbcOperations.update(
            "INSERT INTO BATCH_JOB_INSTANCE " +
            "(ID, VERSION, JOB_NAME, JOB_KEY) VALUES (?, ?, ?, ?)",
            jobInstance.getId(),
            jobInstance.getVersion(),
            jobInstance.getJobName(),
            jobKey
        );
    }
}
```

### 4. JdbcJobExecutionDao

**源码位置**：`org.springframework.batch.core.repository.dao.JdbcJobExecutionDao`

```java
public class JdbcJobExecutionDao implements JobExecutionDao {
    
    private JdbcOperations jdbcOperations;
    
    @Override
    public void saveJobExecution(JobExecution jobExecution) {
        
        jdbcOperations.update(
            "INSERT INTO BATCH_JOB_EXECUTION " +
            "(ID, VERSION, JOB_INSTANCE_ID, CREATE_TIME, START_TIME, " +
            "END_TIME, STATUS, EXIT_CODE, EXIT_MESSAGE) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            jobExecution.getId(),
            jobExecution.getVersion(),
            jobExecution.getJobInstance().getId(),
            jobExecution.getCreateTime(),
            jobExecution.getStartTime(),
            jobExecution.getEndTime(),
            jobExecution.getStatus().toString(),
            jobExecution.getExitStatus().getExitCode(),
            jobExecution.getExitStatus().getExitDescription()
        );
    }
    
    @Override
    public void updateJobExecution(JobExecution jobExecution) {
        
        jdbcOperations.update(
            "UPDATE BATCH_JOB_EXECUTION SET " +
            "VERSION = ?, START_TIME = ?, END_TIME = ?, STATUS = ?, " +
            "EXIT_CODE = ?, EXIT_MESSAGE = ? WHERE ID = ?",
            jobExecution.getVersion() + 1,
            jobExecution.getStartTime(),
            jobExecution.getEndTime(),
            jobExecution.getStatus().toString(),
            jobExecution.getExitStatus().getExitCode(),
            jobExecution.getExitStatus().getExitDescription(),
            jobExecution.getId()
        );
    }
}
```

### 5. JdbcExecutionContextDao

**源码位置**：`org.springframework.batch.core.repository.dao.JdbcExecutionContextDao`

```java
public class JdbcExecutionContextDao implements ExecutionContextDao {
    
    private JdbcOperations jdbcOperations;
    private LobHandler lobHandler;
    
    @Override
    public void saveExecutionContext(StepExecution stepExecution) {
        
        // 序列化 ExecutionContext
        byte[] serialized = serialize(stepExecution.getExecutionContext());
        
        jdbcOperations.update(
            "INSERT INTO BATCH_STEP_EXECUTION_CONTEXT " +
            "(STEP_EXECUTION_ID, SHORT_CONTEXT, SERIALIZED_CONTEXT) " +
            "VALUES (?, ?, ?)",
            stepExecution.getId(),
            stepExecution.getExecutionContext().toString(),
            serialized
        );
    }
    
    @Override
    public ExecutionContext getExecutionContext(StepExecution stepExecution) {
        
        List<ExecutionContext> contexts = jdbcOperations.query(
            "SELECT SERIALIZED_CONTEXT FROM BATCH_STEP_EXECUTION_CONTEXT " +
            "WHERE STEP_EXECUTION_ID = ?",
            new Object[] { stepExecution.getId() },
            new RowMapper<ExecutionContext>() {
                @Override
                public ExecutionContext mapRow(ResultSet rs, int rowNum) 
                        throws SQLException {
                    byte[] serialized = lobHandler.getBlobAsBytes(
                        rs, "SERIALIZED_CONTEXT");
                    return deserialize(serialized);
                }
            }
        );
        
        return contexts.isEmpty() ? 
            new ExecutionContext() : contexts.get(0);
    }
    
    private byte[] serialize(ExecutionContext context) {
        // 使用 Java 序列化或其他方式
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(context);
        return baos.toByteArray();
    }
    
    private ExecutionContext deserialize(byte[] serialized) {
        // 反序列化
        ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
        ObjectInputStream ois = new ObjectInputStream(bais);
        return (ExecutionContext) ois.readObject();
    }
}
```

## 💻 配置示例

### 1. 配置 JobRepository

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public JobRepository jobRepository(DataSource dataSource,
                                      PlatformTransactionManager transactionManager) 
            throws Exception {
        
        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDataSource(dataSource);
        factory.setTransactionManager(transactionManager);
        factory.setDatabaseType("MYSQL");
        factory.setTablePrefix("BATCH_");
        
        return factory.getObject();
    }
    
    @Bean
    public JobLauncher jobLauncher(JobRepository jobRepository) {
        SimpleJobLauncher launcher = new SimpleJobLauncher();
        launcher.setJobRepository(jobRepository);
        return launcher;
    }
}
```

### 2. 使用 ExecutionContext

```java
@Component
public class ExecutionContextListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext context = stepExecution.getExecutionContext();
        
        // 保存初始状态
        context.put("startTime", System.currentTimeMillis());
        context.put("processedCount", 0);
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        ExecutionContext context = stepExecution.getExecutionContext();
        
        // 读取保存的状态
        long startTime = (long) context.get("startTime");
        int processedCount = (int) context.get("processedCount");
        
        long duration = System.currentTimeMillis() - startTime;
        
        logger.info("Processed {} items in {} ms", processedCount, duration);
        
        return stepExecution.getExitStatus();
    }
}
```

## 📊 数据库表结构

### BATCH_JOB_INSTANCE

```sql
CREATE TABLE BATCH_JOB_INSTANCE (
    ID BIGINT PRIMARY KEY,
    VERSION INT,
    JOB_NAME VARCHAR(100) NOT NULL,
    JOB_KEY VARCHAR(32) NOT NULL,
    UNIQUE (JOB_NAME, JOB_KEY)
);
```

### BATCH_JOB_EXECUTION

```sql
CREATE TABLE BATCH_JOB_EXECUTION (
    ID BIGINT PRIMARY KEY,
    VERSION INT,
    JOB_INSTANCE_ID BIGINT NOT NULL,
    CREATE_TIME TIMESTAMP,
    START_TIME TIMESTAMP,
    END_TIME TIMESTAMP,
    STATUS VARCHAR(10),
    EXIT_CODE VARCHAR(20),
    EXIT_MESSAGE VARCHAR(2500),
    FOREIGN KEY (JOB_INSTANCE_ID) 
        REFERENCES BATCH_JOB_INSTANCE(ID)
);
```

### BATCH_STEP_EXECUTION

```sql
CREATE TABLE BATCH_STEP_EXECUTION (
    ID BIGINT PRIMARY KEY,
    VERSION INT,
    STEP_NAME VARCHAR(100) NOT NULL,
    JOB_EXECUTION_ID BIGINT NOT NULL,
    CREATE_TIME TIMESTAMP,
    START_TIME TIMESTAMP,
    END_TIME TIMESTAMP,
    STATUS VARCHAR(10),
    COMMIT_COUNT BIGINT,
    READ_COUNT BIGINT,
    FILTER_COUNT BIGINT,
    WRITE_COUNT BIGINT,
    READ_SKIP_COUNT BIGINT,
    WRITE_SKIP_COUNT BIGINT,
    PROCESS_SKIP_COUNT BIGINT,
    ROLLBACK_COUNT BIGINT,
    EXIT_CODE VARCHAR(20),
    EXIT_MESSAGE VARCHAR(2500),
    FOREIGN KEY (JOB_EXECUTION_ID) 
        REFERENCES BATCH_JOB_EXECUTION(ID)
);
```

### BATCH_STEP_EXECUTION_CONTEXT

```sql
CREATE TABLE BATCH_STEP_EXECUTION_CONTEXT (
    STEP_EXECUTION_ID BIGINT PRIMARY KEY,
    SHORT_CONTEXT VARCHAR(2500),
    SERIALIZED_CONTEXT LONGBLOB,
    FOREIGN KEY (STEP_EXECUTION_ID) 
        REFERENCES BATCH_STEP_EXECUTION(ID)
);
```

## 🔄 JobRepository 执行流程

### 创建 JobExecution 流程

```
JobLauncher.run()
    ↓
JobRepository.createJobExecution()
    ↓
JobInstanceDao.getJobInstance()
    ↓
检查 JobInstance 是否存在
    ├─ 存在：使用现有 JobInstance
    └─ 不存在：创建新 JobInstance
    ↓
JobExecutionDao.saveJobExecution()
    ↓
保存 JobExecution 到数据库
    ↓
返回 JobExecution
```

### 更新 StepExecution 流程

```
Step.execute()
    ↓
StepExecution 开始
    ↓
JobRepository.add(StepExecution)
    ↓
StepExecutionDao.saveStepExecution()
    ↓
保存 StepExecution 到数据库
    ↓
Step 执行
    ↓
JobRepository.update(StepExecution)
    ↓
StepExecutionDao.updateStepExecution()
    ↓
更新 StepExecution 到数据库
```

## 🎯 最佳实践

### 1. 定期清理历史数据

```java
@Component
public class JobRepositoryCleanup {
    
    @Autowired
    private JdbcOperations jdbcOperations;
    
    @Scheduled(cron = "0 0 2 * * *")  // 每天凌晨 2 点
    public void cleanupOldExecutions() {
        // 删除 30 天前的执行记录
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -30);
        
        jdbcOperations.update(
            "DELETE FROM BATCH_JOB_EXECUTION WHERE END_TIME < ?",
            new Timestamp(cal.getTimeInMillis())
        );
    }
}
```

### 2. 监控 JobRepository

```java
@Component
public class JobRepositoryMonitor {
    
    @Autowired
    private JdbcOperations jdbcOperations;
    
    public void monitorExecutions() {
        Integer count = jdbcOperations.queryForObject(
            "SELECT COUNT(*) FROM BATCH_JOB_EXECUTION WHERE STATUS = 'RUNNING'",
            Integer.class
        );
        
        logger.info("Running job executions: {}", count);
    }
}
```

## 🐛 常见问题

### Q1: 如何查询 Job 的执行历史？

**A**: 查询 BATCH_JOB_EXECUTION 表。

### Q2: ExecutionContext 的大小有限制吗？

**A**: 有，通常限制在 2500 字符以内。

### Q3: 如何恢复失败的 Job？

**A**: 使用相同的 JobParameters 重新运行 Job。

## 📚 推荐阅读

- [Spring Batch JobRepository 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/job.html)

---

**下一章**：[Chunk 处理流程源码分析](./11_Chunk处理流程源码分析.md)

**祝你学习愉快！** 🎉

