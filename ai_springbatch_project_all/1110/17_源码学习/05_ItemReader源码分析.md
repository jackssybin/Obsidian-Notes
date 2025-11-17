# ItemReader 源码分析

深入理解 Spring Batch 中 ItemReader 的实现原理。

## 📚 学习目标

- ✅ 理解 ItemReader 的接口设计
- ✅ 掌握各种 ItemReader 的实现
- ✅ 理解数据读取的流程
- ✅ 掌握分页读取的实现
- ✅ 掌握游标读取的实现

## 🏗️ ItemReader 架构

### 接口层次

```
ItemReader<T>
    ├─ ItemStreamReader<T>
    │   ├─ FlatFileItemReader<T>
    │   ├─ StaxEventItemReader<T>
    │   ├─ JdbcCursorItemReader<T>
    │   └─ JdbcPagingItemReader<T>
    │
    └─ 其他实现
        ├─ ListItemReader<T>
        ├─ IteratorItemReader<T>
        └─ ...
```

## 🔑 关键类分析

### 1. ItemReader 接口

**源码位置**：`org.springframework.batch.item.ItemReader`

```java
public interface ItemReader<T> {
    
    /**
     * 读取一条数据
     * 如果没有更多数据，返回 null
     */
    T read() throws Exception;
}
```

### 2. ItemStreamReader 接口

**源码位置**：`org.springframework.batch.item.ItemStreamReader`

```java
public interface ItemStreamReader<T> extends ItemReader<T>, ItemStream {
    
    // 继承 ItemReader 的 read() 方法
    // 继承 ItemStream 的 open/update/close 方法
}
```

### 3. ItemStream 接口

**源码位置**：`org.springframework.batch.item.ItemStream`

```java
public interface ItemStream {
    
    /**
     * 打开资源
     */
    void open(ExecutionContext executionContext) throws ItemStreamException;
    
    /**
     * 更新执行上下文
     */
    void update(ExecutionContext executionContext) throws ItemStreamException;
    
    /**
     * 关闭资源
     */
    void close() throws ItemStreamException;
}
```

### 4. JdbcCursorItemReader

**源码位置**：`org.springframework.batch.item.database.JdbcCursorItemReader`

```java
public class JdbcCursorItemReader<T> extends AbstractItemCountingItemStreamItemReader<T> {
    
    private DataSource dataSource;
    private String sql;
    private RowMapper<T> rowMapper;
    private int fetchSize = Integer.MIN_VALUE;
    private boolean useSharedExtendedConnection = false;
    private ResultSet rs;
    private PreparedStatement stmt;
    private Connection con;
    
    @Override
    protected T doRead() throws Exception {
        if (rs == null) {
            // 初始化 ResultSet
            con = DataSourceUtils.getConnection(dataSource);
            stmt = con.prepareStatement(sql, 
                ResultSet.TYPE_FORWARD_ONLY, 
                ResultSet.CONCUR_READ_ONLY);
            
            if (fetchSize != Integer.MIN_VALUE) {
                stmt.setFetchSize(fetchSize);
            }
            
            rs = stmt.executeQuery();
        }
        
        // 读取一行数据
        if (rs.next()) {
            return rowMapper.mapRow(rs, getRecordCount());
        }
        
        return null;
    }
    
    @Override
    public void close() throws ItemStreamException {
        // 关闭资源
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                throw new ItemStreamException("Failed to close ResultSet", e);
            }
        }
        
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                throw new ItemStreamException("Failed to close Statement", e);
            }
        }
        
        if (con != null) {
            try {
                DataSourceUtils.releaseConnection(con, dataSource);
            } catch (Exception e) {
                throw new ItemStreamException("Failed to close Connection", e);
            }
        }
    }
}
```

### 5. JdbcPagingItemReader

**源码位置**：`org.springframework.batch.item.database.JdbcPagingItemReader`

```java
public class JdbcPagingItemReader<T> extends AbstractPagingItemReader<T> {
    
    private DataSource dataSource;
    private PagingQueryProvider queryProvider;
    private RowMapper<T> rowMapper;
    private int pageSize = 10;
    private Map<String, Object> parameterValues = new HashMap<>();
    
    @Override
    protected void doReadPage() {
        // 构建分页查询
        String query = queryProvider.generateFirstPageQuery(pageSize);
        
        // 执行查询
        List<T> query = getJdbcOperations().query(
            query,
            parameterValues,
            new RowMapperResultSetExtractor<>(rowMapper, pageSize)
        );
        
        // 保存结果
        results = query;
    }
    
    @Override
    protected void doJumpToPage(int itemIndex) {
        // 计算页码
        int page = itemIndex / pageSize;
        
        // 构建分页查询
        String query = queryProvider.generateJumpToItemQuery(itemIndex, pageSize);
        
        // 执行查询
        List<T> results = getJdbcOperations().query(
            query,
            parameterValues,
            new RowMapperResultSetExtractor<>(rowMapper, pageSize)
        );
        
        this.results = results;
    }
}
```

### 6. FlatFileItemReader

**源码位置**：`org.springframework.batch.item.file.FlatFileItemReader`

```java
public class FlatFileItemReader<T> extends AbstractItemCountingItemStreamItemReader<T> {
    
    private Resource resource;
    private LineMapper<T> lineMapper;
    private BufferedReader reader;
    private String[] comments = new String[] { "#" };
    private boolean skippedLinesCallback = false;
    private int linesToSkip = 0;
    private RecordSeparatorPolicy recordSeparatorPolicy = 
        new DefaultRecordSeparatorPolicy();
    
    @Override
    protected T doRead() throws Exception {
        if (reader == null) {
            // 打开文件
            reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream())
            );
            
            // 跳过指定行数
            for (int i = 0; i < linesToSkip; i++) {
                reader.readLine();
            }
        }
        
        // 读取一行
        String line = reader.readLine();
        
        if (line == null) {
            return null;
        }
        
        // 检查是否是注释行
        if (isComment(line)) {
            return doRead();
        }
        
        // 使用 LineMapper 映射数据
        return lineMapper.mapLine(line, getRecordCount());
    }
    
    private boolean isComment(String line) {
        for (String comment : comments) {
            if (line.startsWith(comment)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void close() throws ItemStreamException {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException e) {
                throw new ItemStreamException("Failed to close reader", e);
            }
        }
    }
}
```

## 💻 配置示例

### 1. JdbcCursorItemReader 配置

```java
@Bean
public JdbcCursorItemReader<User> cursorItemReader(DataSource dataSource) {
    JdbcCursorItemReader<User> reader = new JdbcCursorItemReader<>();
    
    reader.setDataSource(dataSource);
    reader.setSql("SELECT id, name, email FROM users");
    reader.setRowMapper((rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        return user;
    });
    
    // 设置 Fetch Size
    reader.setFetchSize(100);
    
    return reader;
}
```

### 2. JdbcPagingItemReader 配置

```java
@Bean
public JdbcPagingItemReader<User> pagingItemReader(DataSource dataSource) {
    JdbcPagingItemReader<User> reader = new JdbcPagingItemReader<>();
    
    reader.setDataSource(dataSource);
    reader.setPageSize(100);
    
    // 配置分页查询提供者
    MySqlPagingQueryProvider queryProvider = new MySqlPagingQueryProvider();
    queryProvider.setSelectClause("SELECT id, name, email");
    queryProvider.setFromClause("FROM users");
    queryProvider.setWhereClause("WHERE status = :status");
    queryProvider.setSortKeys(Collections.singletonMap("id", Order.ASCENDING));
    
    reader.setQueryProvider(queryProvider);
    
    // 设置参数
    Map<String, Object> parameterValues = new HashMap<>();
    parameterValues.put("status", "ACTIVE");
    reader.setParameterValues(parameterValues);
    
    // 设置 RowMapper
    reader.setRowMapper((rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        return user;
    });
    
    return reader;
}
```

### 3. FlatFileItemReader 配置

```java
@Bean
public FlatFileItemReader<User> flatFileItemReader() {
    FlatFileItemReader<User> reader = new FlatFileItemReader<>();
    
    reader.setResource(new ClassPathResource("users.csv"));
    reader.setLinesToSkip(1);  // 跳过标题行
    
    // 配置 LineMapper
    DefaultLineMapper<User> lineMapper = new DefaultLineMapper<>();
    
    // 配置 FieldSetMapper
    lineMapper.setLineTokenizer(new DelimitedLineTokenizer() {
        {
            setNames("id", "name", "email");
        }
    });
    
    lineMapper.setFieldSetMapper(fieldSet -> {
        User user = new User();
        user.setId(fieldSet.readLong("id"));
        user.setName(fieldSet.readString("name"));
        user.setEmail(fieldSet.readString("email"));
        return user;
    });
    
    reader.setLineMapper(lineMapper);
    
    return reader;
}
```

## 🔄 数据读取流程

### 游标读取流程

```
open()
    ↓
创建 Connection
    ↓
创建 PreparedStatement
    ↓
执行查询，获得 ResultSet
    ↓
read()
    ↓
ResultSet.next()
    ↓
RowMapper.mapRow()
    ↓
返回数据对象
    ↓
重复 read() 直到 ResultSet 为空
    ↓
close()
    ↓
关闭 ResultSet、Statement、Connection
```

### 分页读取流程

```
open()
    ↓
初始化参数
    ↓
doReadPage()
    ↓
构建分页查询
    ↓
执行查询
    ↓
保存结果到内存
    ↓
read()
    ↓
从内存返回数据
    ↓
内存数据用完
    ↓
doReadPage()
    ↓
构建下一页查询
    ↓
重复直到没有更多数据
    ↓
close()
```

## 📊 性能对比

### 游标读取 vs 分页读取

```
特性          | 游标读取 | 分页读取
内存占用      | 低      | 中等
数据库连接    | 长连接  | 短连接
适用场景      | 大数据  | 中等数据
并发处理      | 困难    | 容易
事务管理      | 复杂    | 简单
```

## 🎯 最佳实践

### 1. 选择合适的 ItemReader

```java
// 大数据量（>100万）：使用游标读取
JdbcCursorItemReader<T> reader = new JdbcCursorItemReader<>();

// 中等数据量（10万-100万）：使用分页读取
JdbcPagingItemReader<T> reader = new JdbcPagingItemReader<>();

// 小数据量（<10万）：使用列表读取
ListItemReader<T> reader = new ListItemReader<>(data);
```

### 2. 设置合适的 Fetch Size

```java
// 对于游标读取，设置合适的 Fetch Size
reader.setFetchSize(1000);  // 每次从数据库获取 1000 行

// 对于分页读取，设置合适的页大小
reader.setPageSize(1000);   // 每页 1000 条记录
```

### 3. 处理异常

```java
@Bean
public Step readStep(JobRepository jobRepository,
                     PlatformTransactionManager transactionManager) {
    return new StepBuilder("readStep", jobRepository)
            .<User, User>chunk(100, transactionManager)
            .reader(itemReader())
            .writer(itemWriter())
            .faultTolerant()
            .skip(SQLException.class)
            .skipLimit(10)
            .build();
}
```

## 🐛 常见问题

### Q1: 游标读取时连接超时怎么办？

**A**: 增加数据库连接超时时间或使用分页读取。

### Q2: 分页读取时如何保证数据一致性？

**A**: 使用排序字段和偏移量，确保分页查询的一致性。

### Q3: 如何处理大文件读取？

**A**: 使用 FlatFileItemReader 并设置合适的 Chunk 大小。

## 📚 推荐阅读

- [Spring Batch ItemReader 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)
- [JDBC 游标和分页查询](https://docs.oracle.com/javase/tutorial/jdbc/basics/retrieving.html)

---

**下一章**：[ItemProcessor 源码分析](./06_ItemProcessor源码分析.md)

**祝你学习愉快！** 🎉

