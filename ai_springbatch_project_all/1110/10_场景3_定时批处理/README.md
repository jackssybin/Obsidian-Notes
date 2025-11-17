# 场景 3：定时批处理

这是一个常见的场景：定时执行批处理任务，例如每天凌晨生成报表、每小时同步数据等。

## 场景描述

### 业务需求

- 每天凌晨 2 点执行数据统计任务
- 每小时执行一次数据同步
- 每周一生成周报
- 每月 1 号生成月报
- 支持手动触发任务

### 实现方式

```
定时触发
  ↓
启动 Job
  ↓
执行批处理
  ↓
生成报表/同步数据
  ↓
发送通知
```

## 项目结构

```
src/main/java/com/example/batch/
├── ScheduledBatchApplication.java
├── config/
│   ├── SchedulingConfiguration.java      # 定时配置
│   └── ScheduledJobConfiguration.java    # Job 配置
├── scheduler/
│   ├── BatchScheduler.java               # 批处理调度器
│   └── JobScheduleManager.java           # Job 调度管理器
├── model/
│   ├── DailyReport.java                  # 日报
│   ├── HourlySync.java                   # 小时同步
│   └── ScheduleLog.java                  # 调度日志
├── service/
│   ├── ReportService.java                # 报表服务
│   └── SyncService.java                  # 同步服务
└── controller/
    └── ScheduleController.java
```

## 核心代码

### 1. 定时配置

```java
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
    
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("batch-scheduler-");
        scheduler.initialize();
        return scheduler;
    }
}
```

### 2. 批处理调度器

```java
@Component
public class BatchScheduler {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job dailyReportJob;
    
    @Autowired
    private Job hourlySyncJob;
    
    /**
     * 每天凌晨 2 点执行日报生成
     * Cron 表达式：0 0 2 * * ?
     * 含义：每天 2:00:00 执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduleDailyReport() {
        System.out.println("========== 定时任务：日报生成 ==========");
        System.out.println("执行时间: " + LocalDateTime.now());
        
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .addString("reportDate", LocalDate.now().toString())
                    .toJobParameters();
            
            JobExecution jobExecution = jobLauncher.run(dailyReportJob, jobParameters);
            
            System.out.println("日报生成完成");
            System.out.println("执行状态: " + jobExecution.getStatus());
            
        } catch (Exception e) {
            System.out.println("日报生成失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 每小时执行一次数据同步
     * Cron 表达式：0 0 * * * ?
     * 含义：每小时的 0 分 0 秒执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void scheduleHourlySync() {
        System.out.println("========== 定时任务：小时同步 ==========");
        System.out.println("执行时间: " + LocalDateTime.now());
        
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .addString("syncHour", LocalDateTime.now().getHour() + "")
                    .toJobParameters();
            
            JobExecution jobExecution = jobLauncher.run(hourlySyncJob, jobParameters);
            
            System.out.println("数据同步完成");
            System.out.println("执行状态: " + jobExecution.getStatus());
            
        } catch (Exception e) {
            System.out.println("数据同步失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 每周一凌晨 3 点执行周报生成
     * Cron 表达式：0 0 3 ? * MON
     * 含义：每周一 3:00:00 执行
     */
    @Scheduled(cron = "0 0 3 ? * MON")
    public void scheduleWeeklyReport() {
        System.out.println("========== 定时任务：周报生成 ==========");
        System.out.println("执行时间: " + LocalDateTime.now());
        // 实现周报生成逻辑
    }
    
    /**
     * 每月 1 号凌晨 4 点执行月报生成
     * Cron 表达式：0 0 4 1 * ?
     * 含义：每月 1 号 4:00:00 执行
     */
    @Scheduled(cron = "0 0 4 1 * ?")
    public void scheduleMonthlyReport() {
        System.out.println("========== 定时任务：月报生成 ==========");
        System.out.println("执行时间: " + LocalDateTime.now());
        // 实现月报生成逻辑
    }
}
```

### 3. Cron 表达式说明

```
Cron 表达式格式：秒 分 时 日 月 周 [年]

字段说明：
- 秒：0-59
- 分：0-59
- 时：0-23
- 日：1-31
- 月：1-12 或 JAN-DEC
- 周：0-6 或 SUN-SAT (0 和 7 都表示周日)
- 年：可选，1970-2099

特殊字符：
- *：任意值
- ?：不指定值（用于日和周）
- -：范围，如 1-5
- ,：列表，如 1,3,5
- /：步长，如 */5 表示每 5 个单位
- L：最后，如 L 表示最后一天
- W：工作日，如 15W 表示最近的工作日
- #：第几个，如 2#3 表示第 3 个周二

常见例子：
- 0 0 2 * * ?          每天 2:00:00
- 0 0 * * * ?          每小时 0 分 0 秒
- 0 0 0 * * ?          每天 0:00:00
- 0 0 0 ? * MON        每周一 0:00:00
- 0 0 0 1 * ?          每月 1 号 0:00:00
- 0 0 0 1 1 ?          每年 1 月 1 号 0:00:00
- 0 */5 * * * ?        每 5 分钟执行一次
- 0 0 0,6,12,18 * * ?  每天 0、6、12、18 点执行
```

### 4. Job 调度管理器

```java
@Service
public class JobScheduleManager {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job dailyReportJob;
    
    @Autowired
    private TaskScheduler taskScheduler;
    
    /**
     * 手动启动 Job
     */
    public JobExecution startJob(String jobName) throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();
        
        Job job = getJobByName(jobName);
        if (job == null) {
            throw new IllegalArgumentException("Job 不存在: " + jobName);
        }
        
        return jobLauncher.run(job, jobParameters);
    }
    
    /**
     * 动态调度 Job
     */
    public void scheduleJob(String jobName, String cronExpression) {
        taskScheduler.schedule(() -> {
            try {
                startJob(jobName);
            } catch (Exception e) {
                System.out.println("Job 执行失败: " + e.getMessage());
            }
        }, new CronTrigger(cronExpression));
    }
    
    /**
     * 根据名称获取 Job
     */
    private Job getJobByName(String jobName) {
        // 实现根据名称获取 Job 的逻辑
        if ("dailyReportJob".equals(jobName)) {
            return dailyReportJob;
        }
        return null;
    }
}
```

### 5. 日报模型

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyReport {
    private Long id;
    private LocalDate reportDate;
    private Integer totalUsers;
    private Integer newUsers;
    private Integer activeUsers;
    private BigDecimal totalRevenue;
    private LocalDateTime createTime;
}
```

### 6. 报表服务

```java
@Service
public class ReportService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 生成日报
     */
    public DailyReport generateDailyReport(LocalDate reportDate) {
        DailyReport report = new DailyReport();
        report.setReportDate(reportDate);
        
        // 统计总用户数
        report.setTotalUsers(userRepository.countAll());
        
        // 统计新增用户数
        report.setNewUsers(userRepository.countNewUsersByDate(reportDate));
        
        // 统计活跃用户数
        report.setActiveUsers(userRepository.countActiveUsersByDate(reportDate));
        
        // 统计总收入
        report.setTotalRevenue(userRepository.sumRevenueByDate(reportDate));
        
        report.setCreateTime(LocalDateTime.now());
        
        return report;
    }
}
```

### 7. Job 配置

```java
@Configuration
public class ScheduledJobConfiguration {
    
    @Bean
    public ItemReader<User> dailyReportReader(UserRepository userRepository) {
        return new RepositoryItemReader<User>() {
            {
                setRepository(userRepository);
                setMethodName("findAll");
                setPageSize(100);
            }
        };
    }
    
    @Bean
    public ItemProcessor<User, DailyReport> dailyReportProcessor(ReportService reportService) {
        return user -> {
            // 处理逻辑
            return null;
        };
    }
    
    @Bean
    public ItemWriter<DailyReport> dailyReportWriter(DailyReportRepository reportRepository) {
        return reports -> {
            reportRepository.saveAll(reports);
        };
    }
    
    @Bean
    public Step dailyReportStep(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager,
                                ItemReader<User> dailyReportReader,
                                ItemProcessor<User, DailyReport> dailyReportProcessor,
                                ItemWriter<DailyReport> dailyReportWriter) {
        return new StepBuilder("dailyReportStep", jobRepository)
                .<User, DailyReport>chunk(100, transactionManager)
                .reader(dailyReportReader)
                .processor(dailyReportProcessor)
                .writer(dailyReportWriter)
                .build();
    }
    
    @Bean
    public Job dailyReportJob(JobRepository jobRepository,
                              Step dailyReportStep) {
        return new JobBuilder("dailyReportJob", jobRepository)
                .start(dailyReportStep)
                .build();
    }
}
```

### 8. 控制器

```java
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    
    @Autowired
    private JobScheduleManager scheduleManager;
    
    /**
     * 手动启动 Job
     */
    @PostMapping("/start")
    public Map<String, Object> startJob(@RequestParam String jobName) {
        Map<String, Object> result = new HashMap<>();
        try {
            JobExecution jobExecution = scheduleManager.startJob(jobName);
            result.put("success", true);
            result.put("jobName", jobName);
            result.put("status", jobExecution.getStatus().toString());
            result.put("message", "Job 启动成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Job 启动失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 动态调度 Job
     */
    @PostMapping("/schedule")
    public Map<String, Object> scheduleJob(@RequestParam String jobName,
                                           @RequestParam String cronExpression) {
        Map<String, Object> result = new HashMap<>();
        try {
            scheduleManager.scheduleJob(jobName, cronExpression);
            result.put("success", true);
            result.put("jobName", jobName);
            result.put("cronExpression", cronExpression);
            result.put("message", "Job 调度成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Job 调度失败: " + e.getMessage());
        }
        return result;
    }
}
```

## 应用配置

```properties
# 定时任务配置
spring.task.scheduling.pool.size=10
spring.task.scheduling.thread-name-prefix=batch-scheduler-

# Spring Batch 配置
spring.batch.job.enabled=false
spring.batch.jdbc.initialize-database=always

# 日志配置
logging.level.com.example.batch=DEBUG
```

## 运行项目

### 1. 编译项目

```bash
cd 10_场景3_定时批处理
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 手动启动 Job

```bash
curl -X POST http://localhost:8080/api/schedule/start?jobName=dailyReportJob
```

### 4. 动态调度 Job

```bash
curl -X POST "http://localhost:8080/api/schedule/schedule?jobName=dailyReportJob&cronExpression=0 0 2 * * ?"
```

## 预期输出

### 定时执行

```
========== 定时任务：日报生成 ==========
执行时间: 2023-10-11T02:00:00
日报生成完成
执行状态: COMPLETED
```

### API 响应

```json
{
  "success": true,
  "jobName": "dailyReportJob",
  "status": "COMPLETED",
  "message": "Job 启动成功"
}
```

## 常见问题

### 1. 定时任务没有执行

**原因**：
- 没有添加 `@EnableScheduling` 注解
- Cron 表达式错误
- 应用没有启动

**解决**：
- 检查 `@EnableScheduling` 注解
- 验证 Cron 表达式
- 查看应用日志

### 2. 定时任务执行失败

**原因**：
- Job 配置错误
- 数据库连接失败
- 业务逻辑异常

**解决**：
- 检查 Job 配置
- 检查数据库连接
- 查看异常日志

### 3. 定时任务执行时间不准确

**原因**：
- 系统时间不准确
- 任务执行时间过长
- 线程池大小不足

**解决**：
- 同步系统时间
- 优化任务性能
- 增加线程池大小

## 下一步

完成定时批处理场景后，建议：

1. 实现更复杂的定时规则
2. 添加任务监控和告警
3. 实现任务失败重试
4. 学习场景 4：大数据处理

## 参考资源

- [Spring Scheduling](https://spring.io/guides/gs/scheduling-tasks/)
- [Cron 表达式](https://en.wikipedia.org/wiki/Cron)
- [Spring Batch Job 启动](https://docs.spring.io/spring-batch/docs/current/reference/html/job.html)

