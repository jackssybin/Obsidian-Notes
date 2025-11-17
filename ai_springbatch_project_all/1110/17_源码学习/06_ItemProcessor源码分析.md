# ItemProcessor 源码分析

深入理解 Spring Batch 中 ItemProcessor 的实现原理。

## 📚 学习目标

- ✅ 理解 ItemProcessor 的接口设计
- ✅ 掌握各种 ItemProcessor 的实现
- ✅ 理解数据处理的流程
- ✅ 掌握组合 Processor 的实现
- ✅ 掌握过滤机制的实现

## 🏗️ ItemProcessor 架构

### 接口层次

```
ItemProcessor<I, O>
    ├─ CompositeItemProcessor<I, O>
    ├─ ValidatingItemProcessor<T>
    ├─ ItemProcessorAdapter<I, O>
    └─ 自定义实现
        ├─ PassThroughItemProcessor<T>
        └─ ...
```

## 🔑 关键类分析

### 1. ItemProcessor 接口

**源码位置**：`org.springframework.batch.item.ItemProcessor`

```java
@FunctionalInterface
public interface ItemProcessor<I, O> {

    /**
     * 处理一条数据
     *
     * @param item 输入数据
     * @return 处理后的数据，如果返回 null 则表示过滤该数据
     * @throws Exception 处理异常
     */
    @Nullable
    O process(@NonNull I item) throws Exception;
}
```

**关键特性**：
- ✅ 函数式接口，可以使用 Lambda 表达式
- ✅ 输入类型 I 和输出类型 O 可以不同
- ✅ 返回 null 表示过滤该数据
- ✅ 可以抛出异常，由错误处理机制处理

### 2. CompositeItemProcessor

**源码位置**：`org.springframework.batch.item.support.CompositeItemProcessor`

```java
public class CompositeItemProcessor<I, O> implements ItemProcessor<I, O>, InitializingBean {

    private List<? extends ItemProcessor<?, ?>> delegates;

    /**
     * 设置委托的 Processor 列表
     */
    public void setDelegates(List<? extends ItemProcessor<?, ?>> delegates) {
        this.delegates = delegates;
    }

    @Override
    public O process(I item) throws Exception {
        Object result = item;

        // 依次调用每个 Processor
        for (ItemProcessor<?, ?> delegate : delegates) {
            if (result == null) {
                // 如果某个 Processor 返回 null，则停止处理
                return null;
            }

            // 类型转换并处理
            result = processItem(delegate, result);
        }

        return (O) result;
    }

    @SuppressWarnings("unchecked")
    private <T> Object processItem(ItemProcessor<T, ?> processor, Object item)
            throws Exception {
        return processor.process((T) item);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(delegates, "The 'delegates' may not be null");
        Assert.notEmpty(delegates, "The 'delegates' may not be empty");
    }
}
```

**使用示例**：

```java
@Bean
public ItemProcessor<InputData, OutputData> compositeProcessor() {
    CompositeItemProcessor<InputData, OutputData> processor =
            new CompositeItemProcessor<>();

    List<ItemProcessor<?, ?>> delegates = Arrays.asList(
            validationProcessor(),      // 第一步：验证
            transformationProcessor(),  // 第二步：转换
            enrichmentProcessor()       // 第三步：增强
    );

    processor.setDelegates(delegates);
    return processor;
}
```

### 3. ValidatingItemProcessor

**源码位置**：`org.springframework.batch.item.validator.ValidatingItemProcessor`

```java
public class ValidatingItemProcessor<T> implements ItemProcessor<T, T>, InitializingBean {

    private Validator<T> validator;
    private boolean filter = false;

    /**
     * 设置验证器
     */
    public void setValidator(Validator<T> validator) {
        this.validator = validator;
    }

    /**
     * 设置是否过滤无效数据
     * true: 返回 null 过滤
     * false: 抛出异常
     */
    public void setFilter(boolean filter) {
        this.filter = filter;
    }

    @Override
    public T process(T item) throws Exception {
        try {
            // 验证数据
            validator.validate(item);
            return item;
        } catch (ValidationException e) {
            if (filter) {
                // 过滤模式：返回 null
                return null;
            } else {
                // 异常模式：抛出异常
                throw e;
            }
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(validator, "Validator must not be null");
    }
}
```

**使用示例**：

```java
@Bean
public ItemProcessor<Person, Person> validatingProcessor() {
    ValidatingItemProcessor<Person> processor = new ValidatingItemProcessor<>();
    processor.setValidator(new BeanValidatingItemProcessor<>());
    processor.setFilter(true);  // 过滤无效数据
    return processor;
}
```

### 4. ItemProcessorAdapter

**源码位置**：`org.springframework.batch.item.adapter.ItemProcessorAdapter`

```java
public class ItemProcessorAdapter<I, O> implements ItemProcessor<I, O>, InitializingBean {

    private Object targetObject;
    private String targetMethod;
    private MethodInvoker methodInvoker;

    /**
     * 设置目标对象
     */
    public void setTargetObject(Object targetObject) {
        this.targetObject = targetObject;
    }

    /**
     * 设置目标方法名
     */
    public void setTargetMethod(String targetMethod) {
        this.targetMethod = targetMethod;
    }

    @Override
    public O process(I item) throws Exception {
        // 设置方法参数
        methodInvoker.setArguments(new Object[] { item });

        // 调用方法
        return (O) methodInvoker.invoke();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(targetObject, "targetObject must not be null");
        Assert.notNull(targetMethod, "targetMethod must not be null");

        // 准备方法调用器
        methodInvoker = new MethodInvoker();
        methodInvoker.setTargetObject(targetObject);
        methodInvoker.setTargetMethod(targetMethod);
        methodInvoker.prepare();
    }
}
```

**使用示例**：

```java
// 业务服务
@Service
public class DataProcessingService {
    public OutputData processData(InputData input) {
        // 业务处理逻辑
        return new OutputData(input);
    }
}

// 配置 Processor
@Bean
public ItemProcessor<InputData, OutputData> adapterProcessor(
        DataProcessingService service) {
    ItemProcessorAdapter<InputData, OutputData> adapter =
            new ItemProcessorAdapter<>();
    adapter.setTargetObject(service);
    adapter.setTargetMethod("processData");
    return adapter;
}
```

## 🔄 ItemProcessor 执行流程

### 在 ChunkOrientedTasklet 中的调用

**源码位置**：`org.springframework.batch.core.step.item.SimpleChunkProcessor`

```java
public class SimpleChunkProcessor<I, O> implements ChunkProcessor<I> {

    private ItemProcessor<? super I, ? extends O> itemProcessor;
    private ItemWriter<? super O> itemWriter;

    @Override
    public void process(StepContribution contribution, Chunk<I> inputs)
            throws Exception {

        // 1. 初始化输出 Chunk
        Chunk<O> outputs = new Chunk<>();

        // 2. 处理每条输入数据
        for (Chunk.ChunkIterator<I> iterator = inputs.iterator();
             iterator.hasNext(); ) {

            final I item = iterator.next();
            O output;

            try {
                // 3. 调用 ItemProcessor 处理数据
                output = itemProcessor.process(item);
            } catch (Exception e) {
                // 处理异常
                throw e;
            }

            // 4. 如果返回 null，则过滤该数据
            if (output != null) {
                outputs.add(output);
            } else {
                // 记录过滤的数据
                iterator.remove();
            }
        }

        // 5. 写入处理后的数据
        if (!outputs.isEmpty()) {
            itemWriter.write(outputs);
        }
    }
}
```

### 执行流程图

```
┌─────────────────────────────────────────────────────────┐
│                  ChunkOrientedTasklet                   │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   ChunkProvider                         │
│              读取 chunkSize 条数据                       │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                   ChunkProcessor                        │
│                                                         │
│  ┌─────────────────────────────────────────────────┐  │
│  │  for each item in chunk:                        │  │
│  │    1. output = itemProcessor.process(item)      │  │
│  │    2. if output != null:                        │  │
│  │         outputs.add(output)                     │  │
│  │       else:                                      │  │
│  │         filter item (remove from chunk)         │  │
│  └─────────────────────────────────────────────────┘  │
│                                                         │
│  ┌─────────────────────────────────────────────────┐  │
│  │  itemWriter.write(outputs)                      │  │
│  └─────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

## 💡 高级特性

### 1. 过滤机制

ItemProcessor 可以通过返回 null 来过滤数据：

```java
@Component
public class FilteringProcessor implements ItemProcessor<Person, Person> {

    @Override
    public Person process(Person person) throws Exception {
        // 过滤年龄小于 18 的数据
        if (person.getAge() < 18) {
            return null;  // 返回 null 表示过滤
        }
        return person;
    }
}
```

**过滤统计**：

```java
public class FilteringListener implements ItemProcessListener<Person, Person> {

    private int filteredCount = 0;

    @Override
    public void afterProcess(Person item, Person result) {
        if (result == null) {
            filteredCount++;
            logger.info("Filtered item: {}, total filtered: {}",
                    item, filteredCount);
        }
    }
}
```

### 2. 类型转换

ItemProcessor 可以改变数据类型：

```java
@Component
public class TypeConversionProcessor
        implements ItemProcessor<String, Person> {

    @Override
    public Person process(String csvLine) throws Exception {
        // 将 CSV 字符串转换为 Person 对象
        String[] fields = csvLine.split(",");

        Person person = new Person();
        person.setName(fields[0]);
        person.setAge(Integer.parseInt(fields[1]));
        person.setEmail(fields[2]);

        return person;
    }
}
```

### 3. 数据增强

ItemProcessor 可以增强数据：

```java
@Component
public class EnrichmentProcessor implements ItemProcessor<Person, Person> {

    @Autowired
    private AddressService addressService;

    @Autowired
    private ScoreService scoreService;

    @Override
    public Person process(Person person) throws Exception {
        // 从外部服务获取地址信息
        Address address = addressService.getAddress(person.getId());
        person.setAddress(address);

        // 计算信用分数
        int score = scoreService.calculateScore(person);
        person.setCreditScore(score);

        return person;
    }
}
```

### 4. 异步处理

使用 AsyncItemProcessor 实现异步处理：

**源码位置**：`org.springframework.batch.integration.async.AsyncItemProcessor`

```java
public class AsyncItemProcessor<I, O> implements ItemProcessor<I, Future<O>>,
        InitializingBean {

    private ItemProcessor<I, O> delegate;
    private TaskExecutor taskExecutor;

    @Override
    public Future<O> process(final I item) throws Exception {
        // 提交异步任务
        return taskExecutor.submit(new Callable<O>() {
            @Override
            public O call() throws Exception {
                return delegate.process(item);
            }
        });
    }
}
```

**配置示例**：

```java
@Bean
public ItemProcessor<Person, Future<Person>> asyncProcessor() {
    AsyncItemProcessor<Person, Person> asyncProcessor =
            new AsyncItemProcessor<>();
    asyncProcessor.setDelegate(actualProcessor());
    asyncProcessor.setTaskExecutor(taskExecutor());
    return asyncProcessor;
}

@Bean
public ItemWriter<Person> asyncWriter() {
    AsyncItemWriter<Person> asyncWriter = new AsyncItemWriter<>();
    asyncWriter.setDelegate(actualWriter());
    return asyncWriter;
}

@Bean
public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);
    executor.setMaxPoolSize(20);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("async-processor-");
    executor.initialize();
    return executor;
}
```

## 🎯 实战案例

### 案例1：组合多个 Processor

```java
@Configuration
public class ProcessorChainConfig {

    /**
     * 验证 Processor
     */
    @Bean
    public ItemProcessor<Person, Person> validationProcessor() {
        return person -> {
            if (person.getName() == null || person.getName().isEmpty()) {
                throw new ValidationException("Name is required");
            }
            if (person.getAge() < 0 || person.getAge() > 150) {
                throw new ValidationException("Invalid age");
            }
            return person;
        };
    }

    /**
     * 转换 Processor
     */
    @Bean
    public ItemProcessor<Person, Person> transformationProcessor() {
        return person -> {
            // 标准化名称
            person.setName(person.getName().trim().toUpperCase());

            // 格式化邮箱
            if (person.getEmail() != null) {
                person.setEmail(person.getEmail().toLowerCase());
            }

            return person;
        };
    }

    /**
     * 过滤 Processor
     */
    @Bean
    public ItemProcessor<Person, Person> filterProcessor() {
        return person -> {
            // 过滤测试数据
            if (person.getEmail() != null &&
                    person.getEmail().contains("test")) {
                return null;  // 过滤
            }
            return person;
        };
    }

    /**
     * 增强 Processor
     */
    @Bean
    public ItemProcessor<Person, Person> enrichmentProcessor() {
        return person -> {
            // 添加处理时间戳
            person.setProcessedAt(LocalDateTime.now());

            // 生成唯一标识
            person.setUuid(UUID.randomUUID().toString());

            return person;
        };
    }

    /**
     * 组合所有 Processor
     */
    @Bean
    public ItemProcessor<Person, Person> compositeProcessor() {
        CompositeItemProcessor<Person, Person> processor =
                new CompositeItemProcessor<>();

        processor.setDelegates(Arrays.asList(
                validationProcessor(),
                transformationProcessor(),
                filterProcessor(),
                enrichmentProcessor()
        ));

        return processor;
    }
}
```

### 案例2：条件处理

```java
@Component
public class ConditionalProcessor implements ItemProcessor<Order, Order> {

    @Autowired
    private DiscountService discountService;

    @Autowired
    private TaxService taxService;

    @Override
    public Order process(Order order) throws Exception {
        // 根据订单类型进行不同处理
        switch (order.getType()) {
            case RETAIL:
                return processRetailOrder(order);
            case WHOLESALE:
                return processWholesaleOrder(order);
            case ONLINE:
                return processOnlineOrder(order);
            default:
                throw new IllegalArgumentException("Unknown order type");
        }
    }

    private Order processRetailOrder(Order order) {
        // 零售订单：应用折扣
        double discount = discountService.calculateRetailDiscount(order);
        order.setDiscount(discount);

        // 计算税费
        double tax = taxService.calculateTax(order);
        order.setTax(tax);

        return order;
    }

    private Order processWholesaleOrder(Order order) {
        // 批发订单：应用批量折扣
        double discount = discountService.calculateWholesaleDiscount(order);
        order.setDiscount(discount);

        // 免税
        order.setTax(0.0);

        return order;
    }

    private Order processOnlineOrder(Order order) {
        // 在线订单：应用促销码
        if (order.getPromoCode() != null) {
            double discount = discountService.applyPromoCode(
                    order, order.getPromoCode());
            order.setDiscount(discount);
        }

        // 计算税费和运费
        double tax = taxService.calculateTax(order);
        double shipping = calculateShipping(order);
        order.setTax(tax);
        order.setShipping(shipping);

        return order;
    }

    private double calculateShipping(Order order) {
        // 运费计算逻辑
        return order.getTotalAmount() > 100 ? 0.0 : 10.0;
    }
}
```

### 案例3：错误处理

```java
@Component
public class RobustProcessor implements ItemProcessor<Data, Data> {

    private static final Logger logger =
            LoggerFactory.getLogger(RobustProcessor.class);

    @Autowired
    private ExternalService externalService;

    @Override
    public Data process(Data data) throws Exception {
        try {
            // 调用外部服务
            String result = externalService.process(data.getValue());
            data.setProcessedValue(result);
            return data;

        } catch (ServiceUnavailableException e) {
            // 服务不可用：记录日志并重试
            logger.warn("Service unavailable, will retry: {}", e.getMessage());
            throw e;  // 抛出异常触发重试

        } catch (InvalidDataException e) {
            // 数据无效：记录日志并过滤
            logger.error("Invalid data, filtering: {}", data, e);
            return null;  // 返回 null 过滤数据

        } catch (Exception e) {
            // 其他异常：记录详细信息
            logger.error("Unexpected error processing data: {}", data, e);
            throw e;
        }
    }
}
```

## 📊 性能优化

### 1. 批量调用外部服务

```java
@Component
public class BatchingProcessor implements ItemProcessor<Person, Person> {

    @Autowired
    private AddressService addressService;

    private List<Person> buffer = new ArrayList<>();
    private static final int BATCH_SIZE = 100;

    @Override
    public Person process(Person person) throws Exception {
        buffer.add(person);

        // 达到批量大小时，批量调用服务
        if (buffer.size() >= BATCH_SIZE) {
            processBatch();
        }

        return person;
    }

    private void processBatch() {
        // 批量获取地址
        List<Long> ids = buffer.stream()
                .map(Person::getId)
                .collect(Collectors.toList());

        Map<Long, Address> addresses = addressService.getAddressesBatch(ids);

        // 设置地址
        for (Person person : buffer) {
            Address address = addresses.get(person.getId());
            person.setAddress(address);
        }

        buffer.clear();
    }
}
```

### 2. 缓存优化

```java
@Component
public class CachingProcessor implements ItemProcessor<Order, Order> {

    @Autowired
    private ProductService productService;

    // 使用本地缓存
    private Map<Long, Product> productCache = new ConcurrentHashMap<>();

    @Override
    public Order process(Order order) throws Exception {
        for (OrderItem item : order.getItems()) {
            Long productId = item.getProductId();

            // 先从缓存获取
            Product product = productCache.get(productId);

            if (product == null) {
                // 缓存未命中，从服务获取
                product = productService.getProduct(productId);
                productCache.put(productId, product);
            }

            // 设置产品信息
            item.setProduct(product);
        }

        return order;
    }
}
```

## 🎓 最佳实践

### 1. 保持 Processor 简单

✅ **推荐**：
```java
// 单一职责
public class ValidationProcessor implements ItemProcessor<Person, Person> {
    @Override
    public Person process(Person person) throws Exception {
        validate(person);
        return person;
    }
}
```

❌ **不推荐**：
```java
// 职责过多
public class MegaProcessor implements ItemProcessor<Person, Person> {
    @Override
    public Person process(Person person) throws Exception {
        validate(person);
        transform(person);
        enrich(person);
        calculate(person);
        // ... 太多逻辑
        return person;
    }
}
```

### 2. 使用组合而非继承

✅ **推荐**：使用 CompositeItemProcessor
```java
@Bean
public ItemProcessor<Person, Person> processor() {
    CompositeItemProcessor<Person, Person> composite =
            new CompositeItemProcessor<>();
    composite.setDelegates(Arrays.asList(
            validationProcessor(),
            transformationProcessor()
    ));
    return composite;
}
```

### 3. 合理使用过滤

✅ **推荐**：明确的过滤逻辑
```java
public class AgeFilterProcessor implements ItemProcessor<Person, Person> {
    @Override
    public Person process(Person person) throws Exception {
        return person.getAge() >= 18 ? person : null;
    }
}
```

### 4. 异常处理策略

- **可恢复错误**：抛出异常，触发重试
- **数据问题**：返回 null，过滤数据
- **致命错误**：抛出异常，停止 Job

### 5. 性能考虑

- ✅ 避免在 Processor 中进行重复的数据库查询
- ✅ 使用缓存减少外部服务调用
- ✅ 考虑使用异步处理提高吞吐量
- ✅ 批量调用外部服务

## 📚 总结

### ItemProcessor 的核心特性

1. **函数式接口**：支持 Lambda 表达式
2. **类型转换**：输入输出类型可以不同
3. **过滤机制**：返回 null 过滤数据
4. **组合能力**：通过 CompositeItemProcessor 组合多个 Processor
5. **异常处理**：支持重试和跳过机制

### 常用实现类

| 类名 | 用途 | 特点 |
|------|------|------|
| CompositeItemProcessor | 组合多个 Processor | 链式处理 |
| ValidatingItemProcessor | 数据验证 | 支持过滤或异常 |
| ItemProcessorAdapter | 适配现有方法 | 复用业务逻辑 |
| AsyncItemProcessor | 异步处理 | 提高吞吐量 |

### 使用场景

- ✅ 数据验证和清洗
- ✅ 数据转换和格式化
- ✅ 数据增强和计算
- ✅ 业务规则应用
- ✅ 数据过滤

---

**相关文档**：
- [ItemReader 源码分析](./05_ItemReader源码分析.md)
- [ItemWriter 源码分析](./07_ItemWriter源码分析.md)
- [Chunk 处理流程源码分析](./11_Chunk处理流程源码分析.md)
- [错误处理和重试机制](./09_错误处理和重试机制.md)



