# Spring Security 6 迁移指南

## 📋 文档概述

Spring Security 6 是 Spring Boot 3.x 中变化最大的模块之一。本文档详细介绍配置迁移、API 变更和最佳实践。

---

## 🔑 核心变更概览

### 主要变更点

1. **WebSecurityConfigurerAdapter 废弃** → 使用 SecurityFilterChain Bean
2. **authorizeRequests() 废弃** → 使用 authorizeHttpRequests()
3. **方法安全注解变更** → @EnableMethodSecurity 替代 @EnableGlobalMethodSecurity
4. **Lambda DSL 成为标准** → 推荐使用 Lambda 配置风格
5. **默认行为变更** → 更安全的默认配置

---

## 🔄 配置迁移

### 1. 基础安全配置

#### Before (Spring Boot 2.x)
```java
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/public/**").permitAll()
                .antMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .formLogin()
                .loginPage("/login")
                .permitAll()
            .and()
            .logout()
                .permitAll();
    }
}
```

#### After (Spring Boot 3.x) ✅
```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )
            .logout(logout -> logout
                .permitAll()
            );
        
        return http.build();
    }
}
```

**关键变更**：
- ❌ 不再继承 `WebSecurityConfigurerAdapter`
- ✅ 使用 `@Bean` 方法返回 `SecurityFilterChain`
- ✅ `authorizeRequests()` → `authorizeHttpRequests()`
- ✅ `antMatchers()` → `requestMatchers()`
- ✅ 使用 Lambda DSL 配置

---

### 2. 多个 SecurityFilterChain

#### Spring Boot 3.x
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    // API 安全配置
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(Customizer.withDefaults())
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable());
        
        return http.build();
    }
    
    // Web 安全配置
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults());
        
        return http.build();
    }
}
```

---

### 3. 用户认证配置

#### Before (Spring Boot 2.x)
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth
            .inMemoryAuthentication()
                .withUser("user")
                .password("{noop}password")
                .roles("USER")
            .and()
                .withUser("admin")
                .password("{noop}admin")
                .roles("ADMIN");
    }
}
```

#### After (Spring Boot 3.x) ✅
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
            .username("user")
            .password("{noop}password")
            .roles("USER")
            .build();
        
        UserDetails admin = User.builder()
            .username("admin")
            .password("{noop}admin")
            .roles("ADMIN")
            .build();
        
        return new InMemoryUserDetailsManager(user, admin);
    }
}
```

---

### 4. 密码编码器

#### Spring Boot 3.x（推荐配置）
```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = User.builder()
            .username("user")
            .password(passwordEncoder.encode("password"))
            .roles("USER")
            .build();
        
        return new InMemoryUserDetailsManager(user);
    }
}
```

---

### 5. CSRF 配置

#### Before (Spring Boot 2.x)
```java
http
    .csrf()
        .disable();
```

#### After (Spring Boot 3.x) ✅
```java
http
    .csrf(csrf -> csrf.disable());

// 或者自定义 CSRF 配置
http
    .csrf(csrf -> csrf
        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        .ignoringRequestMatchers("/api/**")
    );
```

---

### 6. CORS 配置

#### Before (Spring Boot 2.x)
```java
http
    .cors()
    .and()
    // ...
```

#### After (Spring Boot 3.x) ✅
```java
http
    .cors(cors -> cors
        .configurationSource(corsConfigurationSource())
    );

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

### 7. 方法安全配置

#### Before (Spring Boot 2.x)
```java
@Configuration
@EnableGlobalMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
public class MethodSecurityConfig extends GlobalMethodSecurityConfiguration {
    // ...
}
```

#### After (Spring Boot 3.x) ✅
```java
@Configuration
@EnableMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
public class MethodSecurityConfig {
    // 无需继承任何类
}
```

**使用示例**：
```java
@Service
public class UserService {
    
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(Long userId) {
        // 只有 ADMIN 角色可以执行
    }
    
    @PreAuthorize("hasAuthority('USER_READ')")
    public User getUser(Long userId) {
        // 需要 USER_READ 权限
    }
    
    @PostAuthorize("returnObject.username == authentication.name")
    public User getUserProfile(Long userId) {
        // 只能访问自己的资料
    }
}
```

---

### 8. JWT 认证配置

#### Spring Boot 3.x
```java
@Configuration
@EnableWebSecurity
public class JwtSecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/**").authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                )
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable());
        
        return http.build();
    }
    
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(getSecretKey()).build();
    }
    
    private SecretKey getSecretKey() {
        String secret = "your-256-bit-secret-key-here-must-be-long-enough";
        return new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    }
}
```

---

### 9. 自定义认证过滤器

#### Spring Boot 3.x
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, 
                                          JwtAuthenticationFilter jwtFilter) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        
        return http.build();
    }
}

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) 
            throws ServletException, IOException {
        
        String token = extractToken(request);
        
        if (token != null && validateToken(token)) {
            Authentication auth = getAuthentication(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        
        filterChain.doFilter(request, response);
    }
    
    // 辅助方法...
}
```

---

### 10. 自定义 AuthenticationProvider

#### Spring Boot 3.x
```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, 
                                          AuthenticationProvider authProvider) throws Exception {
        http
            .authenticationProvider(authProvider)
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults());
        
        return http.build();
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
}
```

---

## 📋 常见场景迁移

### 场景 1：RESTful API（无状态）

```java
@Configuration
@EnableWebSecurity
public class RestApiSecurityConfig {
    
    @Bean
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable())
            .httpBasic(Customizer.withDefaults());
        
        return http.build();
    }
}
```

---

### 场景 2：传统 Web 应用（有状态）

```java
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    
    @Bean
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/home", "/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard")
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .rememberMe(remember -> remember
                .key("uniqueAndSecret")
                .tokenValiditySeconds(86400)
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(true)
            );
        
        return http.build();
    }
}
```

---

### 场景 3：OAuth2 登录

```java
@Configuration
@EnableWebSecurity
public class OAuth2SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login/**", "/error").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard")
                .failureUrl("/login?error=true")
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            );
        
        return http.build();
    }
}
```

**application.yml**：
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - email
              - profile
          github:
            client-id: ${GITHUB_CLIENT_ID}
            client-secret: ${GITHUB_CLIENT_SECRET}
            scope:
              - user:email
              - read:user
```

---

## ⚠️ 常见问题

### 问题 1：编译错误 - WebSecurityConfigurerAdapter 不存在

**错误信息**：
```
cannot find symbol: class WebSecurityConfigurerAdapter
```

**解决方案**：
移除继承，使用 `@Bean` 方法返回 `SecurityFilterChain`

---

### 问题 2：authorizeRequests() 已废弃

**警告信息**：
```
authorizeRequests() is deprecated
```

**解决方案**：
```java
// ❌ 废弃
http.authorizeRequests()

// ✅ 使用新方法
http.authorizeHttpRequests()
```

---

### 问题 3：antMatchers() 不存在

**错误信息**：
```
cannot find symbol: method antMatchers(String)
```

**解决方案**：
```java
// ❌ Spring Boot 2.x
.antMatchers("/api/**").permitAll()

// ✅ Spring Boot 3.x
.requestMatchers("/api/**").permitAll()
```

---

## ✅ 迁移检查清单

### 配置类
- [ ] 移除 `WebSecurityConfigurerAdapter` 继承
- [ ] 使用 `@Bean SecurityFilterChain` 方法
- [ ] `authorizeRequests()` → `authorizeHttpRequests()`
- [ ] `antMatchers()` → `requestMatchers()`
- [ ] 使用 Lambda DSL 配置风格

### 方法安全
- [ ] `@EnableGlobalMethodSecurity` → `@EnableMethodSecurity`
- [ ] 移除 `GlobalMethodSecurityConfiguration` 继承

### 用户认证
- [ ] 使用 `UserDetailsService` Bean
- [ ] 配置 `PasswordEncoder` Bean
- [ ] 移除 `configure(AuthenticationManagerBuilder)` 方法

### 测试
- [ ] 所有安全测试通过
- [ ] 登录/登出功能正常
- [ ] 权限控制正确
- [ ] API 认证正常

---

**下一步**：查看 [配置属性迁移对照表](./06-配置属性迁移对照表.md)，了解配置文件的变更。

