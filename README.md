# 📱 eSIM 到期时间管家（eSIM Expiration Manager）

![eSIM 到期时间管家](docs/images/banner.jpg)

[![Platform](https://img.shields.io/badge/Platform-Web%20%7C%20Android%20%7C%20fnOS%20NAS-4F46E5?style=flat-square)](#多端运行架构)
[![Carriers](https://img.shields.io/badge/Carriers-130%2B%20Global%20Operators-10B981?style=flat-square)](#核心亮点与功能优势)
[![Build APK](https://img.shields.io/badge/GitHub%20Actions-Auto%20Build%20APK-2563EB?style=flat-square)](#android-apk-自动编译)

一款专为海外电话卡、eSIM 及多卡保号用户打造的**到期提醒与保号成本管理工具**。支持 **纯网页单文件**、**Android 原生 APK（后台自动提醒）** 与 **飞牛 fnOS NAS 原生套件（每日 09:00 推送至钉钉 / 微信）**，帮你告别号码过期被销号、忘记绑了哪些海外账号、算不清多币种保号成本的烦恼。

---

## ✨ 核心亮点与功能优势

### 1. 全球国家/地区与 130+ 运营商智能联动
- **七大洲区号/中英文搜索**：内置全球主要国家及地区区号，支持按区号（如 `852`、`44`、`1`）或中英文名称快速检索，输入手机号 `+区号` 时自动识别地区。
- **运营商随国家自动同步**：切换国家后自动筛选该地区的本地运营商及全球跨境 eSIM 平台（累计收录 **130+ 家**），不再把所有国家的运营商挤在一起。
- **矢量品牌 Logo + 官网图标自适应**：优先加载运营商官方图标，离线或网络受限时自动切换为定制矢量品牌徽章，告别单调的首字母方块。

### 2. 首页信息一目了然，卡类型与用途不再翻找
- **实体卡 / eSIM 清晰区分**：每张卡片顶部直接标注 `eSIM` 或 `实体卡` 徽章，并支持按卡类型关键词搜索过滤。
- **关联账号 / 用途首页直显**：直接在首页卡片展示每张卡绑定的 `Wise`、`港区/美区 Apple ID`、`港卡银行`、`Telegram` 等核心用途，不用点进编辑页就能看清。
- **国内漫游信号参考**：支持记录 **推荐漫游运营商（国内信号）**（`中国移动`、`中国联通`、`中国电信`、`移动/联通双优`、`三网通用`），收验证码前一眼确认哪张网信号最好。
- **一键防窥模式**：顶部开启 **防窥** 后，自动对手机号码和关联账号/用途打码隐藏，截图或外出查看更安全。

### 3. 智能计费周期与央行汇率保号成本核算
- **灵活计费周期与快捷续期**：支持 `每月 (30天)`、`每季 (90天)`、`半年 (180天)`、`每年 (365天)`、**自定义天数** 及 `一次性/不计`；点击 **续期** 直接按该卡的计费周期一键顺延（或自定义天数续期）。
- **16 种币种自动跟随地区**：切换国家/地区时默认币种自动同步（如香港→`HKD`、英国→`GBP`、日本→`JPY`），也支持手动更改。
- **每周同步最新汇率**：每周自动抓取中国外汇交易中心/央行汇率中间价与美元交叉汇率，自动将多币种保号费用折算为 **人民币预估年成本 / 月均成本**。

### 4. 多重到期预警与备份迁移
- 支持自定义 **提前 3 / 7 / 14 / 30 天预警**，卡片进度条与状态徽章（正常 / 即将到期 / 已过期）实时计算。
- 支持一键导出 `.ics` 日历提醒文件导入系统日历，以及 JSON 格式一键导出备份与导入恢复。

---

## 🏗️ 多端运行架构

![多端运行架构](docs/images/architecture.jpg)

| 运行端 | 适用场景 | 核心能力 |
| :--- | :--- | :--- |
| **Web 单文件版** | 电脑 / 手机浏览器随开随用 | 零依赖单 HTML 文件，支持离线使用，数据本地持久化 |
| **Android APK** | 手机端日常查看与本地通知 | 原生 WebView + `WorkManager` 每 12 小时后台静默检查，到期自动弹出系统通知 |
| **飞牛 fnOS NAS (`.fpk`)** | 家庭 NAS 7×24 小时无人值守 | 纯 Python 后端持久化存储，**每天 09:00** 自动检查即将到期/已过期号码并推送至 **钉钉、企业微信、Server酱、PushPlus、Bark、飞书** |

---

## 🚀 Android APK 自动编译

本仓库已配置 `.github/workflows/build-apk.yml`，无需本地配置 Android Studio 环境：

1. Fork 或上传源码到你的 GitHub 仓库后，进入 **Actions** 页面。
2. 每次提交代码（或手动点击 **Run workflow**），云端会自动编译生成安装包。
3. 编译完成后，在对应工作流详情页底部的 **Artifacts** 中下载 `app-debug.apk` 安装即可。
4. 后续仅需更新网页功能时，只需替换仓库中的 `app/src/main/assets/esim_tracker.html` 并提交，即可自动打包新版 APK。

---

## 📂 目录结构

```text
├── .github/workflows/build-apk.yml   # GitHub Actions 自动构建 APK 工作流
├── docs/images/                      # README 展示图与架构图
├── app/src/main/
│   ├── assets/esim_tracker.html      # 核心前端页面（与 Web/NAS 版同源）
│   └── java/com/esim/tracker/
│       ├── MainActivity.kt           # WebView 容器与 JS 桥接
│       └── ExpiryCheckWorker.kt      # WorkManager 12 小时后台到期检查与通知
├── build.gradle.kts
└── settings.gradle.kts
```
