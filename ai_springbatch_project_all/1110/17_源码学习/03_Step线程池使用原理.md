# Step 线程池使用原理

深入理解 Spring Batch 中 Step 的线程池使用机制。

## 📚 学习目标

- ✅ 理解线程池的创建和配置
- ✅ 掌握线程池的任务提交
- ✅ 理解线程池的线程管理
- ✅ 掌握线程池的性能优化
- ✅ 理解线程池的监控

## 🏗️ 线程池架构

### 线程池的组成

```
ThreadPoolTaskExecutor
    ├─ CorePoolSize（核心线程数）
    ├─ MaxPoolSize（最大线程数）
    ├─ QueueCapacity（队列容量）
    ├─ KeepAliveTime（线程空闲时间）
    ├─ ThreadFactory（线程工厂）
    └─ RejectedExecutionHandler（拒绝策略）
```

## 🔑 关键类分析

### 1. ThreadPoolTaskExecutor

**源码位置**：`org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor`

```java
public class ThreadPoolTaskExecutor extends ExecutorConfigurationSupport 
        implements AsyncListenableTaskExecutor, SchedulingTaskExecutor {
    
    private int corePoolSize = 1;
    private int maxPoolSize = Integer.MAX_VALUE;
    private int queueCapacity = Integer.MAX_VALUE;
    private long keepAliveSeconds = 60;
    private boolean allowCoreThreadTimeOut = false;
    private boolean waitForTasksToCompleteOnShutdown = false;
    private int awaitTerminationSeconds = 0;
    private String threadNamePrefix;
    private RejectedExecutionHandler rejectedExecutionHandler;
    private ThreadFactory threadFactory;
    
    @Override
    public void execute(Runnable task) {
        Executor executor = getThreadPoolExecutor();
        try {
            executor.execute(task);
        } catch (RejectedExecutionException ex) {
            throw new TaskRejectedException(
                "Executor [" + executor + "] did not accept task: " + task, ex);
        }
    }
    
    @Override
    public <T> Future<T> submit(Callable<T> task) {
        ExecutorService executor = getThreadPoolExecutor();
        try {
            return executor.submit(task);
        } catch (RejectedExecutionException ex) {
            throw new TaskRejectedException(
                "Executor [" + executor + "] did not accept task: " + task, ex);
        }
    }
    
    protected ExecutorService initializeExecutor(
            ThreadFactory threadFactory, RejectedExecutionHandler rejectedExecutionHandler) {
        
        BlockingQueue<Runnable> queue = createQueue(this.queueCapacity);
        
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            this.corePoolSize,
            this.maxPoolSize,
            this.keepAliveSeconds,
            TimeUnit.SECONDS,
            queue,
            threadFactory,
            rejectedExecutionHandler
        );
        
        if (this.allowCoreThreadTimeOut) {
            executor.allowCoreThreadTimeOut(true);
        }
        
        return executor;
    }
}
```

### 2. ThreadPoolExecutor

**源码位置**：`java.util.concurrent.ThreadPoolExecutor`

```java
public class ThreadPoolExecutor extends AbstractExecutorService {
    
    private final BlockingQueue<Runnable> workQueue;
    private final ReentrantLock mainLock = new ReentrantLock();
    private final HashSet<Worker> workers = new HashSet<Worker>();
    private final Condition termination = mainLock.newCondition();
    
    private volatile int corePoolSize;
    private volatile int maximumPoolSize;
    private volatile long keepAliveTime;
    private volatile RejectedExecutionHandler handler;
    private volatile ThreadFactory threadFactory;
    
    public ThreadPoolExecutor(int corePoolSize,
                              int maximumPoolSize,
                              long keepAliveTime,
                              TimeUnit unit,
                              BlockingQueue<Runnable> workQueue,
                              ThreadFactory threadFactory,
                              RejectedExecutionHandler handler) {
        // 初始化线程池
    }
    
    @Override
    public void execute(Runnable command) {
        if (command == null)
            throw new NullPointerException();
        
        int c = ctl.get();
        
        // 1. 如果当前线程数 < 核心线程数，创建新线程
        if (workerCountOf(c) < corePoolSize) {
            if (addWorker(command, true))
                return;
            c = ctl.get();
        }
        
        // 2. 如果任务队列未满，将任务加入队列
        if (isRunning(c) && workQueue.offer(command)) {
            int recheck = ctl.get();
            if (!isRunning(recheck) && remove(command))
                reject(command);
            else if (workerCountOf(recheck) == 0)
                addWorker(null, false);
        }
        
        // 3. 如果队列已满，创建新线程（直到达到最大线程数）
        else if (!addWorker(command, false))
            reject(command);
    }
    
    private boolean addWorker(Runnable firstTask, boolean core) {
        // 创建新的 Worker 线程
        Worker w = new Worker(firstTask);
        Thread t = threadFactory.newThread(w);
        if (t != null) {
            workers.add(w);
            t.start();
            return true;
        }
        return false;
    }
}
```

### 3. BlockingQueue

**源码位置**：`java.util.concurrent.BlockingQueue`

```java
public interface BlockingQueue<E> extends Queue<E> {
    
    /**
     * 将元素加入队列，如果队列满则阻塞
     */
    void put(E e) throws InterruptedException;
    
    /**
     * 将元素加入队列，如果队列满则返回 false
     */
    boolean offer(E e);
    
    /**
     * 从队列取出元素，如果队列空则阻塞
     */
    E take() throws InterruptedException;
    
    /**
     * 从队列取出元素，如果队列空则返回 null
     */
    E poll();
}
```

## 💻 线程池配置示例

### 1. 基本配置

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数
        executor.setCorePoolSize(5);
        
        // 最大线程数
        executor.setMaxPoolSize(10);
        
        // 队列容量
        executor.setQueueCapacity(100);
        
        // 线程空闲时间（秒）
        executor.setKeepAliveSeconds(60);
        
        // 线程名前缀
        executor.setThreadNamePrefix("batch-");
        
        // 初始化
        executor.initialize();
        
        return executor;
    }
}
```

### 2. 高级配置

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public TaskExecutor advancedTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("batch-");
        
        // 允许核心线程超时
        executor.setAllowCoreThreadTimeOut(true);
        
        // 关闭时等待任务完成
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待终止的秒数
        executor.setAwaitTerminationSeconds(60);
        
        // 拒绝策略
        executor.setRejectedExecutionHandler(
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        
        executor.initialize();
        
        return executor;
    }
}
```

### 3. 自定义线程工厂

```java
@Configuration
public class BatchConfiguration {
    
    @Bean
    public TaskExecutor customTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        
        // 自定义线程工厂
        executor.setThreadFactory(new ThreadFactory() {
            private final AtomicInteger count = new AtomicInteger(0);
            
            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r);
                thread.setName("batch-" + count.incrementAndGet());
                thread.setDaemon(false);
                thread.setPriority(Thread.NORM_PRIORITY);
                return thread;
            }
        });
        
        executor.initialize();
        
        return executor;
    }
}
```

## 🔄 线程池执行流程

### 任务提交流程

```
execute(Runnable task)
    ↓
当前线程数 < 核心线程数？
    ├─ 是 → 创建新线程执行任务
    └─ 否 → 继续
    ↓
任务队列未满？
    ├─ 是 → 将任务加入队列
    └─ 否 → 继续
    ↓
当前线程数 < 最大线程数？
    ├─ 是 → 创建新线程执行任务
    └─ 否 → 继续
    ↓
执行拒绝策略
```

### 线程生命周期

```
创建线程
    ↓
执行任务
    ↓
任务完成
    ↓
等待新任务（KeepAliveTime）
    ↓
超时？
    ├─ 是 → 销毁线程
    └─ 否 → 继续等待
```

## 🛡️ 拒绝策略

### 1. AbortPolicy（默认）

```java
executor.setRejectedExecutionHandler(
    new ThreadPoolExecutor.AbortPolicy()
);

// 抛出 RejectedExecutionException
```

### 2. CallerRunsPolicy

```java
executor.setRejectedExecutionHandler(
    new ThreadPoolExecutor.CallerRunsPolicy()
);

// 由调用线程执行任务
```

### 3. DiscardPolicy

```java
executor.setRejectedExecutionHandler(
    new ThreadPoolExecutor.DiscardPolicy()
);

// 丢弃任务
```

### 4. DiscardOldestPolicy

```java
executor.setRejectedExecutionHandler(
    new ThreadPoolExecutor.DiscardOldestPolicy()
);

// 丢弃最旧的任务
```

## 📊 线程池监控

### 1. 基本监控

```java
@Component
public class ThreadPoolMonitor {
    
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    
    @Scheduled(fixedRate = 5000)
    public void monitor() {
        ThreadPoolExecutor executor = taskExecutor.getThreadPoolExecutor();
        
        System.out.println("=== Thread Pool Status ===");
        System.out.println("Core Pool Size: " + executor.getCorePoolSize());
        System.out.println("Max Pool Size: " + executor.getMaximumPoolSize());
        System.out.println("Current Pool Size: " + executor.getPoolSize());
        System.out.println("Active Threads: " + executor.getActiveCount());
        System.out.println("Queue Size: " + executor.getQueue().size());
        System.out.println("Completed Tasks: " + executor.getCompletedTaskCount());
        System.out.println("Total Tasks: " + executor.getTaskCount());
    }
}
```

### 2. 详细监控

```java
@Component
public class DetailedThreadPoolMonitor {
    
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    
    @Scheduled(fixedRate = 10000)
    public void detailedMonitor() {
        ThreadPoolExecutor executor = taskExecutor.getThreadPoolExecutor();
        
        int corePoolSize = executor.getCorePoolSize();
        int maxPoolSize = executor.getMaximumPoolSize();
        int currentPoolSize = executor.getPoolSize();
        int activeCount = executor.getActiveCount();
        int queueSize = executor.getQueue().size();
        long completedTasks = executor.getCompletedTaskCount();
        long totalTasks = executor.getTaskCount();
        
        // 计算利用率
        double utilizationRate = (double) activeCount / currentPoolSize * 100;
        
        // 计算队列使用率
        double queueUsageRate = (double) queueSize / 100 * 100;
        
        System.out.println("=== Detailed Thread Pool Status ===");
        System.out.println("Pool Size: " + currentPoolSize + 
                          " (Core: " + corePoolSize + ", Max: " + maxPoolSize + ")");
        System.out.println("Active Threads: " + activeCount + 
                          " (Utilization: " + String.format("%.2f%%", utilizationRate) + ")");
        System.out.println("Queue: " + queueSize + 
                          " (Usage: " + String.format("%.2f%%", queueUsageRate) + ")");
        System.out.println("Tasks: " + completedTasks + "/" + totalTasks);
    }
}
```

## 💡 性能优化建议

### 1. 合理设置核心线程数

```java
// CPU 密集型任务
int corePoolSize = Runtime.getRuntime().availableProcessors();

// I/O 密集型任务
int corePoolSize = Runtime.getRuntime().availableProcessors() * 2;

// 混合型任务
int corePoolSize = Runtime.getRuntime().availableProcessors() * 1.5;
```

### 2. 合理设置队列容量

```java
// 内存充足，可以设置较大的队列
executor.setQueueCapacity(1000);

// 内存有限，设置较小的队列
executor.setQueueCapacity(100);

// 实时性要求高，设置较小的队列
executor.setQueueCapacity(50);
```

### 3. 合理设置最大线程数

```java
// 最大线程数 = 核心线程数 * 2
executor.setMaxPoolSize(corePoolSize * 2);
```

## 🐛 常见问题

### Q1: 线程池中的线程什么时候会被销毁？

**A**: 当线程空闲时间超过 KeepAliveTime 时，线程会被销毁。

### Q2: 如何确保所有任务都被执行？

**A**: 设置 `setWaitForTasksToCompleteOnShutdown(true)`

### Q3: 如何处理任务被拒绝的情况？

**A**: 使用合适的拒绝策略，或增加队列容量和最大线程数。

## 📚 推荐阅读

- [Java ThreadPoolExecutor 文档](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ThreadPoolExecutor.html)
- [Spring TaskExecutor 文档](https://docs.spring.io/spring-framework/docs/current/reference/html/integration.html#scheduling)

---

**下一章**：[Job 执行流程源码分析](./04_Job执行流程源码分析.md)

**祝你学习愉快！** 🎉

