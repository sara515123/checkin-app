## 解决 "unable to access android sdk add-on list" 问题

这个错误是因为无法访问Google的Android SDK服务器。有以下几种解决方案：

### 方案一：离线安装（推荐，最简单）

1. **取消下载**
   - 在弹出的错误对话框中，点击 **Cancel** 或 **Setup Proxy**
   - 勾选 "Never, and I will continue manually"（永不再试，我将手动设置）
   - 点击 **OK**

2. **继续向导**
   - 系统会跳过SDK更新检查，继续进入安装向导
   - 后续在SDK管理器中再手动配置镜像源

---

### 方案二：配置HTTP代理（如果需要访问在线资源）

1. **点击 Setup Proxy**
2. **配置代理设置**
   - 如果你使用代理软件（如Clash、V2Ray等）：
     - Host: 127.0.0.1
     - Port: 你的代理端口（如 7890、1080 等）
     - 勾选 "HTTP Proxy" 和 "HTTPS Proxy"
   - 如果不确定，先尝试方案一

---

### 方案三：稍后配置国内镜像

先选择"Never"跳过，等安装完成后，在Android Studio中配置国内镜像：

1. 打开 Android Studio
2. 点击 **File** → **Settings**（或按 Ctrl+Alt+S）
3. 找到 **Appearance & Behavior** → **System Settings** → **HTTP Proxy**
4. 配置国内镜像：
   - 勾选 "Manual proxy configuration"
   - Host: `mirrors.cloud.tencent.com` 或 `mirrors.aliyun.com`
   - Port: `80`

---

### 推荐操作步骤：

**现在就做：**
1. 在错误对话框中点击 **Setup Proxy** 或 **Cancel**
2. 选择 **"Never, and I will continue manually"**
3. 勾选此选项
4. 点击 **OK**
5. 继续完成Android Studio的安装和配置

安装完成后，我帮您配置国内的Gradle和Maven镜像源，这样下载依赖就会很快了。

---

**需要我继续帮您配置镜像源吗？安装完成后告诉我，我帮您设置！**
