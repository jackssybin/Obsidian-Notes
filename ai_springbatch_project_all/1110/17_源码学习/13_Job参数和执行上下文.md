# Job 参数和执行上下文

深入理解 Spring Batch 中 Job 参数和执行上下文的实现原理。

## 📚 学习目标

- ✅ 理解 JobParameters 的设计
- ✅ 掌握 ExecutionContext 的使用
- ✅ 理解参数的传递机制
- ✅ 掌握执行上下文的存储
- ✅ 掌握参数和上下文的访问

## 🏗️ 参数和上下文架构

### 接口层次

```
JobParameters
    └─ 参数容器

ExecutionContext
    └─ 执行上下文容器

JobExecution
    ├─ jobParameters
    └─ executionContext

StepExecution
    └─ executionContext
```

## 🔑 关键类分析

### 1. JobParameters 类

**源码位置**：`org.springframework.batch.core.JobParameters`

```java
public class JobParameters {
    
    private final Map<String, JobParameter> parameters;
    
    /**
     * 创建 JobParameters
     */
    public JobParameters() {
        this.parameters = new LinkedHashMap<>();
    }
    
    /**
     * 创建 JobParameters
     */
    public JobParameters(Map<String, JobParameter> parameters) {
        this.parameters = new LinkedHashMap<>(parameters);
    }
    
    /**
     * 获取参数值
     */
    public JobParameter getParameter(String key) {
        return parameters.get(key);
    }
    
    /**
     * 获取所有参数
     */
    public Map<String, JobParameter> getParameters() {
        return Collections.unmodifiableMap(parameters);
    }
    
    /**
     * 获取参数值（String）
     */
    public String getString(String key) {
        JobParameter parameter = parameters.get(key);
        return parameter != null ? parameter.getValue().toString() : null;
    }
    
    /**
     * 获取参数值（Long）
     */
    public Long getLong(String key) {
        JobParameter parameter = parameters.get(key);
        return parameter != null ? (Long) parameter.getValue() : null;
    }
    
    /**
     * 获取参数值（Double）
     */
    public Double getDouble(String key) {
        JobParameter parameter = parameters.get(key);
        return parameter != null ? (Double) parameter.getValue() : null;
    }
    
    /**
     * 获取参数值（Date）
     */
    public Date getDate(String key) {
        JobParameter parameter = parameters.get(key);
        return parameter != null ? (Date) parameter.getValue() : null;
    }
    
    /**
     * 生成 Job Key
     */
    public String getIdentifyingKey() {
        StringBuilder sb = new StringBuilder();
        
        for (Map.Entry<String, JobParameter> entry : parameters.entrySet()) {
            if (entry.getValue().isIdentifying()) {
                sb.append(entry.getKey()).append("=")
                  .append(entry.getValue().getValue()).append(";");
            }
        }
        
        return sb.toString();
    }
}
```

### 2. JobParameter 类

**源码位置**：`org.springframework.batch.core.JobParameter`

```java
public class JobParameter {
    
    private final Object value;
    private final ParameterType type;
    private final boolean identifying;
    
    /**
     * 创建 JobParameter
     */
    public JobParameter(Object value) {
        this(value, true);
    }
    
    /**
     * 创建 JobParameter
     */
    public JobParameter(Object value, boolean identifying) {
        this.value = value;
        this.identifying = identifying;
        this.type = determineType(value);
    }
    
    /**
     * 获取参数值
     */
    public Object getValue() {
        return value;
    }
    
    /**
     * 获取参数类型
     */
    public ParameterType getType() {
        return type;
    }
    
    /**
     * 是否是标识参数
     */
    public boolean isIdentifying() {
        return identifying;
    }
    
    /**
     * 确定参数类型
     */
    private ParameterType determineType(Object value) {
        if (value instanceof String) {
            return ParameterType.STRING;
        } else if (value instanceof Long) {
            return ParameterType.LONG;
        } else if (value instanceof Double) {
            return ParameterType.DOUBLE;
        } else if (value instanceof Date) {
            return ParameterType.DATE;
        }
        return ParameterType.STRING;
    }
    
    /**
     * 参数类型枚举
     */
    public enum ParameterType {
        STRING, LONG, DOUBLE, DATE
    }
}
```

### 3. ExecutionContext 类

**源码位置**：`org.springframework.batch.core.ExecutionContext`

```java
public class ExecutionContext implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final Map<String, Object> map = new ConcurrentHashMap<>();
    
    /**
     * 放入值
     */
    public void put(String key, Object value) {
        map.put(key, value);
    }
    
    /**
     * 获取值
     */
    public Object get(String key) {
        return map.get(key);
    }
    
    /**
     * 获取值（String）
     */
    public String getString(String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    /**
     * 获取值（Long）
     */
    public Long getLong(String key) {
        Object value = map.get(key);
        return value instanceof Long ? (Long) value : null;
    }
    
    /**
     * 获取值（Integer）
     */
    public Integer getInt(String key) {
        Object value = map.get(key);
        return value instanceof Integer ? (Integer) value : null;
    }
    
    /**
     * 获取值（Double）
     */
    public Double getDouble(String key) {
        Object value = map.get(key);
        return value instanceof Double ? (Double) value : null;
    }
    
    /**
     * 移除值
     */
    public Object remove(String key) {
        return map.remove(key);
    }
    
    /**
     * 检查是否包含 key
     */
    public boolean containsKey(String key) {
        return map.containsKey(key);
    }
    
    /**
     * 获取所有值
     */
    public Map<String, Object> getAll() {
        return Collections.unmodifiableMap(map);
    }
    
    /**
     * 清空所有值
     */
    public void clear() {
        map.clear();
    }
    
    /**
     * 获取大小
     */
    public int size() {
        return map.size();
    }
}
```

### 4. JobExecution 类

**源码位置**：`org.springframework.batch.core.JobExecution`

```java
public class JobExecution {
    
    private final JobInstance jobInstance;
    private final Long id;
    private final JobParameters jobParameters;
    private final ExecutionContext executionContext = new ExecutionContext();
    private BatchStatus status = BatchStatus.STARTING;
    private ExitStatus exitStatus = ExitStatus.UNKNOWN;
    private Date createTime;
    private Date startTime;
    private Date endTime;
    
    /**
     * 创建 JobExecution
     */
    public JobExecution(JobInstance jobInstance, Long id, 
                       JobParameters jobParameters) {
        this.jobInstance = jobInstance;
        this.id = id;
        this.jobParameters = jobParameters;
        this.createTime = new Date();
    }
    
    /**
     * 获取 Job 参数
     */
    public JobParameters getJobParameters() {
        return jobParameters;
    }
    
    /**
     * 获取执行上下文
     */
    public ExecutionContext getExecutionContext() {
        return executionContext;
    }
    
    /**
     * 获取 Job 实例
     */
    public JobInstance getJobInstance() {
        return jobInstance;
    }
    
    /**
     * 获取执行 ID
     */
    public Long getId() {
        return id;
    }
    
    // Getters and Setters
    public BatchStatus getStatus() { return status; }
    public void setStatus(BatchStatus status) { this.status = status; }
    
    public ExitStatus getExitStatus() { return exitStatus; }
    public void setExitStatus(ExitStatus exitStatus) { this.exitStatus = exitStatus; }
    
    public Date getCreateTime() { return createTime; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
}
```

### 5. StepExecution 类

**源码位置**：`org.springframework.batch.core.StepExecution`

```java
public class StepExecution {
    
    private final String stepName;
    private final JobExecution jobExecution;
    private final Long id;
    private final ExecutionContext executionContext = new ExecutionContext();
    private int readCount = 0;
    private int writeCount = 0;
    private int filterCount = 0;
    private int readSkipCount = 0;
    private int writeSkipCount = 0;
    private int processSkipCount = 0;
    
    /**
     * 创建 StepExecution
     */
    public StepExecution(String stepName, JobExecution jobExecution) {
        this.stepName = stepName;
        this.jobExecution = jobExecution;
        this.id = null;
    }
    
    /**
     * 获取 Step 名称
     */
    public String getStepName() {
        return stepName;
    }
    
    /**
     * 获取 Job 执行
     */
    public JobExecution getJobExecution() {
        return jobExecution;
    }
    
    /**
     * 获取执行上下文
     */
    public ExecutionContext getExecutionContext() {
        return executionContext;
    }
    
    /**
     * 获取 Job 参数
     */
    public JobParameters getJobParameters() {
        return jobExecution.getJobParameters();
    }
    
    // Getters and Setters
    public int getReadCount() { return readCount; }
    public int getWriteCount() { return writeCount; }
    public int getFilterCount() { return filterCount; }
    public int getReadSkipCount() { return readSkipCount; }
    public int getWriteSkipCount() { return writeSkipCount; }
    public int getProcessSkipCount() { return processSkipCount; }
}
```

## 💻 配置示例

### 1. 传递 Job 参数

```java
@Bean
public Job parameterizedJob(JobRepository jobRepository,
                           Step processStep) {
    
    return new JobBuilder("parameterizedJob", jobRepository)
            .start(processStep)
            .build();
}

// 启动 Job 时传递参数
public void runJob(JobLauncher jobLauncher, Job job) throws Exception {
    JobParameters jobParameters = new JobParametersBuilder()
            .addString("inputFile", "input.csv")
            .addLong("timestamp", System.currentTimeMillis())
            .addDate("date", new Date())
            .toJobParameters();
    
    JobExecution execution = jobLauncher.run(job, jobParameters);
}
```

### 2. 访问 Job 参数

```java
@Component
public class ParameterAccessListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        JobParameters jobParameters = stepExecution.getJobParameters();
        
        String inputFile = jobParameters.getString("inputFile");
        Long timestamp = jobParameters.getLong("timestamp");
        Date date = jobParameters.getDate("date");
        
        logger.info("Input file: {}", inputFile);
        logger.info("Timestamp: {}", timestamp);
        logger.info("Date: {}", date);
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        return stepExecution.getExitStatus();
    }
}
```

### 3. 使用 ExecutionContext

```java
@Component
public class ExecutionContextListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext context = stepExecution.getExecutionContext();
        
        // 保存初始状态
        context.put("startTime", System.currentTimeMillis());
        context.put("processedCount", 0);
        context.put("errorCount", 0);
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        ExecutionContext context = stepExecution.getExecutionContext();
        
        // 读取保存的状态
        long startTime = (long) context.get("startTime");
        int processedCount = (int) context.get("processedCount");
        int errorCount = (int) context.get("errorCount");
        
        long duration = System.currentTimeMillis() - startTime;
        
        logger.info("Processed: {}, Errors: {}, Duration: {} ms",
            processedCount, errorCount, duration);
        
        return stepExecution.getExitStatus();
    }
}
```

### 4. 在 ItemReader 中使用参数

```java
@Component
public class ParameterizedItemReader implements ItemReader<User> {
    
    @Autowired
    private StepExecution stepExecution;
    
    private Iterator<User> iterator;
    
    @Override
    public User read() throws Exception {
        if (iterator == null) {
            // 获取参数
            JobParameters jobParameters = stepExecution.getJobParameters();
            String inputFile = jobParameters.getString("inputFile");
            
            // 根据参数读取数据
            List<User> users = readFromFile(inputFile);
            iterator = users.iterator();
        }
        
        return iterator.hasNext() ? iterator.next() : null;
    }
    
    private List<User> readFromFile(String filename) {
        // 实现读取逻辑
        return new ArrayList<>();
    }
}
```

### 5. 在 ItemProcessor 中更新 ExecutionContext

```java
@Component
public class ContextUpdatingProcessor implements ItemProcessor<User, UserDTO> {
    
    @Autowired
    private StepExecution stepExecution;
    
    @Override
    public UserDTO process(User user) throws Exception {
        ExecutionContext context = stepExecution.getExecutionContext();
        
        // 更新处理计数
        int processedCount = context.getInt("processedCount");
        context.put("processedCount", processedCount + 1);
        
        // 处理数据
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        
        return dto;
    }
}
```

## 🔄 参数和上下文的流程

### Job 参数的传递流程

```
JobLauncher.run(job, jobParameters)
    ↓
JobRepository.createJobExecution()
    ↓
创建 JobExecution
    ↓
设置 jobParameters
    ↓
Job.execute()
    ↓
Step.execute()
    ↓
StepExecution.getJobParameters()
    ↓
访问参数
```

### ExecutionContext 的存储流程

```
StepExecution.getExecutionContext()
    ↓
ExecutionContext.put(key, value)
    ↓
Step 执行
    ↓
JobRepository.saveExecutionContext()
    ↓
序列化 ExecutionContext
    ↓
保存到数据库
    ↓
Job 重启时恢复
```

## 📊 参数类型对比

### 支持的参数类型

```
类型    | 用途 | 示例
String  | 文件名、配置 | "input.csv"
Long    | 时间戳、ID | 1234567890
Double  | 数值 | 3.14
Date    | 日期 | 2024-01-01
```

## 🎯 最佳实践

### 1. 使用 JobParametersBuilder

```java
JobParameters jobParameters = new JobParametersBuilder()
        .addString("inputFile", "input.csv", true)  // 标识参数
        .addLong("timestamp", System.currentTimeMillis(), false)  // 非标识参数
        .toJobParameters();
```

### 2. 区分标识和非标识参数

```java
// 标识参数：用于区分不同的 Job 实例
.addString("date", "2024-01-01", true)

// 非标识参数：不用于区分 Job 实例
.addLong("timestamp", System.currentTimeMillis(), false)
```

### 3. 在 ExecutionContext 中保存状态

```java
ExecutionContext context = stepExecution.getExecutionContext();

// 保存处理进度
context.put("lastProcessedId", lastId);
context.put("processedCount", count);

// Job 重启时恢复进度
Long lastProcessedId = context.getLong("lastProcessedId");
```

## 🐛 常见问题

### Q1: 标识参数和非标识参数的区别是什么？

**A**: 标识参数用于生成 Job Key，相同的标识参数会被认为是同一个 Job 实例。

### Q2: ExecutionContext 的大小有限制吗？

**A**: 有，通常限制在 2500 字符以内。

### Q3: 如何在 Job 重启时恢复进度？

**A**: 使用 ExecutionContext 保存进度，Job 重启时从 ExecutionContext 恢复。

## 📚 推荐阅读

- [Spring Batch Job Parameters 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/job.html)

---

**下一章**：[条件执行和流程控制](./14_条件执行和流程控制.md)

**祝你学习愉快！** 🎉

