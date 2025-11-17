# 场景 1：CSV 导入数据库

这是一个常见的实战场景：从 CSV 文件导入数据到数据库。

## 场景描述

### 业务需求

- 每天从 FTP 服务器下载用户数据 CSV 文件
- 解析 CSV 文件中的用户信息
- 验证数据的有效性
- 将有效数据导入到数据库
- 记录导入结果和错误信息

### 数据流程

```
CSV 文件
  ↓
读取 CSV 行
  ↓
解析数据
  ↓
验证数据
  ↓
转换数据
  ↓
写入数据库
  ↓
记录结果
```

## 项目结构

```
src/main/java/com/example/batch/
├── CsvImportApplication.java
├── config/
│   └── CsvImportJobConfiguration.java
├── model/
│   ├── User.java                    # 用户模型
│   └── ImportResult.java            # 导入结果
├── processor/
│   └── UserValidationProcessor.java # 用户验证处理器
├── listener/
│   ├── CsvImportJobListener.java    # Job 监听器
│   └── CsvImportStepListener.java   # Step 监听器
└── controller/
    └── ImportController.java

src/main/resources/
├── application.properties
├── schema.sql                       # 数据库表结构
└── data/
    └── users.csv                    # 示例 CSV 文件
```

## 核心代码

### 1. 用户模型

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private String phone;
    private LocalDateTime createTime;
}
```

### 2. CSV 文件格式

```csv
id,name,email,age,phone
1,张三,zhangsan@example.com,28,13800000001
2,李四,lisi@example.com,32,13800000002
3,王五,wangwu@example.com,25,13800000003
```

### 3. ItemReader 配置

```java
@Bean
public FlatFileItemReader<User> csvItemReader() throws Exception {
    return new FlatFileItemReaderBuilder<User>()
            .name("csvItemReader")
            .resource(new ClassPathResource("data/users.csv"))
            .delimited()
            .names("id", "name", "email", "age", "phone")
            .linesToSkip(1)  // 跳过标题行
            .fieldSetMapper(fieldSet -> {
                User user = new User();
                user.setId(fieldSet.readLong("id"));
                user.setName(fieldSet.readString("name"));
                user.setEmail(fieldSet.readString("email"));
                user.setAge(fieldSet.readInt("age"));
                user.setPhone(fieldSet.readString("phone"));
                user.setCreateTime(LocalDateTime.now());
                return user;
            })
            .build();
}
```

### 4. ItemProcessor 配置（数据验证）

```java
@Component
public class UserValidationProcessor implements ItemProcessor<User, User> {
    
    @Override
    public User process(User user) throws Exception {
        // 验证 ID
        if (user.getId() == null || user.getId() <= 0) {
            throw new IllegalArgumentException("用户 ID 无效: " + user.getId());
        }
        
        // 验证名称
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名称不能为空");
        }
        
        // 验证邮箱
        if (!isValidEmail(user.getEmail())) {
            throw new IllegalArgumentException("邮箱格式无效: " + user.getEmail());
        }
        
        // 验证年龄
        if (user.getAge() == null || user.getAge() < 0 || user.getAge() > 150) {
            throw new IllegalArgumentException("年龄无效: " + user.getAge());
        }
        
        // 验证电话
        if (!isValidPhone(user.getPhone())) {
            throw new IllegalArgumentException("电话格式无效: " + user.getPhone());
        }
        
        return user;
    }
    
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^1[3-9]\\d{9}$");
    }
}
```

### 5. ItemWriter 配置

```java
@Bean
public JdbcBatchItemWriter<User> csvItemWriter(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<User>()
            .dataSource(dataSource)
            .sql("INSERT INTO users (id, name, email, age, phone, create_time) " +
                 "VALUES (?, ?, ?, ?, ?, ?)")
            .itemPreparedStatementSetter((user, ps) -> {
                ps.setLong(1, user.getId());
                ps.setString(2, user.getName());
                ps.setString(3, user.getEmail());
                ps.setInt(4, user.getAge());
                ps.setString(5, user.getPhone());
                ps.setTimestamp(6, Timestamp.valueOf(user.getCreateTime()));
            })
            .build();
}
```

### 6. Step 配置

```java
@Bean
public Step csvImportStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          FlatFileItemReader<User> csvItemReader,
                          UserValidationProcessor processor,
                          JdbcBatchItemWriter<User> csvItemWriter,
                          CsvImportStepListener stepListener) {
    return new StepBuilder("csvImportStep", jobRepository)
            .<User, User>chunk(100, transactionManager)
            .reader(csvItemReader)
            .processor(processor)
            .writer(csvItemWriter)
            .listener(stepListener)
            .faultTolerant()
            .skipLimit(10)
            .skip(IllegalArgumentException.class)
            .build();
}
```

### 7. Job 配置

```java
@Bean
public Job csvImportJob(JobRepository jobRepository,
                        Step csvImportStep,
                        CsvImportJobListener jobListener) {
    return new JobBuilder("csvImportJob", jobRepository)
            .listener(jobListener)
            .start(csvImportStep)
            .build();
}
```

### 8. Job Listener

```java
@Component
public class CsvImportJobListener implements JobExecutionListener {
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("========== CSV 导入开始 ==========");
        System.out.println("开始时间: " + LocalDateTime.now());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("========== CSV 导入完成 ==========");
        System.out.println("结束时间: " + LocalDateTime.now());
        System.out.println("执行状态: " + jobExecution.getStatus());
        
        if (jobExecution.getStatus().isUnsuccessful()) {
            System.out.println("导入失败，原因:");
            jobExecution.getAllFailureExceptions().forEach(e -> 
                System.out.println("  - " + e.getMessage())
            );
        }
    }
}
```

### 9. Step Listener

```java
@Component
public class CsvImportStepListener implements StepExecutionListener {
    
    @Override
    public void beforeStep(StepExecution stepExecution) {
        System.out.println("Step 开始执行: " + stepExecution.getStepName());
    }
    
    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        System.out.println("Step 执行完成");
        System.out.println("  读取数: " + stepExecution.getReadCount());
        System.out.println("  写入数: " + stepExecution.getWriteCount());
        System.out.println("  跳过数: " + stepExecution.getSkipCount());
        System.out.println("  执行状态: " + stepExecution.getStatus());
        return stepExecution.getExitStatus();
    }
}
```

## 数据库表结构

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    age INT,
    phone VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE import_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(100),
    status VARCHAR(20),
    read_count INT,
    write_count INT,
    skip_count INT,
    start_time TIMESTAMP,
    end_time TIMESTAMP
);
```

## 应用配置

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/batch_db
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA 配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Spring Batch 配置
spring.batch.job.enabled=false
spring.batch.jdbc.initialize-database=always

# 日志配置
logging.level.com.example.batch=DEBUG
```

## 运行项目

### 1. 创建数据库

```bash
mysql -u root -p < schema.sql
```

### 2. 编译项目

```bash
cd 08_场景1_CSV导入数据库
mvn clean compile
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

### 4. 启动 Job

```bash
curl http://localhost:8080/api/import/csv
```

## 预期输出

### 控制台输出

```
========== CSV 导入开始 ==========
开始时间: 2023-10-11T10:00:00
Step 开始执行: csvImportStep
读取数: 100
写入数: 98
跳过数: 2
执行状态: COMPLETED
========== CSV 导入完成 ==========
结束时间: 2023-10-11T10:00:05
执行状态: COMPLETED
```

### API 响应

```json
{
  "success": true,
  "message": "CSV 导入成功",
  "readCount": 100,
  "writeCount": 98,
  "skipCount": 2,
  "duration": "5s"
}
```

## 错误处理

### 1. 跳过无效记录

```java
.faultTolerant()
.skipLimit(10)
.skip(IllegalArgumentException.class)
```

- 最多跳过 10 条无效记录
- 其他异常会导致 Job 失败

### 2. 重试失败的操作

```java
.faultTolerant()
.retryLimit(3)
.retry(DataAccessException.class)
```

- 最多重试 3 次
- 用于处理临时性错误（如数据库连接超时）

### 3. 自定义错误处理

```java
.listener(new SkipListener<User, User>() {
    @Override
    public void onSkipInRead(Throwable t) {
        System.out.println("读取时跳过: " + t.getMessage());
    }
    
    @Override
    public void onSkipInProcess(User item, Throwable t) {
        System.out.println("处理时跳过: " + item + ", 原因: " + t.getMessage());
    }
    
    @Override
    public void onSkipInWrite(User item, Throwable t) {
        System.out.println("写入时跳过: " + item + ", 原因: " + t.getMessage());
    }
})
```

## 性能优化

### 1. 调整 Chunk 大小

```java
.chunk(100, transactionManager)  // 每次处理 100 条
```

- 更大的 chunk 大小 → 更快的处理速度，但更多的内存占用
- 更小的 chunk 大小 → 更少的内存占用，但处理速度较慢
- 建议：100-1000

### 2. 使用批量操作

```java
.itemPreparedStatementSetter((user, ps) -> {
    // 批量插入
})
```

- 比逐条插入快得多

### 3. 禁用自动提交

```properties
spring.datasource.hikari.auto-commit=false
```

## 常见问题

### 1. CSV 文件编码问题

**问题**：中文字符显示乱码

**解决**：
```java
.resource(new ClassPathResource("data/users.csv"))
.encoding("UTF-8")
```

### 2. 日期格式不匹配

**问题**：日期解析失败

**解决**：
```java
.fieldSetMapper(fieldSet -> {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    user.setCreateTime(sdf.parse(fieldSet.readString("createTime")));
})
```

### 3. 数据库连接超时

**问题**：导入大文件时连接超时

**解决**：
```properties
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.maximum-pool-size=20
```

## 下一步

完成 CSV 导入场景后，建议：

1. 尝试导入其他格式的文件（XML、JSON）
2. 实现增量导入（只导入新增数据）
3. 添加数据去重逻辑
4. 学习场景 2：数据转换和清洗

## 参考资源

- [Spring Batch FlatFileItemReader](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html#flatFiles)
- [Spring Batch JdbcBatchItemWriter](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html#database)
- [Spring Batch 错误处理](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html#faultTolerance)

