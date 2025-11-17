# 综合项目：企业级批处理系统

这是一个完整的企业级批处理系统，综合应用了前面所有阶段学到的知识。

## 项目概述

### 业务背景

某电商平台需要构建一个完整的批处理系统，用于：
- 每天凌晨 2 点生成日报
- 每小时同步库存数据
- 每周一生成周报
- 每月 1 号生成月报
- 支持手动触发任务
- 提供完整的监控和告警

### 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    API 层                                │
│  (Job 启动、查询、监控)                                  │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                  业务逻辑层                              │
│  (日报、周报、月报、库存同步)                            │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                 Spring Batch 层                          │
│  (Job、Step、Reader、Processor、Writer)                 │
└─────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────┐
│                  数据访问层                              │
│  (数据库、缓存、消息队列)                                │
└─────────────────────────────────────────────────────────┘
```

## 项目结构

```
src/main/java/com/example/batch/
├── ComprehensiveApplication.java
├── config/
│   ├── BatchConfiguration.java           # Batch 配置
│   ├── SchedulingConfiguration.java      # 定时配置
│   ├── CacheConfiguration.java           # 缓存配置
│   └── MonitoringConfiguration.java      # 监控配置
├── model/
│   ├── DailyReport.java                  # 日报
│   ├── WeeklyReport.java                 # 周报
│   ├── MonthlyReport.java                # 月报
│   ├── InventorySync.java                # 库存同步
│   └── JobExecutionLog.java              # 执行日志
├── processor/
│   ├── DailyReportProcessor.java         # 日报处理器
│   ├── WeeklyReportProcessor.java        # 周报处理器
│   ├── MonthlyReportProcessor.java       # 月报处理器
│   └── InventorySyncProcessor.java       # 库存同步处理器
├── service/
│   ├── ReportService.java                # 报表服务
│   ├── InventoryService.java             # 库存服务
│   ├── MonitoringService.java            # 监控服务
│   └── AlertService.java                 # 告警服务
├── listener/
│   ├── ComprehensiveJobListener.java     # Job 监听器
│   ├── ComprehensiveStepListener.java    # Step 监听器
│   └── ComprehensiveSkipListener.java    # Skip 监听器
├── scheduler/
│   └── ComprehensiveScheduler.java       # 定时调度器
├── controller/
│   ├── JobController.java                # Job 控制器
│   ├── MonitorController.java            # 监控控制器
│   └── ReportController.java             # 报表控制器
└── repository/
    ├── DailyReportRepository.java
    ├── WeeklyReportRepository.java
    ├── MonthlyReportRepository.java
    └── JobExecutionLogRepository.java
```

## 核心功能

### 1. 日报生成

```java
@Bean
public Job dailyReportJob(JobRepository jobRepository,
                          Step dailyReportStep,
                          ComprehensiveJobListener jobListener) {
    return new JobBuilder("dailyReportJob", jobRepository)
            .listener(jobListener)
            .start(dailyReportStep)
            .build();
}

@Bean
public Step dailyReportStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            ItemReader<Order> dailyOrderReader,
                            DailyReportProcessor processor,
                            ItemWriter<DailyReport> dailyReportWriter,
                            ComprehensiveStepListener stepListener) {
    return new StepBuilder("dailyReportStep", jobRepository)
            .<Order, DailyReport>chunk(100, transactionManager)
            .reader(dailyOrderReader)
            .processor(processor)
            .writer(dailyReportWriter)
            .listener(stepListener)
            .faultTolerant()
            .skipLimit(10)
            .skip(IllegalArgumentException.class)
            .build();
}
```

### 2. 库存同步

```java
@Bean
public Job inventorySyncJob(JobRepository jobRepository,
                            Step inventorySyncStep,
                            ComprehensiveJobListener jobListener) {
    return new JobBuilder("inventorySyncJob", jobRepository)
            .listener(jobListener)
            .start(inventorySyncStep)
            .build();
}

@Bean
public Step inventorySyncStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              ItemReader<Inventory> inventoryReader,
                              InventorySyncProcessor processor,
                              ItemWriter<InventorySync> inventorySyncWriter,
                              ComprehensiveStepListener stepListener) {
    return new StepBuilder("inventorySyncStep", jobRepository)
            .<Inventory, InventorySync>chunk(500, transactionManager)
            .reader(inventoryReader)
            .processor(processor)
            .writer(inventorySyncWriter)
            .listener(stepListener)
            .taskExecutor(taskExecutor())
            .throttleLimit(10)
            .build();
}
```

### 3. 定时调度

```java
@Component
public class ComprehensiveScheduler {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job dailyReportJob;
    
    @Autowired
    private Job inventorySyncJob;
    
    /**
     * 每天凌晨 2 点生成日报
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduleDailyReport() {
        launchJob("dailyReportJob", dailyReportJob);
    }
    
    /**
     * 每小时同步库存
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void scheduleInventorySync() {
        launchJob("inventorySyncJob", inventorySyncJob);
    }
    
    /**
     * 每周一凌晨 3 点生成周报
     */
    @Scheduled(cron = "0 0 3 ? * MON")
    public void scheduleWeeklyReport() {
        // 实现周报生成
    }
    
    /**
     * 每月 1 号凌晨 4 点生成月报
     */
    @Scheduled(cron = "0 0 4 1 * ?")
    public void scheduleMonthlyReport() {
        // 实现月报生成
    }
    
    private void launchJob(String jobName, Job job) {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(job, jobParameters);
        } catch (Exception e) {
            System.out.println("Job 启动失败: " + jobName);
            e.printStackTrace();
        }
    }
}
```

### 4. 监控和告警

```java
@Service
public class MonitoringService {
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @Autowired
    private AlertService alertService;
    
    /**
     * 监控 Job 执行
     */
    public void monitorJobExecution(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        long duration = jobExecution.getEndTime().getTime() - 
                       jobExecution.getStartTime().getTime();
        
        // 记录指标
        meterRegistry.timer("batch.job.duration", "job", jobName)
                .record(duration, TimeUnit.MILLISECONDS);
        
        // 发送告警
        if (jobExecution.getStatus().isUnsuccessful()) {
            alertService.sendAlert(
                "Job 执行失败",
                "Job: " + jobName + ", 状态: " + jobExecution.getStatus()
            );
        }
    }
}
```

### 5. API 接口

```java
@RestController
@RequestMapping("/api")
public class JobController {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Map<String, Job> jobs;
    
    /**
     * 启动 Job
     */
    @PostMapping("/job/start")
    public Map<String, Object> startJob(@RequestParam String jobName) {
        // 实现启动 Job
    }
    
    /**
     * 查询 Job 状态
     */
    @GetMapping("/job/status/{jobName}")
    public Map<String, Object> getJobStatus(@PathVariable String jobName) {
        // 实现查询 Job 状态
    }
    
    /**
     * 查询执行历史
     */
    @GetMapping("/job/history/{jobName}")
    public List<JobExecutionLog> getJobHistory(@PathVariable String jobName) {
        // 实现查询执行历史
    }
}

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {
    
    @Autowired
    private MonitoringService monitoringService;
    
    /**
     * 获取监控数据
     */
    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        // 实现获取监控数据
    }
    
    /**
     * 获取告警列表
     */
    @GetMapping("/alerts")
    public List<Alert> getAlerts() {
        // 实现获取告警列表
    }
}
```

## 数据库表结构

```sql
-- 日报表
CREATE TABLE daily_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_date DATE,
    total_orders INT,
    total_revenue DECIMAL(10, 2),
    new_customers INT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 库存同步表
CREATE TABLE inventory_sync (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT,
    quantity INT,
    sync_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Job 执行日志表
CREATE TABLE job_execution_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(100),
    status VARCHAR(20),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    duration BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 告警表
CREATE TABLE alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200),
    message TEXT,
    severity VARCHAR(20),
    status VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## 应用配置

```properties
# application.properties

# 服务器配置
server.port=8080
spring.application.name=comprehensive-batch

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/batch_db
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Spring Batch 配置
spring.batch.job.enabled=false
spring.batch.jdbc.initialize-database=always

# 日志配置
logging.level.root=WARN
logging.level.com.example.batch=INFO

# 监控配置
management.endpoints.web.exposure.include=health,metrics,prometheus
```

## 运行项目

### 1. 编译项目

```bash
cd 16_综合项目
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动 Job

```bash
# 启动日报生成
curl -X POST http://localhost:8080/api/job/start?jobName=dailyReportJob

# 启动库存同步
curl -X POST http://localhost:8080/api/job/start?jobName=inventorySyncJob
```

### 4. 查看监控

```bash
# 获取监控数据
curl http://localhost:8080/api/monitor/metrics

# 获取告警列表
curl http://localhost:8080/api/monitor/alerts
```

## 学习成果

完成综合项目后，你将掌握：

1. **核心概念**
   - Job、Step、Reader、Processor、Writer
   - Chunk 处理模式
   - 事务管理

2. **实战技能**
   - CSV 导入
   - 数据转换和清洗
   - 定时批处理
   - 大数据处理

3. **高级特性**
   - 并行处理
   - 监控和管理
   - 性能优化
   - 生产环保

4. **企业级应用**
   - 完整的系统设计
   - 生产环境部署
   - 监控和告警
   - 故障恢复

## 下一步建议

1. **深入学习**
   - 研究 Spring Batch 源码
   - 学习高级配置
   - 研究性能优化

2. **实践应用**
   - 在实际项目中应用
   - 处理复杂业务场景
   - 优化系统性能

3. **扩展学习**
   - 学习 Spring Cloud
   - 学习微服务架构
   - 学习分布式系统

## 参考资源

- [Spring Batch 官方文档](https://spring.io/projects/spring-batch)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [Spring Batch GitHub](https://github.com/spring-projects/spring-batch)

## 总结

通过本教程的学习，你已经掌握了 Spring Batch 的核心知识和实战技能。现在你可以：

- ✅ 理解 Spring Batch 的架构和原理
- ✅ 设计和实现批处理系统
- ✅ 处理各种实际场景
- ✅ 优化系统性能
- ✅ 部署生产环境

祝你在 Spring Batch 的学习和应用中取得成功！🎉

