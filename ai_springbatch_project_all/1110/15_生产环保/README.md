# 生产环保

这个项目演示了如何在生产环境中部署和运维 Spring Batch 应用，包括配置管理、日志、监控、告警等。

## 学习目标

- ✅ 理解生产环境的需求
- ✅ 学会配置管理
- ✅ 学会日志管理
- ✅ 学会监控和告警
- ✅ 学会故障恢复

## 生产环境的关键需求

### 1. 可靠性
- 任务失败自动重试
- 支持断点续传
- 数据一致性保证

### 2. 可观测性
- 详细的日志记录
- 性能指标收集
- 实时监控告警

### 3. 可维护性
- 配置外部化
- 版本管理
- 文档完整

### 4. 安全性
- 数据加密
- 访问控制
- 审计日志

## 代码示例

### 1. 配置管理

```properties
# application-prod.properties

# 服务器配置
server.port=8080
server.servlet.context-path=/batch

# 数据库配置
spring.datasource.url=jdbc:mysql://prod-db:3306/batch_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# 连接池配置
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000

# JPA 配置
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Spring Batch 配置
spring.batch.job.enabled=false
spring.batch.jdbc.initialize-database=always

# 日志配置
logging.level.root=WARN
logging.level.com.example.batch=INFO
logging.file.name=/var/log/batch/application.log
logging.file.max-size=10MB
logging.file.max-history=30

# 监控配置
management.endpoints.web.exposure.include=health,metrics,prometheus
management.endpoint.health.show-details=when-authorized
management.metrics.export.prometheus.enabled=true

# 任务调度配置
spring.task.scheduling.pool.size=10
spring.task.scheduling.thread-name-prefix=batch-scheduler-
```

### 2. 环境特定配置

```java
@Configuration
@Profile("prod")
public class ProductionConfiguration {
    
    /**
     * 生产环境数据源配置
     */
    @Bean
    public DataSource productionDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv("DB_URL"));
        config.setUsername(System.getenv("DB_USERNAME"));
        config.setPassword(System.getenv("DB_PASSWORD"));
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        return new HikariDataSource(config);
    }
    
    /**
     * 生产环境任务执行器
     */
    @Bean
    public TaskExecutor productionTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
        executor.setMaxPoolSize(Runtime.getRuntime().availableProcessors() * 2);
        executor.setQueueCapacity(100);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
}
```

### 3. 日志管理

```xml
<!-- logback-spring.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- 日志文件路径 -->
    <property name="LOG_FILE" value="/var/log/batch/application.log"/>
    <property name="LOG_PATTERN" value="%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"/>
    
    <!-- 控制台输出 -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>
    </appender>
    
    <!-- 文件输出 -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_FILE}</file>
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
            <maxFileSize>10MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>
    
    <!-- 异步输出 -->
    <appender name="ASYNC_FILE" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>512</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <appender-ref ref="FILE"/>
    </appender>
    
    <!-- 日志级别 -->
    <logger name="com.example.batch" level="INFO"/>
    <logger name="org.springframework.batch" level="WARN"/>
    
    <!-- 根日志 -->
    <root level="WARN">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="ASYNC_FILE"/>
    </root>
</configuration>
```

### 4. 监控和告警

```java
@Component
public class ProductionMonitor {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductionMonitor.class);
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @Autowired
    private AlertService alertService;
    
    /**
     * 监控 Job 执行
     */
    public void monitorJobExecution(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        
        // 记录执行时间
        long duration = jobExecution.getEndTime().getTime() - 
                       jobExecution.getStartTime().getTime();
        meterRegistry.timer("batch.job.duration", "job", jobName)
                .record(duration, TimeUnit.MILLISECONDS);
        
        // 记录执行状态
        meterRegistry.counter("batch.job.executions", "job", jobName, 
                "status", jobExecution.getStatus().toString())
                .increment();
        
        // 如果失败，发送告警
        if (jobExecution.getStatus().isUnsuccessful()) {
            alertService.sendAlert(
                "Job 执行失败",
                "Job: " + jobName + ", 状态: " + jobExecution.getStatus()
            );
        }
        
        // 如果执行时间过长，发送告警
        if (duration > 3600000) {  // 1 小时
            alertService.sendAlert(
                "Job 执行时间过长",
                "Job: " + jobName + ", 耗时: " + duration + "ms"
            );
        }
    }
    
    /**
     * 监控 Step 执行
     */
    public void monitorStepExecution(StepExecution stepExecution) {
        String stepName = stepExecution.getStepName();
        
        // 记录读取数
        meterRegistry.gauge("batch.step.read.count", stepExecution.getReadCount(),
                "step", stepName);
        
        // 记录写入数
        meterRegistry.gauge("batch.step.write.count", stepExecution.getWriteCount(),
                "step", stepName);
        
        // 记录跳过数
        meterRegistry.gauge("batch.step.skip.count", stepExecution.getSkipCount(),
                "step", stepName);
        
        // 如果跳过数过多，发送告警
        if (stepExecution.getSkipCount() > 100) {
            alertService.sendAlert(
                "Step 跳过数过多",
                "Step: " + stepName + ", 跳过数: " + stepExecution.getSkipCount()
            );
        }
    }
}
```

### 5. 告警服务

```java
@Service
public class AlertService {
    
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private DingTalkService dingTalkService;
    
    /**
     * 发送告警
     */
    public void sendAlert(String title, String message) {
        logger.warn("发送告警: {} - {}", title, message);
        
        // 发送邮件
        try {
            emailService.sendAlert(title, message);
        } catch (Exception e) {
            logger.error("发送邮件告警失败", e);
        }
        
        // 发送钉钉消息
        try {
            dingTalkService.sendAlert(title, message);
        } catch (Exception e) {
            logger.error("发送钉钉告警失败", e);
        }
    }
}
```

### 6. 健康检查

```java
@Component
public class BatchHealthIndicator extends AbstractHealthIndicator {
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {
        // 检查最近的 Job 执行
        JobExecutionLog lastExecution = jobExecutionRepository.findFirstByOrderByStartTimeDesc();
        
        if (lastExecution == null) {
            builder.unknown().withDetail("message", "没有执行记录");
            return;
        }
        
        // 检查最近执行是否成功
        if ("COMPLETED".equals(lastExecution.getStatus())) {
            builder.up()
                    .withDetail("lastExecution", lastExecution.getStartTime())
                    .withDetail("status", lastExecution.getStatus());
        } else {
            builder.down()
                    .withDetail("lastExecution", lastExecution.getStartTime())
                    .withDetail("status", lastExecution.getStatus());
        }
    }
}
```

### 7. 优雅关闭

```java
@Configuration
public class GracefulShutdownConfiguration {
    
    @Bean
    public GracefulShutdownHook gracefulShutdownHook(TaskExecutor taskExecutor) {
        return new GracefulShutdownHook(taskExecutor);
    }
}

@Component
public class GracefulShutdownHook {
    
    private static final Logger logger = LoggerFactory.getLogger(GracefulShutdownHook.class);
    
    private final TaskExecutor taskExecutor;
    
    public GracefulShutdownHook(TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }
    
    private void shutdown() {
        logger.info("开始优雅关闭...");
        
        if (taskExecutor instanceof ThreadPoolTaskExecutor) {
            ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) taskExecutor;
            executor.shutdown();
            try {
                if (!executor.getThreadPoolExecutor().awaitTermination(60, TimeUnit.SECONDS)) {
                    logger.warn("任务执行器未在 60 秒内关闭");
                    executor.getThreadPoolExecutor().shutdownNow();
                }
            } catch (InterruptedException e) {
                logger.error("等待任务执行器关闭时被中断", e);
                executor.getThreadPoolExecutor().shutdownNow();
            }
        }
        
        logger.info("优雅关闭完成");
    }
}
```

### 8. 部署配置

```dockerfile
# Dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app

# 复制应用
COPY target/batch-app.jar app.jar

# 创建日志目录
RUN mkdir -p /var/log/batch

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-Xmx1024m", "-Xms512m", \
            "-Dspring.profiles.active=prod", \
            "-jar", "app.jar"]
```

### 9. Docker Compose 配置

```yaml
# docker-compose.yml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: batch_db
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  batch-app:
    build: .
    environment:
      DB_URL: jdbc:mysql://mysql:3306/batch_db
      DB_USERNAME: root
      DB_PASSWORD: root
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    volumes:
      - /var/log/batch:/var/log/batch

volumes:
  mysql_data:
```

## 生产环境检查清单

### 部署前
- [ ] 代码审查完成
- [ ] 单元测试通过
- [ ] 集成测试通过
- [ ] 性能测试通过
- [ ] 安全审计完成

### 部署时
- [ ] 备份数据库
- [ ] 准备回滚方案
- [ ] 通知相关人员
- [ ] 监控系统就绪

### 部署后
- [ ] 验证功能正常
- [ ] 检查日志无异常
- [ ] 监控指标正常
- [ ] 性能指标达标

## 常见问题

### 1. 应用启动失败

**原因**：
- 数据库连接失败
- 配置错误
- 依赖缺失

**解决**：
- 检查数据库连接
- 验证配置文件
- 检查依赖版本

### 2. 任务执行失败

**原因**：
- 数据异常
- 资源不足
- 业务逻辑错误

**解决**：
- 查看详细日志
- 检查系统资源
- 调试业务逻辑

### 3. 性能下降

**原因**：
- 数据量增加
- 资源不足
- 配置不优

**解决**：
- 优化查询
- 增加资源
- 调整配置

## 下一步

完成生产环保后，建议：

1. 进入综合项目
2. 实践部署流程
3. 建立运维规范

## 参考资源

- [Spring Boot 生产环保](https://spring.io/guides/gs/spring-boot-docker/)
- [Docker 最佳实践](https://docs.docker.com/develop/dev-best-practices/)
- [Kubernetes 部署](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/)

