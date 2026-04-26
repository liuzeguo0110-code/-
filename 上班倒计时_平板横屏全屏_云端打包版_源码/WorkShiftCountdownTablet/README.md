# 上班倒计时 - 平板横屏全屏版

功能：
- 平板横屏全屏显示。
- 倒计时超大字号居中显示。
- 第一次上班时间可选择、可修改。
- 自动按上班 2 小时、休息 8 小时循环。
- 上班前 15 分钟播放提醒音乐。
- 音乐可选择本地音频文件；未选择则使用系统默认闹钟声。
- 提醒音乐循环播放，直到手动关闭。
- 通知栏和 App 内都可以停止提醒。
- 手机/平板重启后自动重新安排下一次提醒。

## 不会配置 Android Studio 怎么办

看文件：`不会配置环境时这样打包APK.txt`。

这个项目已经加入 GitHub Actions 云端打包配置：
`.github/workflows/build-apk.yml`

你把项目上传到 GitHub 后，点 Actions > Build Android APK > Run workflow，就能下载 APK。

## 会用 Android Studio 的话

用 Android Studio 打开本文件夹，执行：
Build > Build Bundle(s) / APK(s) > Build APK(s)

APK 一般在：
app/build/outputs/apk/debug/app-debug.apk
