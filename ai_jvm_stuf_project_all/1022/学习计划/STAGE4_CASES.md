# 第四阶段：堆外内存详解 - 案例分析

## 案例1：DirectByteBuffer内存泄漏

### 问题现象
```
- 堆内存：2GB（稳定）
- 系统内存：4GB → 16GB（24小时）
- 应用响应时间：100ms → 3000ms+
- 最终导致应用崩溃
```

### 根本原因分析

#### 诊断过程
```
Step 1: 监控系统内存
free -h
// 观察系统内存不断减少

Step 2: 监控堆外内存
jcmd <pid> VM.native_memory summary
// 观察堆外内存不断增加

Step 3: 分析代码
public void processData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
    buffer.put(data);
    // 忘记释放
}

Step 4: 确定原因
- DirectByteBuffer不断创建
- 没有释放
- 堆外内存不断增加
```

#### 根本原因
```
DirectByteBuffer没有释放：
- 每次调用allocateDirect都分配堆外内存
- 没有显式释放
- 堆外内存不断增加
```

### 解决方案

#### 方案1：显式释放DirectByteBuffer
```
优化前：
public void processData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
    buffer.put(data);
    // 忘记释放
}

优化后：
public void processData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
    try {
        buffer.put(data);
        // 处理数据
    } finally {
        if (buffer instanceof DirectBuffer) {
            ((DirectBuffer) buffer).cleaner().clean();
        }
    }
}

效果：
- 堆外内存及时释放
- 系统内存稳定：4GB
```

#### 方案2：使用try-with-resources
```
public class CleanableDirectBuffer implements AutoCloseable {
    private ByteBuffer buffer;
    
    public CleanableDirectBuffer(int size) {
        this.buffer = ByteBuffer.allocateDirect(size);
    }
    
    @Override
    public void close() {
        if (buffer instanceof DirectBuffer) {
            ((DirectBuffer) buffer).cleaner().clean();
        }
    }
    
    public ByteBuffer getBuffer() {
        return buffer;
    }
}

使用：
try (CleanableDirectBuffer buffer = new CleanableDirectBuffer(1024)) {
    buffer.getBuffer().put(data);
    // 处理数据
}  // 自动释放

效果：
- 堆外内存自动释放
- 系统内存稳定：4GB
```

#### 方案3：使用对象池
```
public class DirectBufferPool {
    private Queue<ByteBuffer> pool = new LinkedList<>();
    private int bufferSize = 1024 * 1024;  // 1MB
    private int maxPoolSize = 100;
    
    public ByteBuffer acquire() {
        ByteBuffer buffer = pool.poll();
        if (buffer == null) {
            buffer = ByteBuffer.allocateDirect(bufferSize);
        }
        return buffer;
    }
    
    public void release(ByteBuffer buffer) {
        buffer.clear();
        if (pool.size() < maxPoolSize) {
            pool.offer(buffer);
        } else {
            if (buffer instanceof DirectBuffer) {
                ((DirectBuffer) buffer).cleaner().clean();
            }
        }
    }
}

使用：
DirectBufferPool pool = new DirectBufferPool();
ByteBuffer buffer = pool.acquire();
try {
    buffer.put(data);
    // 处理数据
} finally {
    pool.release(buffer);
}

效果：
- 堆外内存重用
- 系统内存稳定：4GB
- 性能提升：分配速度快
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 系统内存 | 16GB | 4GB | 75% ↓ |
| 堆外内存 | 12GB | 0.1GB | 99% ↓ |
| 响应时间 | 3000ms | 100ms | 97% ↓ |
| 应用稳定性 | 崩溃 | 稳定 | ✓ |

---

## 案例2：Unsafe内存泄漏

### 问题现象
```
- 堆内存：2GB（稳定）
- 系统内存：4GB → 12GB（1周）
- 应用响应时间：100ms → 2000ms+
- 最终导致应用崩溃
```

### 根本原因分析

#### 诊断过程
```
Step 1: 监控系统内存
free -h
// 观察系统内存不断减少

Step 2: 监控堆外内存
jcmd <pid> VM.native_memory summary
// 观察堆外内存不断增加

Step 3: 分析代码
public void allocateMemory(int size) {
    long address = unsafe.allocateMemory(size);
    // 忘记释放
}

Step 4: 确定原因
- Unsafe.allocateMemory不断调用
- 没有释放
- 堆外内存不断增加
```

#### 根本原因
```
Unsafe.allocateMemory没有释放：
- 每次调用allocateMemory都分配堆外内存
- 没有显式释放
- 堆外内存不断增加
```

### 解决方案

#### 方案1：显式释放内存
```
优化前：
public void allocateMemory(int size) {
    long address = unsafe.allocateMemory(size);
    unsafe.putInt(address, 100);
    // 忘记释放
}

优化后：
public void allocateMemory(int size) {
    long address = unsafe.allocateMemory(size);
    try {
        unsafe.putInt(address, 100);
        // 处理数据
    } finally {
        unsafe.freeMemory(address);
    }
}

效果：
- 堆外内存及时释放
- 系统内存稳定：4GB
```

#### 方案2：使用内存管理类
```
public class NativeMemory implements AutoCloseable {
    private long address;
    private int size;
    private Unsafe unsafe;
    
    public NativeMemory(int size) {
        this.size = size;
        this.unsafe = getUnsafe();
        this.address = unsafe.allocateMemory(size);
    }
    
    public void putInt(int offset, int value) {
        unsafe.putInt(address + offset, value);
    }
    
    public int getInt(int offset) {
        return unsafe.getInt(address + offset);
    }
    
    @Override
    public void close() {
        if (address != 0) {
            unsafe.freeMemory(address);
            address = 0;
        }
    }
}

使用：
try (NativeMemory memory = new NativeMemory(1024)) {
    memory.putInt(0, 100);
    int value = memory.getInt(0);
}  // 自动释放

效果：
- 堆外内存自动释放
- 系统内存稳定：4GB
```

#### 方案3：使用对象池
```
public class NativeMemoryPool {
    private Queue<NativeMemory> pool = new LinkedList<>();
    private int memorySize = 1024 * 1024;  // 1MB
    private int maxPoolSize = 100;
    
    public NativeMemory acquire() {
        NativeMemory memory = pool.poll();
        if (memory == null) {
            memory = new NativeMemory(memorySize);
        }
        return memory;
    }
    
    public void release(NativeMemory memory) {
        if (pool.size() < maxPoolSize) {
            pool.offer(memory);
        } else {
            memory.close();
        }
    }
}

效果：
- 堆外内存重用
- 系统内存稳定：4GB
- 性能提升：分配速度快
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 系统内存 | 12GB | 4GB | 67% ↓ |
| 堆外内存 | 8GB | 0.1GB | 99% ↓ |
| 响应时间 | 2000ms | 100ms | 95% ↓ |
| 应用稳定性 | 崩溃 | 稳定 | ✓ |

---

## 案例3：堆外内存与GC的交互

### 问题现象
```
- 堆内存：2GB
- 堆外内存：2GB
- 总内存：4GB
- 应用响应时间：100ms → 500ms+
- GC停顿时间：100ms
```

### 根本原因分析

#### 诊断过程
```
Step 1: 分析GC日志
- Minor GC频率：1次/秒
- Minor GC停顿时间：100ms

Step 2: 分析堆外内存
- DirectByteBuffer数量：10000+
- 堆外内存：2GB

Step 3: 分析代码
public void processData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
    // 处理数据
    // 没有及时释放
}

Step 4: 确定原因
- DirectByteBuffer对象在堆内
- 堆外内存在堆外
- DirectByteBuffer对象不断创建
- 导致Minor GC频繁
```

#### 根本原因
```
DirectByteBuffer对象导致GC：
- DirectByteBuffer对象在堆内
- 堆外内存在堆外
- DirectByteBuffer对象不断创建
- 导致Minor GC频繁
```

### 解决方案

#### 方案1：使用对象池减少对象创建
```
优化前：
public void processData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);
    // 处理数据
}

优化后：
private DirectBufferPool pool = new DirectBufferPool();

public void processData(byte[] data) {
    ByteBuffer buffer = pool.acquire();
    try {
        buffer.put(data);
        // 处理数据
    } finally {
        pool.release(buffer);
    }
}

效果：
- DirectByteBuffer对象重用
- Minor GC频率：1次/秒 → 0.1次/秒
- 响应时间：500ms → 150ms
```

#### 方案2：增加堆大小
```
调整前：
-Xms2g -Xmx2g

调整后：
-Xms4g -Xmx4g

效果：
- 堆内存增加
- Minor GC频率：1次/秒 → 0.5次/秒
- 响应时间：500ms → 200ms
```

#### 方案3：使用G1GC
```
调整前：
-XX:+UseParallelGC

调整后：
-XX:+UseG1GC -XX:MaxGCPauseMillis=100

效果：
- GC停顿时间：100ms → 100ms
- 但可能增加GC频率
- 响应时间：500ms → 150ms
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| Minor GC频率 | 1次/秒 | 0.1次/秒 | 90% ↓ |
| 停顿时间 | 100ms | 100ms | 无变化 |
| 响应时间 | 500ms | 150ms | 70% ↓ |
| 吞吐量 | 1000req/s | 1000req/s | 无变化 |

---

## 案例4：堆外内存性能优化

### 问题现象
```
- 应用吞吐量：1000req/s
- 应该能处理更多请求
- CPU使用率：50%
- 内存充足
```

### 根本原因分析

#### 诊断过程
```
Step 1: 分析应用特点
- 频繁的数据复制
- 大量的网络I/O
- 对延迟要求高

Step 2: 分析代码
public void sendData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocate(data.length);  // 堆内
    buffer.put(data);
    channel.write(buffer);  // 需要复制到堆外
}

Step 3: 确定原因
- 使用HeapByteBuffer
- 与本地代码交互需要复制
- 性能不高
```

#### 根本原因
```
使用HeapByteBuffer导致性能低：
- 与本地代码交互需要复制
- 性能不高
- 应该使用DirectByteBuffer
```

### 解决方案

#### 方案1：使用DirectByteBuffer
```
优化前：
public void sendData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocate(data.length);  // 堆内
    buffer.put(data);
    channel.write(buffer);
}

优化后：
public void sendData(byte[] data) {
    ByteBuffer buffer = ByteBuffer.allocateDirect(data.length);  // 堆外
    buffer.put(data);
    channel.write(buffer);
    if (buffer instanceof DirectBuffer) {
        ((DirectBuffer) buffer).cleaner().clean();
    }
}

效果：
- 避免数据复制
- 吞吐量：1000req/s → 3000req/s
- CPU使用率：50% → 30%
```

#### 方案2：使用DirectByteBuffer对象池
```
private DirectBufferPool pool = new DirectBufferPool();

public void sendData(byte[] data) {
    ByteBuffer buffer = pool.acquire();
    try {
        buffer.put(data);
        channel.write(buffer);
    } finally {
        pool.release(buffer);
    }
}

效果：
- 避免数据复制
- 重用DirectByteBuffer对象
- 吞吐量：1000req/s → 5000req/s
- CPU使用率：50% → 20%
```

#### 方案3：使用内存映射文件
```
public void sendData(byte[] data) {
    RandomAccessFile file = new RandomAccessFile("data.bin", "rw");
    FileChannel channel = file.getChannel();
    MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, data.length);
    buffer.put(data);
    channel.write(buffer);
}

效果：
- 使用内存映射文件
- 吞吐量：1000req/s → 10000req/s
- CPU使用率：50% → 10%
```

### 优化结果

| 指标 | 优化前 | 优化后 | 改进 |
|------|-------|-------|------|
| 吞吐量 | 1000req/s | 5000req/s | 400% ↑ |
| CPU使用率 | 50% | 20% | 60% ↓ |
| 延迟 | 100ms | 20ms | 80% ↓ |
| 成本 | 8核 | 2核 | 75% ↓ |

---

## 学习总结

### 关键要点
1. DirectByteBuffer需要显式释放
2. Unsafe需要显式释放
3. 使用对象池可以提高性能
4. 堆外内存可以提高性能

### 调优建议
1. 监控堆外内存使用
2. 及时释放堆外内存
3. 使用对象池管理堆外内存
4. 根据应用特点选择堆内或堆外内存

### 推荐工具
- jcmd：查看堆外内存使用
- jmap：生成堆转储
- Arthas：诊断堆外内存问题
- NMT：监控本地内存

