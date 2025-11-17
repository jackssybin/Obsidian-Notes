# ItemWriter 源码分析

深入理解 Spring Batch 中 ItemWriter 的实现原理。

## 📚 学习目标

- ✅ 理解 ItemWriter 的接口设计
- ✅ 掌握各种 ItemWriter 的实现
- ✅ 理解数据写入的流程
- ✅ 掌握批量写入的实现
- ✅ 掌握事务管理的实现

## 🏗️ ItemWriter 架构

### 接口层次

```
ItemWriter<T>
    ├─ ItemStreamWriter<T>
    │   ├─ FlatFileItemWriter<T>
    │   ├─ StaxEventItemWriter<T>
    │   ├─ JdbcBatchItemWriter<T>
    │   └─ HibernateItemWriter<T>
    │
    └─ 其他实现
        ├─ CompositeItemWriter<T>
        ├─ ClassifierCompositeItemWriter<T>
        └─ ...
```

## 🔑 关键类分析

### 1. ItemWriter 接口

**源码位置**：`org.springframework.batch.item.ItemWriter`

```java
public interface ItemWriter<T> {
    
    /**
     * 写入一批数据
     */
    void write(Chunk<? extends T> chunk) throws Exception;
}
```

### 2. ItemStreamWriter 接口

**源码位置**：`org.springframework.batch.item.ItemStreamWriter`

```java
public interface ItemStreamWriter<T> extends ItemWriter<T>, ItemStream {
    
    // 继承 ItemWriter 的 write() 方法
    // 继承 ItemStream 的 open/update/close 方法
}
```

### 3. JdbcBatchItemWriter

**源码位置**：`org.springframework.batch.item.database.JdbcBatchItemWriter`

```java
public class JdbcBatchItemWriter<T> implements ItemWriter<T>, InitializingBean {
    
    private DataSource dataSource;
    private String sql;
    private ItemPreparedStatementSetter<T> itemPreparedStatementSetter;
    private boolean assertUpdates = true;
    
    @Override
    public void write(Chunk<? extends T> chunk) throws Exception {
        if (chunk.isEmpty()) {
            return;
        }
        
        // 获取连接
        Connection con = DataSourceUtils.getConnection(dataSource);
        
        try {
            // 创建 PreparedStatement
            PreparedStatement stmt = con.prepareStatement(sql);
            
            try {
                // 对每条数据设置参数
                int itemCount = 0;
                for (T item : chunk) {
                    itemPreparedStatementSetter.setValues(stmt, item);
                    stmt.addBatch();
                    itemCount++;
                }
                
                // 执行批量更新
                int[] updateCounts = stmt.executeBatch();
                
                // 验证更新数量
                if (assertUpdates) {
                    for (int updateCount : updateCounts) {
                        if (updateCount == 0) {
                            throw new EmptyResultDataAccessException(
                                "Item not updated", 1);
                        }
                    }
                }
            } finally {
                stmt.close();
            }
        } finally {
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }
    
    public void setSql(String sql) {
        this.sql = sql;
    }
    
    public void setItemPreparedStatementSetter(
            ItemPreparedStatementSetter<T> itemPreparedStatementSetter) {
        this.itemPreparedStatementSetter = itemPreparedStatementSetter;
    }
}
```

### 4. FlatFileItemWriter

**源码位置**：`org.springframework.batch.item.file.FlatFileItemWriter`

```java
public class FlatFileItemWriter<T> extends AbstractItemStreamItemWriter<T> {
    
    private Resource resource;
    private LineAggregator<T> lineAggregator;
    private BufferedWriter writer;
    private String lineSeparator = System.getProperty("line.separator");
    private boolean shouldDeleteIfExists = true;
    private boolean shouldDeleteIfEmpty = false;
    private boolean append = false;
    
    @Override
    public void open(ExecutionContext executionContext) 
            throws ItemStreamException {
        try {
            // 创建文件
            File file = resource.getFile();
            
            if (shouldDeleteIfExists && file.exists()) {
                file.delete();
            }
            
            // 创建 BufferedWriter
            FileOutputStream fos = new FileOutputStream(file, append);
            OutputStreamWriter osw = new OutputStreamWriter(fos);
            writer = new BufferedWriter(osw);
            
        } catch (IOException e) {
            throw new ItemStreamException("Failed to open file", e);
        }
    }
    
    @Override
    public void write(Chunk<? extends T> chunk) throws Exception {
        if (chunk.isEmpty()) {
            return;
        }
        
        // 对每条数据进行聚合和写入
        for (T item : chunk) {
            String line = lineAggregator.aggregate(item);
            writer.write(line);
            writer.write(lineSeparator);
        }
        
        writer.flush();
    }
    
    @Override
    public void close() throws ItemStreamException {
        try {
            if (writer != null) {
                writer.close();
            }
        } catch (IOException e) {
            throw new ItemStreamException("Failed to close writer", e);
        }
    }
    
    public void setResource(Resource resource) {
        this.resource = resource;
    }
    
    public void setLineAggregator(LineAggregator<T> lineAggregator) {
        this.lineAggregator = lineAggregator;
    }
}
```

### 5. HibernateItemWriter

**源码位置**：`org.springframework.batch.item.database.HibernateItemWriter`

```java
public class HibernateItemWriter<T> implements ItemWriter<T>, InitializingBean {
    
    private SessionFactory sessionFactory;
    private boolean clearSession = true;
    
    @Override
    public void write(Chunk<? extends T> chunk) throws Exception {
        if (chunk.isEmpty()) {
            return;
        }
        
        // 获取 Session
        Session session = SessionFactoryUtils.getSession(
            sessionFactory, true);
        
        try {
            // 对每条数据进行保存或更新
            for (T item : chunk) {
                session.saveOrUpdate(item);
            }
            
            // 刷新 Session
            session.flush();
            
        } finally {
            if (clearSession) {
                session.clear();
            }
            
            SessionFactoryUtils.releaseSession(session, sessionFactory);
        }
    }
    
    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
}
```

## 💻 配置示例

### 1. JdbcBatchItemWriter 配置

```java
@Bean
public JdbcBatchItemWriter<User> jdbcWriter(DataSource dataSource) {
    JdbcBatchItemWriter<User> writer = new JdbcBatchItemWriter<>();
    
    writer.setDataSource(dataSource);
    writer.setSql("INSERT INTO users (id, name, email) VALUES (?, ?, ?)");
    
    writer.setItemPreparedStatementSetter((stmt, user) -> {
        stmt.setLong(1, user.getId());
        stmt.setString(2, user.getName());
        stmt.setString(3, user.getEmail());
    });
    
    return writer;
}
```

### 2. FlatFileItemWriter 配置

```java
@Bean
public FlatFileItemWriter<User> flatFileWriter() {
    FlatFileItemWriter<User> writer = new FlatFileItemWriter<>();
    
    writer.setResource(new FileSystemResource("output/users.csv"));
    
    // 配置 LineAggregator
    DelimitedLineAggregator<User> lineAggregator = 
        new DelimitedLineAggregator<>();
    
    lineAggregator.setDelimiter(",");
    
    FieldExtractor<User> fieldExtractor = new BeanWrapperFieldExtractor<>();
    fieldExtractor.setNames(new String[] {"id", "name", "email"});
    
    lineAggregator.setFieldExtractor(fieldExtractor);
    
    writer.setLineAggregator(lineAggregator);
    
    return writer;
}
```

### 3. HibernateItemWriter 配置

```java
@Bean
public HibernateItemWriter<User> hibernateWriter(SessionFactory sessionFactory) {
    HibernateItemWriter<User> writer = new HibernateItemWriter<>();
    writer.setSessionFactory(sessionFactory);
    return writer;
}
```

### 4. CompositeItemWriter 配置

```java
@Bean
public CompositeItemWriter<User> compositeWriter() {
    CompositeItemWriter<User> writer = new CompositeItemWriter<>();
    
    List<ItemWriter<? super User>> delegates = new ArrayList<>();
    delegates.add(jdbcWriter());
    delegates.add(flatFileWriter());
    
    writer.setDelegates(delegates);
    
    return writer;
}
```

## 🔄 数据写入流程

### 批量写入流程

```
ChunkOrientedTasklet.execute()
    ↓
ChunkProcessor.process()
    ↓
处理所有数据
    ↓
收集处理后的数据到 Chunk
    ↓
ItemWriter.write(chunk)
    ↓
获取数据库连接
    ↓
创建 PreparedStatement
    ↓
对每条数据设置参数
    ↓
addBatch()
    ↓
executeBatch()
    ↓
提交事务
    ↓
释放连接
```

### 文件写入流程

```
open()
    ↓
创建文件
    ↓
创建 BufferedWriter
    ↓
write(chunk)
    ↓
对每条数据进行聚合
    ↓
写入一行
    ↓
flush()
    ↓
重复 write() 直到所有数据写完
    ↓
close()
    ↓
关闭 BufferedWriter
```

## 📊 写入器对比

### 不同 ItemWriter 的特点

```
写入器类型              | 目标 | 特点
JdbcBatchItemWriter     | 数据库 | 批量写入，性能高
FlatFileItemWriter      | 文件 | 支持多种格式
HibernateItemWriter     | 数据库 | ORM 框架集成
CompositeItemWriter     | 多个 | 同时写入多个目标
ClassifierCompositeItemWriter | 条件 | 根据条件选择
```

## 🎯 最佳实践

### 1. 使用批量写入

```java
@Bean
public JdbcBatchItemWriter<User> batchWriter(DataSource dataSource) {
    JdbcBatchItemWriter<User> writer = new JdbcBatchItemWriter<>();
    writer.setDataSource(dataSource);
    writer.setSql("INSERT INTO users VALUES (?, ?, ?)");
    writer.setItemPreparedStatementSetter((stmt, user) -> {
        stmt.setLong(1, user.getId());
        stmt.setString(2, user.getName());
        stmt.setString(3, user.getEmail());
    });
    return writer;
}
```

### 2. 设置合适的 Chunk 大小

```java
@Bean
public Step writeStep(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager) {
    return new StepBuilder("writeStep", jobRepository)
            .<User, User>chunk(1000, transactionManager)  // 每批 1000 条
            .reader(itemReader())
            .writer(itemWriter())
            .build();
}
```

### 3. 处理写入异常

```java
@Bean
public Step writeStepWithErrorHandling(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager) {
    return new StepBuilder("writeStep", jobRepository)
            .<User, User>chunk(1000, transactionManager)
            .reader(itemReader())
            .writer(itemWriter())
            .faultTolerant()
            .skip(SQLException.class)
            .skipLimit(10)
            .build();
}
```

## 🐛 常见问题

### Q1: 如何实现自定义 ItemWriter？

**A**: 实现 ItemWriter 接口，重写 write() 方法。

### Q2: 如何保证写入的原子性？

**A**: 使用事务管理，配置合适的隔离级别。

### Q3: 如何处理写入失败？

**A**: 使用 Step 的 faultTolerant() 和 skip() 配置。

## 📚 推荐阅读

- [Spring Batch ItemWriter 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)

---

**下一章**：[Listener 回调机制](./08_Listener回调机制.md)

**祝你学习愉快！** 🎉

