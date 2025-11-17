# 核心 API 变更

详细说明 Spring Batch 4.3.6 到 5.3.x 的核心 API 变更。

## 📚 学习目标

- ✅ 了解 JobBuilder 的变更
- ✅ 了解 StepBuilder 的变更
- ✅ 了解 ItemReader/Writer/Processor 的变更
- ✅ 了解 Listener 的变更
- ✅ 掌握代码迁移方法

## 🔄 JobBuilder 变更

### 4.3.6 版本

```java
// 旧方式 - 需要手动设置 repository
JobBuilder jobBuilder = new JobBuilder("myJob");
jobBuilder.repository(jobRepository);
jobBuilder.start(step1)
    .next(step2)
    .build();
```

### 5.3.x 版本

```java
// 新方式 - 在构造函数中传入 repository
Job job = new JobBuilder("myJob", jobRepository)
    .start(step1)
    .next(step2)
    .build();
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| 构造函数 | JobBuilder(String) | JobBuilder(String, JobRepository) | 参数变更 |
| repository() | 需要调用 | 在构造函数中传入 | 简化 API |
| 流畅性 | 一般 | 更好 | 改进 |

## 🔄 StepBuilder 变更

### 4.3.6 版本

```java
// 旧方式
StepBuilder stepBuilder = new StepBuilder("myStep");
stepBuilder.repository(jobRepository);
stepBuilder.transactionManager(transactionManager);
stepBuilder.<User, UserDTO>chunk(100)
    .reader(itemReader())
    .processor(itemProcessor())
    .writer(itemWriter())
    .build();
```

### 5.3.x 版本

```java
// 新方式
Step step = new StepBuilder("myStep", jobRepository)
    .transactionManager(transactionManager)
    .<User, UserDTO>chunk(100)
    .reader(itemReader())
    .processor(itemProcessor())
    .writer(itemWriter())
    .build();
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| 构造函数 | StepBuilder(String) | StepBuilder(String, JobRepository) | 参数变更 |
| repository() | 需要调用 | 在构造函数中传入 | 简化 API |
| 链式调用 | 支持 | 更好支持 | 改进 |

## 🔄 ItemReader 变更

### 4.3.6 版本

```java
// JdbcCursorItemReader
JdbcCursorItemReader<User> reader = new JdbcCursorItemReader<>();
reader.setDataSource(dataSource);
reader.setSql("SELECT * FROM users");
reader.setRowMapper(new RowMapper<User>() {
    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        return user;
    }
});
reader.afterPropertiesSet();
```

### 5.3.x 版本

```java
// JdbcCursorItemReader - 使用 Lambda
JdbcCursorItemReader<User> reader = new JdbcCursorItemReader<>();
reader.setDataSource(dataSource);
reader.setSql("SELECT * FROM users");
reader.setRowMapper((rs, rowNum) -> {
    User user = new User();
    user.setId(rs.getLong("id"));
    user.setName(rs.getString("name"));
    return user;
});
reader.afterPropertiesSet();
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| RowMapper | 匿名类 | Lambda | 简化代码 |
| 初始化 | afterPropertiesSet() | 自动 | 简化初始化 |
| 类型安全 | 一般 | 更好 | 改进 |

## 🔄 ItemWriter 变更

### 4.3.6 版本

```java
// JdbcBatchItemWriter
JdbcBatchItemWriter<User> writer = new JdbcBatchItemWriter<>();
writer.setDataSource(dataSource);
writer.setSql("INSERT INTO users (id, name) VALUES (?, ?)");
writer.setItemPreparedStatementSetter(new ItemPreparedStatementSetter<User>() {
    @Override
    public void setValues(User user, PreparedStatement ps) throws SQLException {
        ps.setLong(1, user.getId());
        ps.setString(2, user.getName());
    }
});
writer.afterPropertiesSet();
```

### 5.3.x 版本

```java
// JdbcBatchItemWriter - 使用 Lambda
JdbcBatchItemWriter<User> writer = new JdbcBatchItemWriter<>();
writer.setDataSource(dataSource);
writer.setSql("INSERT INTO users (id, name) VALUES (?, ?)");
writer.setItemPreparedStatementSetter((user, ps) -> {
    ps.setLong(1, user.getId());
    ps.setString(2, user.getName());
});
writer.afterPropertiesSet();
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| ItemPreparedStatementSetter | 匿名类 | Lambda | 简化代码 |
| 初始化 | afterPropertiesSet() | 自动 | 简化初始化 |
| 类型安全 | 一般 | 更好 | 改进 |

## 🔄 ItemProcessor 变更

### 4.3.6 版本

```java
// 自定义 Processor
public class UserProcessor implements ItemProcessor<User, UserDTO> {
    @Override
    public UserDTO process(User user) throws Exception {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        return dto;
    }
}
```

### 5.3.x 版本

```java
// 自定义 Processor - 支持更多特性
@Component
public class UserProcessor implements ItemProcessor<User, UserDTO> {
    
    @Autowired
    private UserService userService;
    
    @Override
    public UserDTO process(User user) throws Exception {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        // 可以使用 Spring 注入的 Bean
        dto.setStatus(userService.getStatus(user.getId()));
        return dto;
    }
}
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| 依赖注入 | 支持 | 更好支持 | 改进 |
| 注解 | 基础 | 更多 | 增强 |
| 功能 | 基础 | 更强大 | 改进 |

## 🔄 Listener 变更

### 4.3.6 版本

```java
// 实现接口
public class MyJobListener implements JobExecutionListener {
    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("Job started");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        System.out.println("Job ended");
    }
}
```

### 5.3.x 版本

```java
// 使用注解 - 更灵活
@Component
public class MyJobListener {
    
    @BeforeJob
    public void beforeJob(JobExecution jobExecution) {
        System.out.println("Job started");
    }

    @AfterJob
    public void afterJob(JobExecution jobExecution) {
        System.out.println("Job ended");
    }
}
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| 实现方式 | 接口 | 注解 | 更灵活 |
| 代码量 | 较多 | 较少 | 简化 |
| 功能 | 基础 | 更强大 | 改进 |

## 🔄 配置类变更

### 4.3.6 版本

```java
@Configuration
@EnableBatchProcessing
public class BatchConfig {
    
    @Autowired
    private JobBuilderFactory jobBuilderFactory;
    
    @Autowired
    private StepBuilderFactory stepBuilderFactory;
    
    @Bean
    public Job job() {
        return jobBuilderFactory.get("job")
            .start(step())
            .build();
    }
    
    @Bean
    public Step step() {
        return stepBuilderFactory.get("step")
            .<User, UserDTO>chunk(100)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .build();
    }
}
```

### 5.3.x 版本

```java
@Configuration
public class BatchConfig {
    
    @Bean
    public Job job(JobRepository jobRepository, Step step) {
        return new JobBuilder("job", jobRepository)
            .start(step)
            .build();
    }
    
    @Bean
    public Step step(JobRepository jobRepository,
                    PlatformTransactionManager transactionManager) {
        return new StepBuilder("step", jobRepository)
            .transactionManager(transactionManager)
            .<User, UserDTO>chunk(100)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .build();
    }
}
```

### 变更说明

| 方面 | 4.3.6 | 5.3.x | 说明 |
|------|-------|-------|------|
| @EnableBatchProcessing | 需要 | 不需要 | 自动配置 |
| JobBuilderFactory | 需要注入 | 不需要 | 直接使用 Builder |
| StepBuilderFactory | 需要注入 | 不需要 | 直接使用 Builder |
| 依赖注入 | 工厂类 | 直接注入 | 更简洁 |

## 📊 API 变更总结

| 组件 | 4.3.6 | 5.3.x | 迁移难度 |
|------|-------|-------|---------|
| JobBuilder | 需要 repository() | 构造函数传入 | 低 |
| StepBuilder | 需要 repository() | 构造函数传入 | 低 |
| ItemReader | 匿名类 | Lambda | 低 |
| ItemWriter | 匿名类 | Lambda | 低 |
| Listener | 接口实现 | 注解 | 中 |
| 配置类 | 工厂类 | 直接 Builder | 中 |

## ✅ 迁移检查清单

- [ ] 更新 JobBuilder 调用
- [ ] 更新 StepBuilder 调用
- [ ] 更新 ItemReader 实现
- [ ] 更新 ItemWriter 实现
- [ ] 更新 Listener 实现
- [ ] 更新配置类
- [ ] 运行测试验证

---

**下一章**：[新增特性详解](./04_新增特性详解.md)

**祝你升级顺利！** 🎉

