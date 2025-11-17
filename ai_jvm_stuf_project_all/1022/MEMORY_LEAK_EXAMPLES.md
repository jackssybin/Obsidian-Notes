# 💻 内存泄漏代码示例 - 可直接运行

## 示例1：集合类内存泄漏

### 问题代码
```java
import java.util.*;

public class CollectionMemoryLeak {
    static List<byte[]> list = new ArrayList<>();
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始添加数据...");
        
        for (int i = 0; i < 1000000; i++) {
            byte[] data = new byte[1024 * 100];  // 100KB
            list.add(data);
            
            if (i % 10000 == 0) {
                System.out.println("已添加: " + i + " 个对象");
                System.out.println("List大小: " + list.size());
                Thread.sleep(100);
            }
        }
    }
}
```

**运行命令**：
```bash
javac CollectionMemoryLeak.java
java -Xms512m -Xmx512m -XX:+PrintGCDetails CollectionMemoryLeak
```

**观察**：
- 内存持续增长
- Full GC频率增加
- 最终OOM

### 修复代码
```java
import com.google.common.cache.*;
import java.util.concurrent.TimeUnit;

public class CollectionMemoryLeakFixed {
    static Cache<Integer, byte[]> cache = CacheBuilder.newBuilder()
        .maximumSize(10000)
        .expireAfterWrite(1, TimeUnit.MINUTES)
        .build();
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始添加数据...");
        
        for (int i = 0; i < 1000000; i++) {
            byte[] data = new byte[1024 * 100];  // 100KB
            cache.put(i, data);
            
            if (i % 10000 == 0) {
                System.out.println("已添加: " + i + " 个对象");
                System.out.println("Cache大小: " + cache.size());
                Thread.sleep(100);
            }
        }
    }
}
```

---

## 示例2：监听器内存泄漏

### 问题代码
```java
import java.util.*;

public class ListenerMemoryLeak {
    static List<EventListener> listeners = new ArrayList<>();
    
    public static void registerListener(EventListener listener) {
        listeners.add(listener);
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始注册监听器...");
        
        for (int i = 0; i < 100000; i++) {
            EventListener listener = new EventListener() {
                byte[] data = new byte[1024 * 10];  // 10KB
                
                @Override
                public void onEvent(String event) {
                    System.out.println("Event: " + event);
                }
            };
            
            registerListener(listener);
            
            if (i % 10000 == 0) {
                System.out.println("已注册: " + i + " 个监听器");
                System.out.println("监听器数量: " + listeners.size());
            }
        }
    }
}

interface EventListener {
    void onEvent(String event);
}
```

### 修复代码
```java
import java.util.*;
import java.lang.ref.WeakReference;

public class ListenerMemoryLeakFixed {
    static List<WeakReference<EventListener>> listeners = new ArrayList<>();
    
    public static void registerListener(EventListener listener) {
        listeners.add(new WeakReference<>(listener));
    }
    
    public static void unregisterListener(EventListener listener) {
        listeners.removeIf(ref -> ref.get() == listener);
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始注册监听器...");
        
        for (int i = 0; i < 100000; i++) {
            EventListener listener = new EventListener() {
                byte[] data = new byte[1024 * 10];  // 10KB
                
                @Override
                public void onEvent(String event) {
                    System.out.println("Event: " + event);
                }
            };
            
            registerListener(listener);
            
            if (i % 10000 == 0) {
                System.out.println("已注册: " + i + " 个监听器");
                System.out.println("监听器数量: " + listeners.size());
            }
        }
    }
}

interface EventListener {
    void onEvent(String event);
}
```

---

## 示例3：静态变量内存泄漏

### 问题代码
```java
import java.util.*;

public class StaticMemoryLeak {
    static Map<String, byte[]> config = new HashMap<>();
    
    public static void loadConfig(String key, byte[] value) {
        config.put(key, value);
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始加载配置...");
        
        for (int i = 0; i < 100000; i++) {
            byte[] data = new byte[1024 * 10];  // 10KB
            loadConfig("key_" + i, data);
            
            if (i % 10000 == 0) {
                System.out.println("已加载: " + i + " 个配置");
                System.out.println("配置数量: " + config.size());
            }
        }
    }
}
```

### 修复代码
```java
import java.util.*;

public class StaticMemoryLeakFixed {
    Map<String, byte[]> config = new HashMap<>();
    
    public void loadConfig(String key, byte[] value) {
        config.put(key, value);
    }
    
    public void cleanup() {
        config.clear();
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始加载配置...");
        
        StaticMemoryLeakFixed manager = new StaticMemoryLeakFixed();
        
        for (int i = 0; i < 100000; i++) {
            byte[] data = new byte[1024 * 10];  // 10KB
            manager.loadConfig("key_" + i, data);
            
            if (i % 10000 == 0) {
                System.out.println("已加载: " + i + " 个配置");
                System.out.println("配置数量: " + manager.config.size());
            }
        }
        
        manager.cleanup();
    }
}
```

---

## 示例4：线程内存泄漏

### 问题代码
```java
public class ThreadMemoryLeak {
    static List<Thread> threads = new ArrayList<>();
    
    public static void startThread() {
        Thread thread = new Thread(() -> {
            byte[] data = new byte[1024 * 100];  // 100KB
            
            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        
        thread.start();
        threads.add(thread);
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始启动线程...");
        
        for (int i = 0; i < 1000; i++) {
            startThread();
            
            if (i % 100 == 0) {
                System.out.println("已启动: " + i + " 个线程");
                System.out.println("线程数量: " + threads.size());
            }
        }
    }
}
```

### 修复代码
```java
import java.util.concurrent.*;

public class ThreadMemoryLeakFixed {
    ExecutorService executor = Executors.newFixedThreadPool(10);
    
    public void startTask() {
        executor.submit(() -> {
            byte[] data = new byte[1024 * 100];  // 100KB
            
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
    
    public void shutdown() {
        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
    
    public static void main(String[] args) throws Exception {
        System.out.println("开始启动任务...");
        
        ThreadMemoryLeakFixed manager = new ThreadMemoryLeakFixed();
        
        for (int i = 0; i < 1000; i++) {
            manager.startTask();
            
            if (i % 100 == 0) {
                System.out.println("已启动: " + i + " 个任务");
            }
        }
        
        manager.shutdown();
    }
}
```

---

## 示例5：资源未关闭

### 问题代码
```java
import java.io.*;

public class ResourceLeak {
    public static void readFile(String filename) throws Exception {
        FileInputStream fis = new FileInputStream(filename);
        byte[] data = new byte[1024];
        fis.read(data);
        // 没有关闭！
    }
    
    public static void main(String[] args) throws Exception {
        for (int i = 0; i < 10000; i++) {
            readFile("test.txt");
            
            if (i % 1000 == 0) {
                System.out.println("已读取: " + i + " 次");
            }
        }
    }
}
```

### 修复代码
```java
import java.io.*;

public class ResourceLeakFixed {
    public static void readFile(String filename) throws Exception {
        try (FileInputStream fis = new FileInputStream(filename)) {
            byte[] data = new byte[1024];
            fis.read(data);
        }  // 自动关闭
    }
    
    public static void main(String[] args) throws Exception {
        for (int i = 0; i < 10000; i++) {
            readFile("test.txt");
            
            if (i % 1000 == 0) {
                System.out.println("已读取: " + i + " 次");
            }
        }
    }
}
```

---

## 诊断命令

### 运行并监控
```bash
# 1. 编译
javac CollectionMemoryLeak.java

# 2. 运行并监控
java -Xms512m -Xmx512m \
     -XX:+PrintGCDetails \
     -XX:+PrintGCDateStamps \
     -Xloggc:gc.log \
     CollectionMemoryLeak

# 3. 在另一个终端监控
jstat -gc -h10 <pid> 1000

# 4. 生成堆转储
jmap -dump:live,format=b,file=heap.bin <pid>

# 5. 分析堆转储
jhat heap.bin
# 访问 http://localhost:7000
```

---

**最后更新**：2025-10-22

