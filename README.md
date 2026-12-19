# 家家罐 Android 工程源码包（已接入原生 SQLite）

此工程已内置你最新修改过的网页原型（`app/src/main/assets/index.html`）以及原生 Android **SQLite** 数据库（`JiaJiaGuanDbHelper.java`，数据库文件：`jiajiaguan.db`）。

## 数据表结构（SQLite）
- `app_meta`：家庭名称、当前角色、月收入、发薪轮次、个人自由罐预留额等元数据
- `jars`：家庭四罐（日常固定、心愿成长、安全成长、共享感恩）余额、预算、占比与支出
- `wishes`：家庭与孩子心愿罐、当前金额、目标金额与参与成员 JSON
- `tasks`：家务打卡与省钱挑战、完成状态与核验状态
- `member_state`：孩子端与长辈端状态（零花钱、心愿星、配比比例、生活费到账等）
- `activities`：实时家庭动态记录
- `portfolio_holdings`：家庭理财与模拟股票持仓（代码、名称、资产类型、风险等级、演示价、涨跌幅、份额与持仓成本）

## 运行机制
- **在 Android APK 内**：通过 `window.NativeSQLite` 桥接，所有记账、发薪、投喂与打卡都会以事务方式实时写入本地 `jiajiaguan.db`，杀后台或重启手机数据不丢失。
- **在浏览器预览中**：自动回退到浏览器 `localStorage` 本地缓存，并支持底部「导出备份 JSON」与「重置演示数据」。

## 如何生成 APK
### 方式一：GitHub Actions 云端一键出包（无需安装 Android Studio）
1. 在 GitHub 新建一个仓库并上传解压后的全部文件（确保包含 `.github/workflows/build-apk.yml`）。
2. 在仓库 **Actions** 页面等待 `Build Android APK` 完成，从 **Artifacts** 下载 `jiajiaguan-debug-apk`。

### 方式二：Android Studio 本地打包
1. 用 Android Studio 打开解压后的工程目录并等待 Gradle Sync 完成。
2. 点击 **Build → Build Bundle(s) / APK(s) → Build APK(s)**，在 `app/build/outputs/apk/debug/app-debug.apk` 获取安装包。
