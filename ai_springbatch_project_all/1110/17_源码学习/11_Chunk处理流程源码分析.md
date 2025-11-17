# Chunk 处理流程源码分析

深入理解 Spring Batch 中 Chunk 处理的实现原理。

## 📚 学习目标

- ✅ 理解 Chunk 的概念和作用
- ✅ 掌握 ChunkOrientedTasklet 的实现
- ✅ 理解 ChunkProvider 的实现
- ✅ 理解 ChunkProcessor 的实现
- ✅ 掌握事务管理的实现

## 🏗️ Chunk 处理架构

### 接口层次

```
Tasklet
    ├─ ChunkOrientedTasklet
    └─ ...

ChunkProvider<T>
    ├─ SimpleChunkProvider<T>
    └─ ...

ChunkProcessor<T>
    ├─ SimpleChunkProcessor<T>
    └─ ...
```

## 🔑 关键类分析

### 1. ChunkOrientedTasklet

**源码位置**：`org.springframework.batch.core.step.tasklet.ChunkOrientedTasklet`

```java
public class ChunkOrientedTasklet<I, O> implements Tasklet {
    
    private ChunkProvider<I> chunkProvider;
    private ChunkProcessor<I> chunkProcessor;
    private static final Logger logger = 
        LoggerFactory.getLogger(ChunkOrientedTasklet.class);
    
    @Override
    public RepeatStatus execute(StepContribution contribution,
                               ChunkContext chunkContext) throws Exception {
        
        Chunk<I> inputs = chunkProvider.provide(contribution);
        
        if (inputs == null || inputs.isEmpty()) {
            return RepeatStatus.FINISHED;
        }
        
        chunkProcessor.process(contribution, inputs);
        
        return RepeatStatus.CONTINUABLE;
    }
    
    public void setChunkProvider(ChunkProvider<I> chunkProvider) {
        this.chunkProvider = chunkProvider;
    }
    
    public void setChunkProcessor(ChunkProcessor<I> chunkProcessor) {
        this.chunkProcessor = chunkProcessor;
    }
}
```

### 2. SimpleChunkProvider

**源码位置**：`org.springframework.batch.core.step.item.SimpleChunkProvider`

```java
public class SimpleChunkProvider<T> implements ChunkProvider<T> {
    
    private ItemReader<T> itemReader;
    private int chunkSize;
    
    @Override
    public Chunk<T> provide(StepContribution contribution) throws Exception {
        
        Chunk<T> inputs = new Chunk<>();
        
        // 读取 chunkSize 条数据
        for (int i = 0; i < chunkSize; i++) {
            T item = null;
            
            try {
                item = itemReader.read();
            } catch (Exception e) {
                // 处理读取异常
                logger.error("Error reading item", e);
                throw e;
            }
            
            if (item == null) {
                // 没有更多数据
                break;
            }
            
            inputs.add(item);
        }
        
        return inputs;
    }
    
    public void setItemReader(ItemReader<T> itemReader) {
        this.itemReader = itemReader;
    }
    
    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }
}
```

### 3. SimpleChunkProcessor

**源码位置**：`org.springframework.batch.core.step.item.SimpleChunkProcessor`

```java
public class SimpleChunkProcessor<I, O> implements ChunkProcessor<I> {
    
    private ItemProcessor<? super I, ? extends O> itemProcessor;
    private ItemWriter<? super O> itemWriter;
    private List<ItemProcessListener<? super I, ? super O>> 
        itemProcessListeners = new ArrayList<>();
    private List<ItemWriteListener<? super O>> 
        itemWriteListeners = new ArrayList<>();
    
    @Override
    public void process(StepContribution contribution, Chunk<I> inputs) 
            throws Exception {
        
        // 处理数据
        Chunk<O> outputs = new Chunk<>();
        
        for (I item : inputs) {
            O output = null;
            
            try {
                // 调用 ItemProcessor
                output = itemProcessor.process(item);
            } catch (Exception e) {
                // 处理异常
                logger.error("Error processing item", e);
                throw e;
            }
            
            if (output != null) {
                outputs.add(output);
            }
        }
        
        // 写入数据
        try {
            // 调用 ItemWriter
            itemWriter.write(outputs);
            
            // 更新统计信息
            contribution.incrementWriteCount(outputs.size());
            
        } catch (Exception e) {
            // 处理写入异常
            logger.error("Error writing items", e);
            throw e;
        }
    }
    
    public void setItemProcessor(
            ItemProcessor<? super I, ? extends O> itemProcessor) {
        this.itemProcessor = itemProcessor;
    }
    
    public void setItemWriter(ItemWriter<? super O> itemWriter) {
        this.itemWriter = itemWriter;
    }
}
```

### 4. Chunk 类

**源码位置**：`org.springframework.batch.item.Chunk`

```java
public class Chunk<T> extends ArrayList<T> {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 创建一个新的 Chunk
     */
    public Chunk() {
        super();
    }
    
    /**
     * 创建一个指定容量的 Chunk
     */
    public Chunk(int initialCapacity) {
        super(initialCapacity);
    }
    
    /**
     * 创建一个包含指定元素的 Chunk
     */
    public Chunk(Collection<? extends T> c) {
        super(c);
    }
}
```

### 5. StepContribution

**源码位置**：`org.springframework.batch.core.StepContribution`

```java
public class StepContribution {
    
    private int readCount = 0;
    private int writeCount = 0;
    private int filterCount = 0;
    private int readSkipCount = 0;
    private int writeSkipCount = 0;
    private int processSkipCount = 0;
    
    /**
     * 增加读取计数
     */
    public void incrementReadCount() {
        readCount++;
    }
    
    /**
     * 增加写入计数
     */
    public void incrementWriteCount(int count) {
        writeCount += count;
    }
    
    /**
     * 增加过滤计数
     */
    public void incrementFilterCount(int count) {
        filterCount += count;
    }
    
    /**
     * 增加读取跳过计数
     */
    public void incrementReadSkipCount() {
        readSkipCount++;
    }
    
    /**
     * 增加写入跳过计数
     */
    public void incrementWriteSkipCount() {
        writeSkipCount++;
    }
    
    /**
     * 增加处理跳过计数
     */
    public void incrementProcessSkipCount() {
        processSkipCount++;
    }
    
    // Getters
    public int getReadCount() { return readCount; }
    public int getWriteCount() { return writeCount; }
    public int getFilterCount() { return filterCount; }
    public int getReadSkipCount() { return readSkipCount; }
    public int getWriteSkipCount() { return writeSkipCount; }
    public int getProcessSkipCount() { return processSkipCount; }
}
```

## 💻 配置示例

### 1. 基本 Chunk 配置

```java
@Bean
public Step chunkStep(JobRepository jobRepository,
                     PlatformTransactionManager transactionManager) {
    
    return new StepBuilder("chunkStep", jobRepository)
            .<User, UserDTO>chunk(100, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .build();
}
```

### 2. 自定义 ChunkProvider

```java
@Bean
public ChunkProvider<User> customChunkProvider() {
    SimpleChunkProvider<User> provider = new SimpleChunkProvider<>();
    provider.setItemReader(itemReader());
    provider.setChunkSize(100);
    return provider;
}
```

### 3. 自定义 ChunkProcessor

```java
@Bean
public ChunkProcessor<User> customChunkProcessor() {
    SimpleChunkProcessor<User, UserDTO> processor = 
        new SimpleChunkProcessor<>();
    
    processor.setItemProcessor(itemProcessor());
    processor.setItemWriter(itemWriter());
    
    return processor;
}
```

### 4. 使用自定义 ChunkProvider 和 ChunkProcessor

```java
@Bean
public Step customChunkStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           ChunkProvider<User> chunkProvider,
                           ChunkProcessor<User> chunkProcessor) {
    
    ChunkOrientedTasklet<User, UserDTO> tasklet = 
        new ChunkOrientedTasklet<>();
    
    tasklet.setChunkProvider(chunkProvider);
    tasklet.setChunkProcessor(chunkProcessor);
    
    return new StepBuilder("customChunkStep", jobRepository)
            .tasklet(tasklet, transactionManager)
            .build();
}
```

## 🔄 Chunk 处理流程

### 完整的 Chunk 处理流程

```
ChunkOrientedTasklet.execute()
    ↓
ChunkProvider.provide()
    ↓
创建 Chunk
    ↓
for i = 0 to chunkSize:
    ↓
    ItemReader.read()
    ↓
    if item == null:
        break
    ↓
    Chunk.add(item)
    ↓
返回 Chunk
    ↓
ChunkProcessor.process()
    ↓
创建输出 Chunk
    ↓
for each item in inputs:
    ↓
    ItemProcessor.process(item)
    ↓
    if output != null:
        outputs.add(output)
    ↓
ItemWriter.write(outputs)
    ↓
更新 StepContribution
    ↓
返回 RepeatStatus.CONTINUABLE
    ↓
重复处理下一个 Chunk
```

### 事务处理流程

```
ChunkOrientedTasklet.execute()
    ↓
开始事务
    ↓
ChunkProvider.provide()
    ↓
读取数据
    ↓
ChunkProcessor.process()
    ↓
处理和写入数据
    ↓
提交事务
    ↓
如果异常：回滚事务
```

## 📊 Chunk 大小的影响

### 不同 Chunk 大小的对比

```
Chunk 大小 | 内存占用 | 事务大小 | 性能 | 恢复难度
10        | 低      | 小      | 低   | 容易
100       | 中      | 中      | 中   | 中等
1000      | 高      | 大      | 高   | 困难
```

## 🎯 最佳实践

### 1. 选择合适的 Chunk 大小

```java
@Bean
public Step optimizedChunkStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager) {
    
    // 根据数据量和内存选择合适的 Chunk 大小
    int chunkSize = 1000;  // 通常 100-1000
    
    return new StepBuilder("optimizedChunkStep", jobRepository)
            .<User, UserDTO>chunk(chunkSize, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .build();
}
```

### 2. 监控 Chunk 处理

```java
@Component
public class ChunkMonitoringListener implements ChunkListener {
    
    private static final Logger logger = 
        LoggerFactory.getLogger(ChunkMonitoringListener.class);
    
    @Override
    public void beforeChunk(ChunkContext context) {
        logger.info("Chunk started");
    }
    
    @Override
    public void afterChunk(ChunkContext context) {
        StepExecution stepExecution = context.getStepContext()
            .getStepExecution();
        
        logger.info("Chunk completed - Read: {}, Write: {}, Skip: {}",
            stepExecution.getReadCount(),
            stepExecution.getWriteCount(),
            stepExecution.getSkipCount());
    }
    
    @Override
    public void afterChunkError(ChunkContext context) {
        logger.error("Chunk error");
    }
}
```

### 3. 处理 Chunk 异常

```java
@Bean
public Step errorHandlingChunkStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager) {
    
    return new StepBuilder("errorHandlingChunkStep", jobRepository)
            .<User, UserDTO>chunk(100, transactionManager)
            .reader(itemReader())
            .processor(itemProcessor())
            .writer(itemWriter())
            .faultTolerant()
            .skip(Exception.class)
            .skipLimit(10)
            .listener(chunkMonitoringListener())
            .build();
}
```

## 🐛 常见问题

### Q1: Chunk 大小应该设置多少？

**A**: 通常 100-1000，根据数据量和内存调整。

### Q2: 如何处理 Chunk 处理失败？

**A**: 使用 faultTolerant() 和 skip() 配置。

### Q3: Chunk 处理中的事务如何管理？

**A**: 每个 Chunk 是一个事务单位，失败时回滚。

## 📚 推荐阅读

- [Spring Batch Chunk 文档](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html)

---

**下一章**：[分片处理源码分析](./12_分片处理源码分析.md)

**祝你学习愉快！** 🎉

