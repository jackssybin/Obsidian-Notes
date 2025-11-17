# Job 执行流程源码分析

深入理解 Spring Batch 中 Job 的执行流程。

## 📚 学习目标

- ✅ 理解 Job 的启动流程
- ✅ 掌握 JobLauncher 的实现
- ✅ 理解 Job 的执行流程
- ✅ 理解 Step 的执行流程
- ✅ 掌握执行结果的处理

## 🏗️ Job 执行架构

### 完整执行流程

```
JobLauncher.run(Job, JobParameters)
    ↓
Job.execute(JobExecution)
    ↓
Step1.execute(StepExecution)
    ├─ ItemReader.read()
    ├─ ItemProcessor.process()
    ├─ ItemWriter.write()
    └─ Transaction.commit()
    ↓
Step2.execute(StepExecution)
    └─ ...
    ↓
Step3.execute(StepExecution)
    └─ ...
    ↓
JobExecution.setStatus(COMPLETED)
    ↓
返回 JobExecution
```

## 🔑 关键类分析

### 1. JobLauncher

**源码位置**：`org.springframework.batch.core.launch.JobLauncher`

```java
public interface JobLauncher {
    
    /**
     * 启动 Job
     */
    JobExecution run(Job job, JobParameters jobParameters) 
        throws JobExecutionAlreadyRunningException,
               JobRestartException,
               JobInstanceAlreadyCompleteException,
               JobParametersInvalidException;
}
```

### 2. SimpleJobLauncher

**源码位置**：`org.springframework.batch.core.launch.support.SimpleJobLauncher`

```java
public class SimpleJobLauncher implements JobLauncher, InitializingBean {
    
    private JobRepository jobRepository;
    private TaskExecutor taskExecutor;
    
    @Override
    public JobExecution run(Job job, JobParameters jobParameters) 
            throws JobExecutionAlreadyRunningException,
                   JobRestartException,
                   JobInstanceAlreadyCompleteException,
                   JobParametersInvalidException {
        
        // 1. 创建 JobExecution
        JobExecution jobExecution = jobRepository.createJobExecution(
            job.getName(), jobParameters);
        
        try {
            // 2. 执行 Job
            if (taskExecutor == null) {
                // 同步执行
                job.execute(jobExecution);
            } else {
                // 异步执行
                taskExecutor.execute(() -> job.execute(jobExecution));
            }
            
        } catch (Exception e) {
            jobExecution.setStatus(BatchStatus.FAILED);
            jobExecution.addFailureException(e);
        }
        
        // 3. 保存 JobExecution
        jobRepository.update(jobExecution);
        
        return jobExecution;
    }
}
```

### 3. Job 接口

**源码位置**：`org.springframework.batch.core.Job`

```java
public interface Job {
    
    /**
     * 获取 Job 名称
     */
    String getName();
    
    /**
     * 执行 Job
     */
    void execute(JobExecution execution);
    
    /**
     * 获取 Job 的所有 Step
     */
    Collection<String> getStepNames();
    
    /**
     * 获取指定名称的 Step
     */
    Step getStep(String stepName);
}
```

### 4. SimpleJob

**源码位置**：`org.springframework.batch.core.job.SimpleJob`

```java
public class SimpleJob extends AbstractJob {
    
    private List<Step> steps = new ArrayList<>();
    
    @Override
    protected void doExecute(JobExecution jobExecution) throws Exception {
        
        StepExecution stepExecution = null;
        
        // 遍历所有 Step
        for (Step step : steps) {
            
            // 1. 创建 StepExecution
            stepExecution = jobExecution.createStepExecution(step.getName());
            
            try {
                // 2. 执行 Step
                step.execute(stepExecution);
                
                // 3. 检查 Step 的执行状态
                if (stepExecution.getStatus() == BatchStatus.FAILED) {
                    // Step 执行失败，停止 Job
                    jobExecution.setStatus(BatchStatus.FAILED);
                    break;
                }
                
            } catch (Exception e) {
                stepExecution.setStatus(BatchStatus.FAILED);
                stepExecution.addFailureException(e);
                jobExecution.setStatus(BatchStatus.FAILED);
                break;
            }
        }
        
        // 4. 设置 Job 的最终状态
        if (jobExecution.getStatus() == BatchStatus.RUNNING) {
            jobExecution.setStatus(BatchStatus.COMPLETED);
        }
    }
}
```

### 5. JobExecution

**源码位置**：`org.springframework.batch.core.JobExecution`

```java
public class JobExecution extends Entity {
    
    private final JobInstance jobInstance;
    private volatile BatchStatus status = BatchStatus.STARTING;
    private volatile ExitStatus exitStatus = ExitStatus.UNKNOWN;
    private List<Throwable> failureExceptions = new CopyOnWriteArrayList<>();
    private long startTime = System.currentTimeMillis();
    private long endTime;
    private String exitDescription;
    private ExecutionContext executionContext = new ExecutionContext();
    private Collection<StepExecution> stepExecutions = 
        Collections.synchronizedCollection(new LinkedHashSet<>());
    
    public StepExecution createStepExecution(String stepName) {
        StepExecution stepExecution = new StepExecution(stepName, this);
        this.stepExecutions.add(stepExecution);
        return stepExecution;
    }
    
    public void setStatus(BatchStatus status) {
        this.status = status;
    }
    
    public void setExitStatus(ExitStatus exitStatus) {
        this.exitStatus = exitStatus;
    }
    
    public void addFailureException(Throwable t) {
        this.failureExceptions.add(t);
    }
}
```

### 6. StepExecution

**源码位置**：`org.springframework.batch.core.StepExecution`

```java
public class StepExecution extends Entity {
    
    private final JobExecution jobExecution;
    private final String stepName;
    private volatile BatchStatus status = BatchStatus.STARTING;
    private volatile ExitStatus exitStatus = ExitStatus.UNKNOWN;
    private ExecutionContext executionContext = new ExecutionContext();
    private int readCount = 0;
    private int writeCount = 0;
    private int filterCount = 0;
    private int readSkipCount = 0;
    private int writeSkipCount = 0;
    private int processSkipCount = 0;
    private int rollbackCount = 0;
    private long startTime = System.currentTimeMillis();
    private long endTime;
    
    public void incrementReadCount() {
        readCount++;
    }
    
    public void incrementWriteCount(int count) {
        writeCount += count;
    }
    
    public void incrementFilterCount(int count) {
        filterCount += count;
    }
}
```

## 💻 Job 执行示例

### 1. 同步执行

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public JobLauncher jobLauncher(JobRepository jobRepository) {
        SimpleJobLauncher launcher = new SimpleJobLauncher();
        launcher.setJobRepository(jobRepository);
        // 不设置 TaskExecutor，使用同步执行
        return launcher;
    }
    
    @Bean
    public Job simpleJob(JobRepository jobRepository, Step step1, Step step2) {
        return new JobBuilder("simpleJob", jobRepository)
                .start(step1)
                .next(step2)
                .build();
    }
}
```

### 2. 异步执行

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public TaskExecutor jobTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.initialize();
        return executor;
    }
    
    @Bean
    public JobLauncher jobLauncher(JobRepository jobRepository,
                                   TaskExecutor jobTaskExecutor) {
        SimpleJobLauncher launcher = new SimpleJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(jobTaskExecutor);  // 设置 TaskExecutor
        return launcher;
    }
}
```

### 3. 启动 Job

```java
@Component
public class JobRunner {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job myJob;
    
    public void runJob() throws Exception {
        // 创建 JobParameters
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();
        
        // 启动 Job
        JobExecution jobExecution = jobLauncher.run(myJob, jobParameters);
        
        // 获取执行结果
        System.out.println("Job Status: " + jobExecution.getStatus());
        System.out.println("Exit Status: " + jobExecution.getExitStatus());
        
        // 获取 Step 执行信息
        for (StepExecution stepExecution : jobExecution.getStepExecutions()) {
            System.out.println("Step: " + stepExecution.getStepName());
            System.out.println("  Read Count: " + stepExecution.getReadCount());
            System.out.println("  Write Count: " + stepExecution.getWriteCount());
            System.out.println("  Filter Count: " + stepExecution.getFilterCount());
        }
    }
}
```

## 🔄 执行状态流转

### BatchStatus

```
STARTING
    ↓
STARTED
    ↓
STOPPING / FAILED / COMPLETED / ABANDONED
```

### ExitStatus

```
UNKNOWN
    ↓
EXECUTING
    ↓
COMPLETED / FAILED / NOOP / STOPPED / CUSTOM
```

## 📊 执行信息收集

### 1. 读取统计

```java
StepExecution stepExecution = jobExecution.getStepExecutions()
    .iterator().next();

System.out.println("Read Count: " + stepExecution.getReadCount());
System.out.println("Read Skip Count: " + stepExecution.getReadSkipCount());
```

### 2. 处理统计

```java
System.out.println("Process Skip Count: " + 
    stepExecution.getProcessSkipCount());
System.out.println("Filter Count: " + stepExecution.getFilterCount());
```

### 3. 写入统计

```java
System.out.println("Write Count: " + stepExecution.getWriteCount());
System.out.println("Write Skip Count: " + stepExecution.getWriteSkipCount());
```

## 🎯 执行流程监听

### 1. JobExecutionListener

```java
@Component
public class JobExecutionListenerImpl implements JobExecutionListener {
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("Job started: " + jobExecution.getJobInstance().getJobName());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("Job finished: " + jobExecution.getStatus());
    }
}
```

### 2. StepExecutionListener

```java
@Component
public class StepExecutionListenerImpl implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        System.out.println("Step started: " + stepExecution.getStepName());
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        System.out.println("Step finished: " + stepExecution.getStatus());
        return stepExecution.getExitStatus();
    }
}
```

## 🐛 常见问题

### Q1: 如何获取 Job 的执行结果？

**A**: 通过 JobExecution 对象获取：

```java
JobExecution jobExecution = jobLauncher.run(job, jobParameters);
System.out.println("Status: " + jobExecution.getStatus());
System.out.println("Exit Status: " + jobExecution.getExitStatus());
```

### Q2: 如何在 Job 执行过程中传递数据？

**A**: 使用 ExecutionContext：

```java
// 在 Step 中设置数据
stepExecution.getExecutionContext().put("key", "value");

// 在另一个 Step 中获取数据
String value = (String) stepExecution.getExecutionContext().get("key");
```

### Q3: 如何实现 Job 的条件执行？

**A**: 使用 FlowBuilder：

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

## 📚 推荐阅读

- [Spring Batch Job 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/job.html)
- [Spring Batch Execution 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/domain.html)

---

**下一章**：[ItemReader 源码分析](./05_ItemReader源码分析.md)

**祝你学习愉快！** 🎉

