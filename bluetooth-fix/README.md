# 星桃蓝牙修复 | XingTao Bluetooth Fix

针对 Android 9 / Amlogic T963 / ARM32 的 LSPosed 实验模块。

## 当前版本范围

本版本只尝试修复 Android Framework 的蓝牙硬件特性声明：
- 在 `system_server` 中 hook `SystemConfig.getAvailableFeatures()`
- 如果蓝牙或 BLE 特性缺失，则补入 PackageManager 特性列表
- 输出 `XingTaoBluetoothFix` 日志，便于确认 hook 是否生效

## 重要限制

这不是通用蓝牙驱动修复器。LSPosed 无法补齐缺失的 Bluetooth HAL、内核驱动、固件、GPIO 供电或物理蓝牙芯片。补入 feature 只改变 Framework/PackageManager 的能力声明，不保证 BluetoothManagerService 或硬件协议栈能启动。

## 兼容目标

- Android 9 (API 28)
- ARM32 / armeabi-v7a 设备
- LSPosed 2.2.1，Xposed API 82
- 目标设备：Skyworth Amlogic T963

## 构建

在仓库根目录运行：

```bash
cd bluetooth-fix
gradle --no-daemon assembleDebug
```

APK 输出：`bluetooth-fix/app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions 可手动运行 **Build XingTao Bluetooth Fix**，APK 会作为 workflow artifact 上传。

## 安装与回滚

1. 安装 APK，在 LSPosed 中启用模块。
2. 作用域选择 Android 系统进程（system_server 所在的 Android 包/框架作用域，具体显示名称依管理器版本而异）。
3. 重启电视。
4. 查看 LSPosed 日志或 logcat 中的 `XingTaoBluetoothFix` 标签。
5. 若启动异常，在 LSPosed 中停用模块并重启。

不要同时启用其他会修改 SystemConfig/PackageManager 特性列表的模块。
