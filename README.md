# eSIM 管家 Android App 源码（支持 GitHub 云端自动打包 APK）

无需在本地安装 Android Studio，只需上传到 GitHub 即可免费自动生成 `.apk` 安装包：

## 3 步拿到 `.apk` 安装包
1. 登录 [GitHub](https://github.com)，点击右上角 **`+`** -> **`New repository`**，创建一个新仓库（例如 `esim-tracker`）。
2. 将本压缩包**解压后的所有文件**（注意包含隐藏文件夹 `.github`）上传到该仓库并提交（Commit）。
3. 打开仓库顶部的 **`Actions`** 标签页，等待约 2～3 分钟，点击最新的 **`Build Android APK`** 构建记录，在页面底部的 **`Artifacts`** 区域下载 **`esim-tracker-apk`**，解压后里面的 `app-debug.apk` 就是安卓安装包！

## 功能特性
- 完整保留 eSIM 到期时间记录、倒计时预警、一键续期、ICCID 复制与 JSON 备份导入导出。
- 内置安卓后台定时任务（每 12 小时自动检查一次），即使关闭 App，到期前也会自动发送系统通知提醒。
