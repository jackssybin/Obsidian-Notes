# Windows Docker Desktop 安装指南

## 系统要求

### 硬件要求
- **CPU**: 支持虚拟化的处理器（Intel VT-x 或 AMD-V）
- **内存**: 至少 4GB RAM（推荐 8GB 或更多）
- **磁盘**: 至少 10GB 可用空间

### 操作系统要求
- **Windows 10** (Build 19041 或更高)
- **Windows 11** (任何版本)
- **Pro、Enterprise 或 Education 版本**（Home版本需要特殊配置）

---

## 安装步骤

### 步骤1：检查系统要求

#### 检查Windows版本
```powershell
# 打开PowerShell，运行以下命令
winver
```
记下你的版本号，确保 Build 号 ≥ 19041

#### 检查CPU虚拟化支持
```powershell
# 在PowerShell中运行
Get-ComputerInfo | Select-Object CsProcessors
```

#### 启用Hyper-V（如果未启用）
```powershell
# 以管理员身份运行PowerShell
Enable-WindowsOptionalFeature -Online -FeatureName Microsoft-Hyper-V -All
```
运行后需要重启电脑。

---

### 步骤2：安装WSL 2（推荐）

WSL 2 (Windows Subsystem for Linux 2) 是Docker Desktop的推荐后端。

#### 启用WSL功能
```powershell
# 以管理员身份运行PowerShell
wsl --install
```

#### 安装Linux内核更新包
1. 下载：https://aka.ms/wsl2kernel
2. 运行安装程序

#### 设置WSL 2为默认版本
```powershell
wsl --set-default-version 2
```

---

### 步骤3：下载Docker Desktop

1. 访问 https://www.docker.com/products/docker-desktop
2. 点击 "Download for Windows"
3. 选择合适的版本：
   - **Intel Chip** - 用于Intel处理器
   - **Apple Silicon** - 用于M1/M2 Mac（不适用于Windows）

---

### 步骤4：安装Docker Desktop

1. 双击下载的 `Docker Desktop Installer.exe`
2. 按照安装向导进行：
   - 勾选 "Use WSL 2 instead of Hyper-V"（推荐）
   - 勾选 "Add Docker to the PATH"
   - 点击 "Install"
3. 安装完成后，点击 "Close"
4. **重启电脑**

---

### 步骤5：验证安装

#### 打开Docker Desktop
- 在开始菜单中搜索 "Docker Desktop"
- 点击启动
- 等待Docker Daemon启动（可能需要1-2分钟）

#### 验证Docker命令
```powershell
# 打开PowerShell或CMD
docker --version
docker run hello-world
```

如果看到类似输出，说明安装成功：
```
Hello from Docker!
This message shows that your installation appears to be working correctly.
```

---

## 配置镜像加速（国内用户推荐）

由于Docker Hub在国内访问较慢，建议配置镜像加速。

### 方法1：使用Docker Desktop GUI

1. 打开Docker Desktop
2. 点击右上角设置图标 ⚙️
3. 选择 "Docker Engine"
4. 在JSON配置中添加：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://registry.docker-cn.com",
    "https://mirror.aliyuncs.com"
  ]
}
```

5. 点击 "Apply & Restart"

### 方法2：编辑配置文件

编辑 `%APPDATA%\Docker\daemon.json`：

```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://registry.docker-cn.com"
  ],
  "insecure-registries": [],
  "debug": false,
  "experimental": false
}
```

---

## 常见问题解决

### 问题1：WSL 2 安装失败
**解决方案**：
```powershell
# 检查WSL状态
wsl --list --verbose

# 如果显示WSL 1，升级到WSL 2
wsl --set-version Ubuntu 2
```

### 问题2：Docker启动失败
**解决方案**：
1. 重启Docker Desktop
2. 检查Hyper-V是否启用
3. 查看Docker日志：`%APPDATA%\Docker\log.txt`

### 问题3：镜像拉取超时
**解决方案**：
1. 配置镜像加速（见上文）
2. 检查网络连接
3. 尝试使用VPN

### 问题4：磁盘空间不足
**解决方案**：
```powershell
# 清理未使用的镜像和容器
docker system prune -a

# 查看磁盘使用情况
docker system df
```

---

## Docker Desktop 基本设置

### 资源配置

1. 打开Docker Desktop设置
2. 选择 "Resources"
3. 调整：
   - **CPU**: 分配给Docker的CPU核心数
   - **Memory**: 分配给Docker的内存大小
   - **Disk image size**: 虚拟磁盘大小

**推荐配置**：
- CPU: 4核
- Memory: 4-8GB
- Disk: 50GB

### 启动选项

1. 打开Docker Desktop设置
2. 选择 "General"
3. 勾选 "Start Docker Desktop when you log in"（可选）

---

## 验证完整安装

运行以下命令验证所有组件：

```powershell
# 查看Docker版本
docker version

# 查看Docker信息
docker info

# 运行测试容器
docker run --rm alpine echo "Docker is working!"

# 查看本地镜像
docker images

# 查看运行中的容器
docker ps
```

---

## 下一步

安装完成后，你可以：

1. ✅ 打开 `03_Docker命令教程.md` 学习基本命令
2. ✅ 尝试运行一些官方镜像
3. ✅ 熟悉Docker Desktop的界面

---

## 卸载Docker Desktop

如果需要卸载：

1. 打开 "Control Panel" → "Programs" → "Programs and Features"
2. 找到 "Docker Desktop"
3. 点击 "Uninstall"
4. 按照提示完成卸载

---

## 获取帮助

- [Docker官方安装文档](https://docs.docker.com/desktop/install/windows-install/)
- [Docker社区论坛](https://forums.docker.com)
- [Stack Overflow - Docker标签](https://stackoverflow.com/questions/tagged/docker)

