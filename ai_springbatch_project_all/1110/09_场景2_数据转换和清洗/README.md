# 场景 2：数据转换和清洗

这是一个常见的 ETL（Extract-Transform-Load）场景：从多个数据源提取数据，进行转换和清洗，然后加载到目标系统。

## 场景描述

### 业务需求

- 从多个数据源（数据库、文件、API）提取数据
- 进行数据清洗（去重、去空、格式转换）
- 进行数据转换（字段映射、数据聚合）
- 进行数据验证（业务规则检查）
- 加载到目标数据库

### 数据流程

```
多个数据源
  ├─ 数据库
  ├─ CSV 文件
  └─ JSON 文件
  ↓
提取数据
  ↓
清洗数据
  ├─ 去重
  ├─ 去空
  ├─ 格式转换
  └─ 异常值处理
  ↓
转换数据
  ├─ 字段映射
  ├─ 数据聚合
  └─ 业务规则应用
  ↓
验证数据
  ├─ 数据类型检查
  ├─ 业务规则检查
  └─ 完整性检查
  ↓
加载数据
  ├─ 插入新数据
  ├─ 更新现有数据
  └─ 删除过期数据
```

## 项目结构

```
src/main/java/com/example/batch/
├── DataTransformApplication.java
├── config/
│   └── DataTransformJobConfiguration.java
├── model/
│   ├── RawData.java                 # 原始数据
│   ├── CleanedData.java             # 清洗后的数据
│   └── TransformedData.java         # 转换后的数据
├── processor/
│   ├── DataCleaningProcessor.java   # 数据清洗处理器
│   ├── DataTransformProcessor.java  # 数据转换处理器
│   └── DataValidationProcessor.java # 数据验证处理器
├── service/
│   ├── DataCleaningService.java     # 数据清洗服务
│   └── DataTransformService.java    # 数据转换服务
└── controller/
    └── TransformController.java
```

## 核心代码

### 1. 数据模型

```java
// 原始数据
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RawData {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String createTime;
}

// 清洗后的数据
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CleanedData {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createTime;
}

// 转换后的数据
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransformedData {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private LocalDateTime createTime;
    private String status;
}
```

### 2. 数据清洗处理器

```java
@Component
public class DataCleaningProcessor implements ItemProcessor<RawData, CleanedData> {
    
    @Autowired
    private DataCleaningService cleaningService;
    
    @Override
    public CleanedData process(RawData rawData) throws Exception {
        // 检查空值
        if (rawData == null) {
            return null;
        }
        
        CleanedData cleaned = new CleanedData();
        
        // 清洗 ID
        String id = cleaningService.cleanId(rawData.getId());
        if (id == null) {
            return null;  // 跳过无效记录
        }
        cleaned.setId(id);
        
        // 清洗名称
        String name = cleaningService.cleanName(rawData.getName());
        if (name == null || name.isEmpty()) {
            return null;  // 跳过名称为空的记录
        }
        cleaned.setName(name);
        
        // 清洗邮箱
        String email = cleaningService.cleanEmail(rawData.getEmail());
        cleaned.setEmail(email);
        
        // 清洗电话
        String phone = cleaningService.cleanPhone(rawData.getPhone());
        cleaned.setPhone(phone);
        
        // 清洗地址
        String address = cleaningService.cleanAddress(rawData.getAddress());
        cleaned.setAddress(address);
        
        // 清洗时间
        LocalDateTime createTime = cleaningService.cleanDateTime(rawData.getCreateTime());
        cleaned.setCreateTime(createTime != null ? createTime : LocalDateTime.now());
        
        return cleaned;
    }
}
```

### 3. 数据清洗服务

```java
@Service
public class DataCleaningService {
    
    /**
     * 清洗 ID：去除空格，检查有效性
     */
    public String cleanId(String id) {
        if (id == null) {
            return null;
        }
        id = id.trim();
        if (id.isEmpty() || !id.matches("^[0-9]+$")) {
            return null;
        }
        return id;
    }
    
    /**
     * 清洗名称：去除空格，转换为标准格式
     */
    public String cleanName(String name) {
        if (name == null) {
            return null;
        }
        name = name.trim();
        if (name.isEmpty()) {
            return null;
        }
        // 首字母大写
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
    
    /**
     * 清洗邮箱：去除空格，转换为小写
     */
    public String cleanEmail(String email) {
        if (email == null) {
            return null;
        }
        email = email.trim().toLowerCase();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return null;
        }
        return email;
    }
    
    /**
     * 清洗电话：去除空格和特殊字符
     */
    public String cleanPhone(String phone) {
        if (phone == null) {
            return null;
        }
        phone = phone.replaceAll("[^0-9]", "");
        if (phone.isEmpty()) {
            return null;
        }
        return phone;
    }
    
    /**
     * 清洗地址：去除空格，转换为标准格式
     */
    public String cleanAddress(String address) {
        if (address == null) {
            return null;
        }
        address = address.trim();
        if (address.isEmpty()) {
            return null;
        }
        return address;
    }
    
    /**
     * 清洗时间：解析多种时间格式
     */
    public LocalDateTime cleanDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        
        dateTimeStr = dateTimeStr.trim();
        
        // 尝试多种时间格式
        String[] formats = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd"
        };
        
        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                Date date = sdf.parse(dateTimeStr);
                return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            } catch (ParseException e) {
                // 继续尝试下一个格式
            }
        }
        
        return null;
    }
}
```

### 4. 数据转换处理器

```java
@Component
public class DataTransformProcessor implements ItemProcessor<CleanedData, TransformedData> {
    
    @Autowired
    private DataTransformService transformService;
    
    @Override
    public TransformedData process(CleanedData cleanedData) throws Exception {
        TransformedData transformed = new TransformedData();
        
        // 转换 ID
        transformed.setId(Long.parseLong(cleanedData.getId()));
        
        // 转换名称
        transformed.setFullName(transformService.transformName(cleanedData.getName()));
        
        // 转换邮箱
        transformed.setEmail(cleanedData.getEmail());
        
        // 转换电话
        transformed.setPhone(cleanedData.getPhone());
        
        // 从地址提取城市
        String city = transformService.extractCity(cleanedData.getAddress());
        transformed.setCity(city);
        
        // 设置创建时间
        transformed.setCreateTime(cleanedData.getCreateTime());
        
        // 根据业务规则设置状态
        String status = transformService.determineStatus(cleanedData);
        transformed.setStatus(status);
        
        return transformed;
    }
}
```

### 5. 数据转换服务

```java
@Service
public class DataTransformService {
    
    /**
     * 转换名称：应用业务规则
     */
    public String transformName(String name) {
        if (name == null) {
            return null;
        }
        // 应用自定义的名称转换规则
        return name.toUpperCase();
    }
    
    /**
     * 从地址提取城市
     */
    public String extractCity(String address) {
        if (address == null) {
            return null;
        }
        
        // 简单的城市提取逻辑
        String[] cities = {"北京", "上海", "广州", "深圳", "杭州"};
        for (String city : cities) {
            if (address.contains(city)) {
                return city;
            }
        }
        
        return "其他";
    }
    
    /**
     * 根据业务规则确定状态
     */
    public String determineStatus(CleanedData data) {
        // 如果邮箱为空，标记为不完整
        if (data.getEmail() == null || data.getEmail().isEmpty()) {
            return "INCOMPLETE";
        }
        
        // 如果电话为空，标记为不完整
        if (data.getPhone() == null || data.getPhone().isEmpty()) {
            return "INCOMPLETE";
        }
        
        // 否则标记为完整
        return "COMPLETE";
    }
}
```

### 6. 数据验证处理器

```java
@Component
public class DataValidationProcessor implements ItemProcessor<TransformedData, TransformedData> {
    
    @Override
    public TransformedData process(TransformedData data) throws Exception {
        // 验证 ID
        if (data.getId() == null || data.getId() <= 0) {
            throw new IllegalArgumentException("ID 无效: " + data.getId());
        }
        
        // 验证名称
        if (data.getFullName() == null || data.getFullName().isEmpty()) {
            throw new IllegalArgumentException("名称不能为空");
        }
        
        // 验证邮箱
        if (data.getEmail() != null && !data.getEmail().isEmpty()) {
            if (!data.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("邮箱格式无效: " + data.getEmail());
            }
        }
        
        // 验证状态
        if (!data.getStatus().matches("^(COMPLETE|INCOMPLETE)$")) {
            throw new IllegalArgumentException("状态无效: " + data.getStatus());
        }
        
        return data;
    }
}
```

### 7. Job 配置

```java
@Configuration
public class DataTransformJobConfiguration {
    
    @Bean
    public Step dataCleaningStep(JobRepository jobRepository,
                                 PlatformTransactionManager transactionManager,
                                 ItemReader<RawData> rawDataReader,
                                 DataCleaningProcessor cleaningProcessor,
                                 ItemWriter<CleanedData> cleanedDataWriter) {
        return new StepBuilder("dataCleaningStep", jobRepository)
                .<RawData, CleanedData>chunk(100, transactionManager)
                .reader(rawDataReader)
                .processor(cleaningProcessor)
                .writer(cleanedDataWriter)
                .faultTolerant()
                .skipLimit(10)
                .skip(IllegalArgumentException.class)
                .build();
    }
    
    @Bean
    public Step dataTransformStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager,
                                  ItemReader<CleanedData> cleanedDataReader,
                                  DataTransformProcessor transformProcessor,
                                  ItemWriter<TransformedData> transformedDataWriter) {
        return new StepBuilder("dataTransformStep", jobRepository)
                .<CleanedData, TransformedData>chunk(100, transactionManager)
                .reader(cleanedDataReader)
                .processor(transformProcessor)
                .writer(transformedDataWriter)
                .faultTolerant()
                .skipLimit(10)
                .skip(IllegalArgumentException.class)
                .build();
    }
    
    @Bean
    public Step dataValidationStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager,
                                   ItemReader<TransformedData> transformedDataReader,
                                   DataValidationProcessor validationProcessor,
                                   ItemWriter<TransformedData> validatedDataWriter) {
        return new StepBuilder("dataValidationStep", jobRepository)
                .<TransformedData, TransformedData>chunk(100, transactionManager)
                .reader(transformedDataReader)
                .processor(validationProcessor)
                .writer(validatedDataWriter)
                .faultTolerant()
                .skipLimit(10)
                .skip(IllegalArgumentException.class)
                .build();
    }
    
    @Bean
    public Job dataTransformJob(JobRepository jobRepository,
                                Step dataCleaningStep,
                                Step dataTransformStep,
                                Step dataValidationStep) {
        return new JobBuilder("dataTransformJob", jobRepository)
                .start(dataCleaningStep)
                .next(dataTransformStep)
                .next(dataValidationStep)
                .build();
    }
}
```

## 数据流程示例

### 原始数据

```
id: "  123  "
name: "  john doe  "
email: "JOHN@EXAMPLE.COM"
phone: "(13) 8000-0001"
address: "北京市朝阳区"
createTime: "2023-10-11"
```

### 清洗后的数据

```
id: "123"
name: "John doe"
email: "john@example.com"
phone: "13800000001"
address: "北京市朝阳区"
createTime: "2023-10-11 00:00:00"
```

### 转换后的数据

```
id: 123
fullName: "JOHN DOE"
email: "john@example.com"
phone: "13800000001"
city: "北京"
createTime: "2023-10-11 00:00:00"
status: "COMPLETE"
```

## 运行项目

### 1. 编译项目

```bash
cd 09_场景2_数据转换和清洗
mvn clean compile
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 启动 Job

```bash
curl http://localhost:8080/api/transform/start
```

## 常见问题

### 1. 数据清洗后丢失了某些字段

**原因**：清洗处理器返回了 null

**解决**：检查清洗逻辑，确保不会意外返回 null

### 2. 转换后的数据格式不正确

**原因**：转换逻辑有误

**解决**：检查转换服务的实现，添加单元测试

### 3. 性能较慢

**原因**：Chunk 大小太小，或处理逻辑复杂

**解决**：
- 增加 Chunk 大小
- 优化处理逻辑
- 使用并行处理

## 下一步

完成数据转换和清洗场景后，建议：

1. 添加更复杂的清洗规则
2. 实现数据去重逻辑
3. 添加数据质量检查
4. 学习场景 3：定时批处理

## 参考资源

- [Spring Batch ItemProcessor](https://docs.spring.io/spring-batch/docs/current/reference/html/readersAndWriters.html)
- [Spring Batch 错误处理](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html#faultTolerance)

