# Jakarta EE 迁移指南

## 📋 文档概述

本文档详细介绍从 `javax.*` 到 `jakarta.*` 包名迁移的完整指南，这是 Spring Boot 3.x 迁移中最重要的步骤之一。

---

## 🎯 为什么要迁移到 Jakarta EE？

### 历史背景

1. **2017年**：Oracle 将 Java EE 捐赠给 Eclipse 基金会
2. **2018年**：Eclipse 基金会将项目重命名为 **Jakarta EE**
3. **法律原因**：Oracle 保留了 `javax.*` 命名空间的商标权
4. **解决方案**：Eclipse 基金会采用新的 `jakarta.*` 命名空间

### 版本对应关系

| Java EE / Jakarta EE 版本 | 包名 | Spring Boot 版本 |
|---------------------------|------|------------------|
| Java EE 8 | `javax.*` | Spring Boot 2.x |
| Jakarta EE 9 | `jakarta.*` | Spring Boot 3.0+ |
| Jakarta EE 10 | `jakarta.*` | Spring Boot 3.0+ |

---

## 📦 受影响的主要包

### 完整的包名映射表

| 旧包名 (javax.*) | 新包名 (jakarta.*) | 用途 |
|------------------|-------------------|------|
| `javax.servlet.*` | `jakarta.servlet.*` | Servlet API |
| `javax.persistence.*` | `jakarta.persistence.*` | JPA |
| `javax.validation.*` | `jakarta.validation.*` | Bean Validation |
| `javax.annotation.*` | `jakarta.annotation.*` | 通用注解 |
| `javax.transaction.*` | `jakarta.transaction.*` | JTA 事务 |
| `javax.ws.rs.*` | `jakarta.ws.rs.*` | JAX-RS |
| `javax.xml.bind.*` | `jakarta.xml.bind.*` | JAXB |
| `javax.mail.*` | `jakarta.mail.*` | JavaMail |
| `javax.jms.*` | `jakarta.jms.*` | JMS |
| `javax.ejb.*` | `jakarta.ejb.*` | EJB |
| `javax.faces.*` | `jakarta.faces.*` | JSF |
| `javax.websocket.*` | `jakarta.websocket.*` | WebSocket |
| `javax.json.*` | `jakarta.json.*` | JSON-P |
| `javax.inject.*` | `jakarta.inject.*` | 依赖注入 |

---

## 🔄 迁移方法

### 方法一：使用 OpenRewrite（推荐）⭐

OpenRewrite 是一个自动化代码重构工具，可以自动完成包名替换。

#### Maven 配置

**pom.xml**：
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.openrewrite.maven</groupId>
            <artifactId>rewrite-maven-plugin</artifactId>
            <version>5.20.0</version>
            <configuration>
                <activeRecipes>
                    <recipe>org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_0</recipe>
                </activeRecipes>
            </configuration>
            <dependencies>
                <dependency>
                    <groupId>org.openrewrite.recipe</groupId>
                    <artifactId>rewrite-spring</artifactId>
                    <version>5.7.0</version>
                </dependency>
            </dependencies>
        </plugin>
    </plugins>
</build>
```

#### 执行迁移

```bash
# 1. 分析需要的变更（dry-run）
mvn rewrite:dryRun

# 2. 执行实际变更
mvn rewrite:run

# 3. 查看变更报告
cat target/rewrite/rewrite.patch
```

#### Gradle 配置

**build.gradle**：
```groovy
plugins {
    id 'org.openrewrite.rewrite' version '6.5.0'
}

rewrite {
    activeRecipe('org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_0')
}

dependencies {
    rewrite('org.openrewrite.recipe:rewrite-spring:5.7.0')
}
```

执行：
```bash
./gradlew rewriteRun
```

---

### 方法二：使用 IDE 批量替换

#### IntelliJ IDEA

1. **Ctrl + Shift + R**（Windows/Linux）或 **Cmd + Shift + R**（Mac）
2. 选择 **Replace in Files**
3. 配置替换规则：

**替换配置**：
```
查找：import javax\.
替换为：import jakarta.

选项：
☑ Regex
☑ Match case
范围：Whole project
文件类型：*.java
```

4. 点击 **Replace All**

#### Eclipse

1. **Ctrl + H** → **File Search**
2. 配置搜索和替换
3. 使用正则表达式批量替换

---

### 方法三：手动迁移（不推荐）

仅适用于小型项目或特定文件。

---

## 📝 详细迁移示例

### 1. Servlet API 迁移

#### Before (Spring Boot 2.x)
```java
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class CustomFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 过滤逻辑
        chain.doFilter(request, response);
    }
}
```

#### After (Spring Boot 3.x)
```java
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CustomFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 过滤逻辑（代码逻辑不变）
        chain.doFilter(request, response);
    }
}
```

---

### 2. JPA Entity 迁移

#### Before (Spring Boot 2.x)
```java
import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    private String name;
    
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    private String email;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();
    
    // Getters and Setters
}
```

#### After (Spring Boot 3.x)
```java
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    private String name;
    
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    private String email;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();
    
    // Getters and Setters（代码逻辑不变）
}
```

---

### 3. Bean Validation 迁移

#### Before (Spring Boot 2.x)
```java
import javax.validation.Valid;
import javax.validation.constraints.*;

public class CreateUserRequest {
    
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers and underscores")
    private String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 120, message = "Age must be less than 120")
    private Integer age;
    
    @Valid
    @NotNull(message = "Address is required")
    private Address address;
    
    // Getters and Setters
}
```

#### After (Spring Boot 3.x)
```java
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public class CreateUserRequest {
    
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers and underscores")
    private String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 120, message = "Age must be less than 120")
    private Integer age;
    
    @Valid
    @NotNull(message = "Address is required")
    private Address address;
    
    // Getters and Setters（代码逻辑不变）
}
```

---

### 4. Controller 迁移

#### Before (Spring Boot 2.x)
```java
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @PostMapping
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = httpRequest.getRemoteAddr();
        UserDTO user = userService.createUser(request, clientIp);
        return ResponseEntity.ok(user);
    }
}
```

#### After (Spring Boot 3.x)
```java
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @PostMapping
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = httpRequest.getRemoteAddr();
        UserDTO user = userService.createUser(request, clientIp);
        return ResponseEntity.ok(user);
    }
}
```

---

### 5. 通用注解迁移

#### Before (Spring Boot 2.x)
```java
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;

@Service
public class UserService {
    
    @Resource(name = "userRepository")
    private UserRepository userRepository;
    
    @PostConstruct
    public void init() {
        System.out.println("UserService initialized");
    }
    
    @PreDestroy
    public void cleanup() {
        System.out.println("UserService destroyed");
    }
}
```

#### After (Spring Boot 3.x)
```java
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;

@Service
public class UserService {
    
    @Resource(name = "userRepository")
    private UserRepository userRepository;
    
    @PostConstruct
    public void init() {
        System.out.println("UserService initialized");
    }
    
    @PreDestroy
    public void cleanup() {
        System.out.println("UserService destroyed");
    }
}
```

---

## 🔧 第三方依赖迁移

### 常见依赖的 Jakarta 版本

#### 1. Hibernate Validator

```xml
<!-- Spring Boot 2.x -->
<dependency>
    <groupId>org.hibernate.validator</groupId>
    <artifactId>hibernate-validator</artifactId>
    <version>6.2.5.Final</version>
</dependency>

<!-- Spring Boot 3.x -->
<dependency>
    <groupId>org.hibernate.validator</groupId>
    <artifactId>hibernate-validator</artifactId>
    <version>8.0.0.Final</version>
</dependency>
```

#### 2. Hibernate ORM

```xml
<!-- Spring Boot 2.x -->
<dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>5.6.15.Final</version>
</dependency>

<!-- Spring Boot 3.x -->
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.2.0.Final</version>
</dependency>
```

#### 3. Tomcat Embed

```xml
<!-- Spring Boot 2.x -->
<dependency>
    <groupId>org.apache.tomcat.embed</groupId>
    <artifactId>tomcat-embed-core</artifactId>
    <version>9.0.x</version>
</dependency>

<!-- Spring Boot 3.x -->
<dependency>
    <groupId>org.apache.tomcat.embed</groupId>
    <artifactId>tomcat-embed-core</artifactId>
    <version>10.1.x</version>
</dependency>
```

#### 4. QueryDSL

```xml
<!-- Spring Boot 2.x -->
<dependency>
    <groupId>com.querydsl</groupId>
    <artifactId>querydsl-jpa</artifactId>
    <version>5.0.0</version>
</dependency>

<!-- Spring Boot 3.x -->
<dependency>
    <groupId>com.querydsl</groupId>
    <artifactId>querydsl-jpa</artifactId>
    <version>5.0.0</version>
    <classifier>jakarta</classifier>
</dependency>
```

---

## ⚠️ 常见问题和解决方案

### 问题 1：编译错误 - 找不到 javax.* 类

**错误信息**：
```
error: package javax.persistence does not exist
```

**原因**：包名未完全替换

**解决方案**：
1. 使用 IDE 全局搜索 `import javax.`
2. 确保所有文件都已替换
3. 检查测试代码和配置文件

---

### 问题 2：第三方库不兼容

**错误信息**：
```
java.lang.NoClassDefFoundError: javax/persistence/Entity
```

**原因**：第三方库仍然使用 `javax.*` 包

**解决方案**：
1. 升级到支持 Jakarta EE 的版本
2. 查看库的官方文档或 GitHub Issues
3. 如果没有兼容版本，寻找替代库

---

### 问题 3：混合使用 javax 和 jakarta

**症状**：部分代码使用 `javax.*`，部分使用 `jakarta.*`

**危害**：
- 运行时错误
- 类型不匹配
- 依赖冲突

**解决方案**：
1. 确保所有代码统一使用 `jakarta.*`
2. 检查依赖树，排除 `javax.*` 依赖
3. 使用 Maven Enforcer 插件禁止 `javax.*` 依赖

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-enforcer-plugin</artifactId>
    <executions>
        <execution>
            <id>ban-javax-packages</id>
            <goals>
                <goal>enforce</goal>
            </goals>
            <configuration>
                <rules>
                    <bannedDependencies>
                        <excludes>
                            <exclude>javax.servlet:javax.servlet-api</exclude>
                            <exclude>javax.persistence:javax.persistence-api</exclude>
                            <exclude>javax.validation:validation-api</exclude>
                        </excludes>
                    </bannedDependencies>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

---

## 📝 迁移检查清单

### 代码迁移
- [ ] 所有 Java 源文件的 import 语句已替换
- [ ] 测试代码的 import 语句已替换
- [ ] 配置类的注解已更新
- [ ] 自定义 Filter、Servlet 已更新

### 依赖迁移
- [ ] 所有第三方依赖已升级到 Jakarta 版本
- [ ] 依赖冲突已解决
- [ ] 不再有 `javax.*` 依赖

### 验证
- [ ] 项目编译成功
- [ ] 所有单元测试通过
- [ ] 所有集成测试通过
- [ ] 应用启动成功
- [ ] 功能测试通过

---

## 🛠️ 自动化迁移脚本

### Bash 脚本（Linux/Mac）

```bash
#!/bin/bash

# Jakarta EE 迁移脚本

echo "开始 Jakarta EE 迁移..."

# 备份项目
echo "创建备份..."
tar -czf backup-$(date +%Y%m%d-%H%M%S).tar.gz src/

# 替换 import 语句
echo "替换 import 语句..."
find src/ -name "*.java" -type f -exec sed -i 's/import javax\.servlet\./import jakarta.servlet./g' {} +
find src/ -name "*.java" -type f -exec sed -i 's/import javax\.persistence\./import jakarta.persistence./g' {} +
find src/ -name "*.java" -type f -exec sed -i 's/import javax\.validation\./import jakarta.validation./g' {} +
find src/ -name "*.java" -type f -exec sed -i 's/import javax\.annotation\./import jakarta.annotation./g' {} +
find src/ -name "*.java" -type f -exec sed -i 's/import javax\.transaction\./import jakarta.transaction./g' {} +

echo "迁移完成！请检查并测试代码。"
```

### PowerShell 脚本（Windows）

```powershell
# Jakarta EE 迁移脚本

Write-Host "开始 Jakarta EE 迁移..."

# 备份项目
Write-Host "创建备份..."
$backupName = "backup-$(Get-Date -Format 'yyyyMMdd-HHmmss').zip"
Compress-Archive -Path src\ -DestinationPath $backupName

# 替换 import 语句
Write-Host "替换 import 语句..."
Get-ChildItem -Path src\ -Filter *.java -Recurse | ForEach-Object {
    (Get-Content $_.FullName) `
        -replace 'import javax\.servlet\.', 'import jakarta.servlet.' `
        -replace 'import javax\.persistence\.', 'import jakarta.persistence.' `
        -replace 'import javax\.validation\.', 'import jakarta.validation.' `
        -replace 'import javax\.annotation\.', 'import jakarta.annotation.' `
        -replace 'import javax\.transaction\.', 'import jakarta.transaction.' |
    Set-Content $_.FullName
}

Write-Host "迁移完成！请检查并测试代码。"
```

---

**下一步**：阅读 [依赖升级指南](./04-依赖升级指南.md)，了解主要依赖的版本升级和兼容性处理。

