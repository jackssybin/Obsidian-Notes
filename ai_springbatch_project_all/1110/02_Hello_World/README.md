# Spring Batch Hello World

这是第一个 Spring Batch 应用，演示了最基本的 Job 和 Step 配置。

## 项目目标

- ✅ 理解 Job 和 Step 的基本概念
- ✅ 学会配置和启动 Job
- ✅ 理解 Tasklet 的使用
- ✅ 学会通过 API 启动 Job

## 项目结构

```
src/main/java/com/example/batch/
├── HelloWorldApplication.java          # 应用入口
├── config/
│   └── BatchConfiguration.java          # Batch 配置
└── controller/
    └── JobController.java               # Job 控制器

src/main/resources/
└── application.properties               # 应用配置
```

## 核心代码解析

### 1. 应用入口 (HelloWorldApplication.java)

```java
@SpringBootApplication
public class HelloWorldApplication {
    public static void main(String[] args) {
        SpringApplication.run(HelloWorldApplication.class, args);
    }
}
```

- `@SpringBootApplication` 注解启用 Spring Boot 自动配置
- `SpringApplication.run()` 启动应用

### 2. Batch 配置 (BatchConfiguration.java)

#### 定义 Tasklet

```java
@Bean
public Tasklet helloWorldTasklet() {
    return (contribution, chunkContext) -> {
        System.out.println("Hello World!");
        return RepeatStatus.FINISHED;
    };
}
```

- Tasklet 是最简单的任务执行器
- 返回 `RepeatStatus.FINISHED` 表示任务完成

#### 定义 Step

```java
@Bean
public Step helloWorldStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager) {
    return new StepBuilder("helloWorldStep", jobRepository)
            .tasklet(helloWorldTasklet(), transactionManager)
            .build();
}
```

- Step 是 Job 的组成单位
- 使用 `StepBuilder` 构建 Step
- 指定 Tasklet 作为执行逻辑

#### 定义 Job

```java
@Bean
public Job helloWorldJob(JobRepository jobRepository,
                         Step helloWorldStep) {
    return new JobBuilder("helloWorldJob", jobRepository)
            .start(helloWorldStep)
            .build();
}
```

- Job 是批处理的最高级别单位
- 使用 `JobBuilder` 构建 Job
- 通过 `start()` 指定第一个 Step

### 3. Job 控制器 (JobController.java)

```java
@GetMapping("/run")
public Map<String, Object> runJob() {
    JobParameters jobParameters = new JobParametersBuilder()
            .addLong("timestamp", System.currentTimeMillis())
            .toJobParameters();
    
    JobExecution jobExecution = jobLauncher.run(helloWorldJob, jobParameters);
    // 返回执行结果
}
```

- 通过 `JobLauncher` 启动 Job
- 需要提供 `JobParameters`（每次运行需要不同的参数）
- 返回 `JobExecution` 包含执行结果

## 运行项目

### 1. 编译项目

```bash
cd 02_Hello_World
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

或者

```bash
mvn clean package
java -jar target/springbatch-helloworld-1.0.0.jar
```

### 3. 启动 Job

#### 方式 1：通过 HTTP API

```bash
# 启动 Job
curl http://localhost:8080/api/job/run

# 健康检查
curl http://localhost:8080/api/job/health
```

#### 方式 2：通过 H2 控制台查看数据库

访问 http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:testdb`
- 用户名: `sa`
- 密码: (留空)

查询 Spring Batch 表：

```sql
-- 查看 Job 实例
SELECT * FROM BATCH_JOB_INSTANCE;

-- 查看 Job 执行
SELECT * FROM BATCH_JOB_EXECUTION;

-- 查看 Step 执行
SELECT * FROM BATCH_STEP_EXECUTION;
```

## 预期输出

### 控制台输出

```
========================================
Hello World! 这是我的第一个 Spring Batch 应用
========================================
Job 名称: helloWorldJob
Step 名称: helloWorldStep
执行时间: 1697000000000
========================================
```

### API 响应

```json
{
  "success": true,
  "jobName": "helloWorldJob",
  "jobExecutionId": 1,
  "status": "COMPLETED",
  "startTime": "2023-10-11T10:00:00",
  "endTime": "2023-10-11T10:00:01",
  "message": "Job 启动成功"
}
```

## 关键概念

### Job vs Step

| 概念 | 说明 | 例子 |
|------|------|------|
| Job | 整个批处理过程 | 导入用户数据 |
| Step | Job 的组成单位 | 读取文件、处理数据、写入数据库 |

### Tasklet vs Chunk

| 概念 | 说明 | 适用场景 |
|------|------|---------|
| Tasklet | 简单任务执行器 | 简单的、非数据处理的任务 |
| Chunk | 数据块处理 | 大数据处理、Reader/Processor/Writer |

### JobParameters

- 每次 Job 运行需要不同的参数
- 用于区分不同的 Job 实例
- 常见参数：timestamp、date、id 等

## 常见问题

### 1. Job 已经运行过，无法再次运行

**原因**：JobParameters 相同

**解决**：每次运行时使用不同的 JobParameters（如 timestamp）

### 2. Spring Batch 表未创建

**原因**：`spring.batch.jdbc.initialize-database` 配置不正确

**解决**：设置为 `always`

### 3. Job 自动启动

**原因**：`spring.batch.job.enabled` 为 true

**解决**：设置为 `false`

## 下一步

完成 Hello World 后，建议：

1. 修改 Tasklet 代码，尝试不同的输出
2. 添加多个 Step，理解 Job 的流程
3. 学习 Job 和 Step 的高级配置
4. 进入第三阶段：Reader/Writer/Processor

## 参考资源

- [Spring Batch 官方文档](https://spring.io/projects/spring-batch)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [Tasklet 接口](https://docs.spring.io/spring-batch/docs/current/api/org/springframework/batch/core/step/tasklet/Tasklet.html)

