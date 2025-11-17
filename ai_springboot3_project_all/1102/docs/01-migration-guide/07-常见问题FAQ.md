# 常见问题 FAQ

## 📋 文档概述

本文档汇总了从 Spring Boot 2.5.15 迁移到 3.x 过程中最常见的问题和解决方案。

---

## 🔧 编译和构建问题

### Q1: 编译错误 - 找不到 javax.* 包

**错误信息**：
```
error: package javax.servlet does not exist
error: package javax.persistence does not exist
error: package javax.validation.constraints does not exist
```

**原因**：Spring Boot 3.x 使用 Jakarta EE，包名从 `javax.*` 改为 `jakarta.*`

**解决方案**：
1. 使用 OpenRewrite 自动迁移（推荐）
2. 使用 IDE 全局替换：`import javax.` → `import jakarta.`
3. 检查所有第三方依赖是否支持 Jakarta EE

**详细指南**：[Jakarta EE 迁移指南](./03-Jakarta%20EE%20迁移指南.md)

---

### Q2: 编译错误 - WebSecurityConfigurerAdapter 不存在

**错误信息**：
```
error: cannot find symbol
  symbol: class WebSecurityConfigurerAdapter
```

**原因**：Spring Security 6 移除了 `WebSecurityConfigurerAdapter`

**解决方案**：
```java
// ❌ Spring Boot 2.x
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // ...
    }
}

// ✅ Spring Boot 3.x
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .anyRequest().authenticated()
        );
        return http.build();
    }
}
```

**详细指南**：[Spring Security 6 迁移指南](./05-Spring%20Security%206%20迁移指南.md)

---

### Q3: 编译错误 - 方法 antMatchers() 不存在

**错误信息**：
```
error: cannot find symbol
  symbol: method antMatchers(String)
```

**原因**：Spring Security 6 将 `antMatchers()` 重命名为 `requestMatchers()`

**解决方案**：
```java
// ❌ Spring Boot 2.x
.antMatchers("/api/**").permitAll()

// ✅ Spring Boot 3.x
.requestMatchers("/api/**").permitAll()
```

---

### Q4: Maven 构建失败 - 依赖冲突

**错误信息**：
```
[ERROR] Failed to execute goal on project xxx: 
Could not resolve dependencies for project xxx:
Dependency convergence error
```

**解决方案**：

**步骤 1**：查看依赖树
```bash
mvn dependency:tree -Dverbose
```

**步骤 2**：排除冲突的依赖
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>some-library</artifactId>
    <version>1.0.0</version>
    <exclusions>
        <exclusion>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

**步骤 3**：使用 Spring Boot 的依赖管理
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>3.2.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 🚀 运行时问题

### Q5: 启动失败 - NoClassDefFoundError

**错误信息**：
```
java.lang.NoClassDefFoundError: javax/persistence/Entity
```

**原因**：某个依赖仍然使用 `javax.*` 包

**解决方案**：

**步骤 1**：找出问题依赖
```bash
mvn dependency:tree | grep javax
```

**步骤 2**：升级到支持 Jakarta EE 的版本
```xml
<!-- 示例：Hibernate -->
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.2.0.Final</version>
</dependency>
```

**步骤 3**：如果没有兼容版本，寻找替代库

---

### Q6: 启动失败 - 配置属性不存在

**错误信息**：
```
***************************
APPLICATION FAILED TO START
***************************

Description:

Binding to target org.springframework.boot.autoconfigure.jdbc.DataSourceProperties@xxx failed:

Property: spring.datasource.initialization-mode
Value: always
Reason: The property 'spring.datasource.initialization-mode' is no longer supported.
```

**解决方案**：
```properties
# ❌ Spring Boot 2.x
spring.datasource.initialization-mode=always

# ✅ Spring Boot 3.x
spring.sql.init.mode=always
```

**工具**：使用 `spring-boot-properties-migrator` 自动检测
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-properties-migrator</artifactId>
    <scope>runtime</scope>
</dependency>
```

**详细对照表**：[配置属性迁移对照表](./06-配置属性迁移对照表.md)

---

### Q7: 运行时错误 - Method not found

**错误信息**：
```
java.lang.NoSuchMethodError: 'void org.hibernate.cfg.Configuration.setProperty(String, String)'
```

**原因**：Hibernate 6.x API 变更

**解决方案**：
1. 检查 Hibernate 版本是否为 6.x
2. 更新代码使用新的 API
3. 查阅 Hibernate 6.x 迁移指南

---

### Q8: 数据库连接失败

**错误信息**：
```
Failed to configure a DataSource: 'url' attribute is not specified
```

**原因**：配置属性可能未正确迁移

**解决方案**：
```properties
# 确保配置正确
spring.datasource.url=jdbc:mysql://localhost:3306/mydb
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

---

## 🧪 测试问题

### Q9: 测试失败 - @WebMvcTest 无法启动

**错误信息**：
```
java.lang.IllegalStateException: Failed to load ApplicationContext
```

**原因**：测试配置可能需要更新

**解决方案**：
```java
// ✅ Spring Boot 3.x
@WebMvcTest(UserController.class)
class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UserService userService;
    
    @Test
    void testGetUser() throws Exception {
        mockMvc.perform(get("/api/users/1"))
            .andExpect(status().isOk());
    }
}
```

---

### Q10: 测试失败 - Security 配置问题

**错误信息**：
```
java.lang.IllegalStateException: 
Failed to load ApplicationContext for [WebMergedContextConfiguration@xxx]
```

**解决方案**：
```java
// 在测试中禁用 Security
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class IntegrationTest {
    // 测试代码
}

// 或者使用测试配置
@TestConfiguration
public class TestSecurityConfig {
    @Bean
    public SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(csrf -> csrf.disable());
        return http.build();
    }
}
```

---

## 📦 依赖问题

### Q11: QueryDSL 编译失败

**错误信息**：
```
error: package javax.persistence does not exist
```

**解决方案**：使用 Jakarta classifier
```xml
<dependency>
    <groupId>com.querydsl</groupId>
    <artifactId>querydsl-jpa</artifactId>
    <version>5.0.0</version>
    <classifier>jakarta</classifier>
</dependency>
<dependency>
    <groupId>com.querydsl</groupId>
    <artifactId>querydsl-apt</artifactId>
    <version>5.0.0</version>
    <classifier>jakarta</classifier>
    <scope>provided</scope>
</dependency>
```

---

### Q12: Swagger/Springfox 不工作

**错误信息**：
```
Whitelabel Error Page
```

**原因**：Springfox 不支持 Spring Boot 3.x

**解决方案**：迁移到 SpringDoc
```xml
<!-- ❌ 移除 Springfox -->
<!-- <dependency>
    <groupId>io.springfox</groupId>
    <artifactId>springfox-boot-starter</artifactId>
</dependency> -->

<!-- ✅ 使用 SpringDoc -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

访问地址：`http://localhost:8080/swagger-ui/index.html`

---

### Q13: Lombok 不工作

**错误信息**：
```
error: cannot find symbol
  symbol: method builder()
```

**原因**：Lombok 版本过旧

**解决方案**：升级到 1.18.26+
```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
    <scope>provided</scope>
</dependency>
```

---

## 🔐 Security 问题

### Q14: 登录页面 404

**原因**：Spring Security 6 默认不再提供登录页面

**解决方案**：
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .formLogin(form -> form
            .loginPage("/login")  // 自定义登录页面
            .permitAll()
        );
    return http.build();
}
```

---

### Q15: CORS 不工作

**解决方案**：
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors
            .configurationSource(corsConfigurationSource())
        );
    return http.build();
}

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:3000"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

---

## 🗄️ 数据库问题

### Q16: Hibernate 查询失败

**错误信息**：
```
org.hibernate.QueryException: could not resolve property
```

**原因**：Hibernate 6.x Criteria API 变更

**解决方案**：检查实体类属性名和查询条件

---

### Q17: Flyway 迁移失败

**错误信息**：
```
Unable to instantiate JDBC driver: com.mysql.cj.jdbc.Driver
```

**解决方案**：添加数据库特定的 Flyway 依赖
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

---

## 🌐 Web 问题

### Q18: RestTemplate 废弃警告

**警告信息**：
```
RestTemplate is in maintenance mode
```

**解决方案**：迁移到 RestClient（Spring Boot 3.2+）
```java
// ✅ Spring Boot 3.2+
@Bean
public RestClient restClient(RestClient.Builder builder) {
    return builder
        .baseUrl("https://api.example.com")
        .defaultHeader("Content-Type", "application/json")
        .build();
}

// 使用
@Service
public class ApiService {
    private final RestClient restClient;
    
    public User getUser(Long id) {
        return restClient.get()
            .uri("/users/{id}", id)
            .retrieve()
            .body(User.class);
    }
}
```

---

## 📊 监控问题

### Q19: Sleuth 不工作

**原因**：Spring Cloud Sleuth 已被移除

**解决方案**：迁移到 Micrometer Tracing
```xml
<!-- ❌ 移除 Sleuth -->
<!-- <dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-sleuth</artifactId>
</dependency> -->

<!-- ✅ 使用 Micrometer Tracing -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

```properties
management.tracing.sampling.probability=1.0
management.zipkin.tracing.endpoint=http://localhost:9411/api/v2/spans
```

---

## 🐳 Docker 问题

### Q20: Docker 镜像构建失败

**原因**：基础镜像可能不支持 Java 17

**解决方案**：
```dockerfile
# ✅ 使用 Java 17 镜像
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 💡 性能问题

### Q21: 启动时间变长

**可能原因**：
1. 依赖扫描范围过大
2. 自动配置过多
3. 未启用 AOT 编译

**解决方案**：
```properties
# 限制组件扫描范围
spring.main.lazy-initialization=true

# 排除不需要的自动配置
spring.autoconfigure.exclude=\
  org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

---

### Q22: 内存占用增加

**解决方案**：
1. 调整 JVM 参数
```bash
java -Xms256m -Xmx512m -jar app.jar
```

2. 考虑使用 Native Image
```bash
mvn -Pnative native:compile
```

---

## ✅ 问题排查流程

### 通用排查步骤

1. **查看完整错误堆栈**
2. **检查依赖版本**
   ```bash
   mvn dependency:tree
   ```
3. **启用 DEBUG 日志**
   ```properties
   logging.level.org.springframework=DEBUG
   ```
4. **使用 Properties Migrator**
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-properties-migrator</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```
5. **查阅官方文档**
   - [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
   - [Spring Boot 3.0 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Release-Notes)

---

## 📚 相关资源

- [迁移策略总览](./01-迁移策略总览.md)
- [Java 17 升级指南](./02-Java%2017%20升级指南.md)
- [Jakarta EE 迁移指南](./03-Jakarta%20EE%20迁移指南.md)
- [依赖升级指南](./04-依赖升级指南.md)
- [Spring Security 6 迁移指南](./05-Spring%20Security%206%20迁移指南.md)
- [配置属性迁移对照表](./06-配置属性迁移对照表.md)

---

**如果您遇到本文档未涵盖的问题，请查阅官方文档或在社区寻求帮助。**

