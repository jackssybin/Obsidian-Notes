# Reader、Writer 和 Processor

这个项目演示了 Spring Batch 中最重要的三个组件：ItemReader、ItemProcessor 和 ItemWriter。

## 学习目标

- ✅ 理解 ItemReader 的作用和实现
- ✅ 理解 ItemProcessor 的作用和实现
- ✅ 理解 ItemWriter 的作用和实现
- ✅ 学会使用 Chunk 处理模式
- ✅ 学会处理各种数据源

## 核心概念

### 1. Chunk 处理模式

```
Chunk = 一次处理的数据量

例如：chunk size = 100

第一个 Chunk：
  读取 1-100 条 → 处理 1-100 条 → 写入 1-100 条 → 提交事务

第二个 Chunk：
  读取 101-200 条 → 处理 101-200 条 → 写入 101-200 条 → 提交事务

...

最后一个 Chunk：
  读取剩余数据 → 处理 → 写入 → 提交事务
```

### 2. ItemReader（数据读取器）

**职责**：从数据源读取数据

**常见实现**：
- `JdbcCursorItemReader` - 从数据库读取
- `FlatFileItemReader` - 从文件读取
- `StaxEventItemReader` - 从 XML 读取
- `JsonItemReader` - 从 JSON 读取
- `ListItemReader` - 从 List 读取

**接口**：
```java
public interface ItemReader<T> {
    T read() throws Exception;
}
```

### 3. ItemProcessor（数据处理器）

**职责**：处理从 ItemReader 读取的数据

**特点**：
- 可选组件（可以没有）
- 可以进行数据转换、验证、过滤等操作
- 返回 null 表示跳过该记录

**接口**：
```java
public interface ItemProcessor<I, O> {
    O process(I item) throws Exception;
}
```

### 4. ItemWriter（数据写入器）

**职责**：将处理后的数据写入目标

**常见实现**：
- `JdbcBatchItemWriter` - 写入数据库
- `FlatFileItemWriter` - 写入文件
- `StaxEventItemWriter` - 写入 XML
- `JsonFileItemWriter` - 写入 JSON

**接口**：
```java
public interface ItemWriter<T> {
    void write(List<? extends T> items) throws Exception;
}
```

## 项目结构

```
src/main/java/com/example/batch/
├── ReaderWriterProcessorApplication.java
├── config/
│   ├── ListReaderWriterConfiguration.java      # List 数据源
│   ├── FileReaderWriterConfiguration.java      # 文件数据源
│   └── DatabaseReaderWriterConfiguration.java  # 数据库数据源
├── model/
│   ├── User.java                               # 用户模型
│   └── UserDto.java                            # 用户 DTO
├── processor/
│   └── UserProcessor.java                      # 用户处理器
└── controller/
    └── JobController.java
```

## 代码示例

### 1. 使用 List 作为数据源

```java
@Bean
public ItemReader<User> listItemReader() {
    List<User> users = Arrays.asList(
        new User(1L, "张三", "zhangsan@example.com"),
        new User(2L, "李四", "lisi@example.com"),
        new User(3L, "王五", "wangwu@example.com")
    );
    return new ListItemReader<>(users);
}

@Bean
public ItemWriter<User> listItemWriter() {
    return items -> {
        for (User user : items) {
            System.out.println("写入用户: " + user);
        }
    };
}

@Bean
public Step listStep(JobRepository jobRepository,
                     PlatformTransactionManager transactionManager,
                     ItemReader<User> listItemReader,
                     ItemWriter<User> listItemWriter) {
    return new StepBuilder("listStep", jobRepository)
            .<User, User>chunk(10, transactionManager)
            .reader(listItemReader)
            .writer(listItemWriter)
            .build();
}
```

### 2. 使用 ItemProcessor 处理数据

```java
@Component
public class UserProcessor implements ItemProcessor<User, UserDto> {
    
    @Override
    public UserDto process(User user) throws Exception {
        // 数据转换
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName().toUpperCase());
        dto.setEmail(user.getEmail().toLowerCase());
        
        // 数据验证
        if (user.getId() == null || user.getId() <= 0) {
            throw new IllegalArgumentException("用户 ID 无效");
        }
        
        // 数据过滤（返回 null 表示跳过）
        if (user.getName().contains("测试")) {
            return null;
        }
        
        return dto;
    }
}

@Bean
public Step processorStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          ItemReader<User> reader,
                          ItemProcessor<User, UserDto> processor,
                          ItemWriter<UserDto> writer) {
    return new StepBuilder("processorStep", jobRepository)
            .<User, UserDto>chunk(10, transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
}
```

### 3. 从数据库读取

```java
@Bean
public ItemReader<User> databaseItemReader(DataSource dataSource) {
    return new JdbcCursorItemReaderBuilder<User>()
            .name("databaseItemReader")
            .dataSource(dataSource)
            .sql("SELECT id, name, email FROM users")
            .rowMapper((rs, rowNum) -> new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email")
            ))
            .build();
}

@Bean
public ItemWriter<User> databaseItemWriter(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<User>()
            .dataSource(dataSource)
            .sql("INSERT INTO users_backup (id, name, email) VALUES (?, ?, ?)")
            .itemPreparedStatementSetter((user, ps) -> {
                ps.setLong(1, user.getId());
                ps.setString(2, user.getName());
                ps.setString(3, user.getEmail());
            })
            .build();
}
```

### 4. 从文件读取

```java
@Bean
public ItemReader<User> fileItemReader() throws Exception {
    return new FlatFileItemReaderBuilder<User>()
            .name("fileItemReader")
            .resource(new ClassPathResource("users.csv"))
            .delimited()
            .names("id", "name", "email")
            .fieldSetMapper(fieldSet -> new User(
                fieldSet.readLong("id"),
                fieldSet.readString("name"),
                fieldSet.readString("email")
            ))
            .build();
}

@Bean
public ItemWriter<User> fileItemWriter() throws Exception {
    return new FlatFileItemWriterBuilder<User>()
            .name("fileItemWriter")
            .resource(new FileSystemResource("output/users.csv"))
            .delimited()
            .names("id", "name", "email")
            .headerCallback(writer -> writer.write("id,name,email"))
            .build();
}
```

## Chunk 处理流程详解

### 完整的 Chunk 处理流程

```
1. 开启事务
2. 创建 List<Item> 用于存储读取的数据
3. 循环读取数据
   ├─ ItemReader.read() 返回一条数据
   ├─ 添加到 List 中
   ├─ 重复直到 List 大小 = chunk size 或 ItemReader 返回 null
4. 处理数据
   ├─ 对 List 中的每条数据调用 ItemProcessor.process()
   ├─ 如果返回 null，跳过该记录
   ├─ 否则添加到输出 List 中
5. 写入数据
   ├─ ItemWriter.write(outputList)
6. 提交事务
7. 重复直到 ItemReader 返回 null
```

### 事务边界

```
┌─────────────────────────────────────────┐
│ 事务开始                                 │
├─────────────────────────────────────────┤
│ 读取 100 条记录                          │
│ 处理 100 条记录                          │
│ 写入 100 条记录                          │
├─────────────────────────────────────────┤
│ 事务提交                                 │
└─────────────────────────────────────────┘
```

## 常见数据源配置

| 数据源 | Reader | Writer | 说明 |
|--------|--------|--------|------|
| List | ListItemReader | 自定义 | 内存数据 |
| 数据库 | JdbcCursorItemReader | JdbcBatchItemWriter | 数据库表 |
| CSV 文件 | FlatFileItemReader | FlatFileItemWriter | 文本文件 |
| XML | StaxEventItemReader | StaxEventItemWriter | XML 文件 |
| JSON | JsonItemReader | JsonFileItemWriter | JSON 文件 |

## 运行项目

### 1. 编译项目

```bash
cd 04_Reader_Writer_Processor
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动不同的 Job

```bash
# List 数据源
curl http://localhost:8080/api/job/run?jobName=listJob

# 文件数据源
curl http://localhost:8080/api/job/run?jobName=fileJob

# 数据库数据源
curl http://localhost:8080/api/job/run?jobName=databaseJob

# 带 Processor 的 Job
curl http://localhost:8080/api/job/run?jobName=processorJob
```

## 关键概念总结

### Reader vs Writer

| 概念 | 职责 | 方向 |
|------|------|------|
| Reader | 读取数据 | 数据源 → 应用 |
| Writer | 写入数据 | 应用 → 数据目标 |

### Processor 的三种用法

1. **数据转换**：将一种类型转换为另一种类型
   ```java
   public UserDto process(User user) {
       return new UserDto(user);
   }
   ```

2. **数据验证**：验证数据的有效性
   ```java
   public User process(User user) {
       if (user.getId() <= 0) {
           throw new IllegalArgumentException("ID 无效");
       }
       return user;
   }
   ```

3. **数据过滤**：返回 null 跳过记录
   ```java
   public User process(User user) {
       if (user.getName().contains("测试")) {
           return null;
       }
       return user;
   }
   ```

## 常见问题

### 1. ItemReader 返回 null 后仍然继续读取

**原因**：ItemReader 的实现不正确

**解决**：确保 ItemReader 在没有更多数据时返回 null

### 2. ItemProcessor 返回 null 导致数据丢失

**原因**：这是正常行为，用于过滤数据

**解决**：如果不想过滤，不要返回 null

### 3. ItemWriter 没有被调用

**原因**：ItemReader 返回 null 或没有数据

**解决**：检查 ItemReader 是否正确读取数据

## 下一步

完成 Reader/Writer/Processor 后，建议：

1. 尝试不同的数据源
2. 实现自定义的 Processor
3. 学习错误处理和重试机制
4. 进入第五阶段：实战场景

## 参考资源

- [Spring Batch ItemReader](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)
- [Spring Batch ItemWriter](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)
- [Spring Batch ItemProcessor](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)

