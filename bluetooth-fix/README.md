# 星桃蓝牙修复 | XingTao Bluetooth Fix

Android 9 / Amlogic T963 / ARM32 / LSPosed 2.2.1。

## v1.1：安全诊断版

此版本**不再伪造** `android.hardware.bluetooth` 或 `android.hardware.bluetooth_le` 特性，不会修改蓝牙开关、Framework 状态或系统分区。

它只记录：
- system_server 中 PackageManager 实际返回的 Bluetooth / BLE 特性声明；
- Settings 与 Bluetooth 进程是否加载；
- SystemConfig hook 是否安装成功。

原因：伪造硬件特性并不能创建 Bluetooth HAL、内核驱动、固件或真实无线芯片，反而可能令设置界面进入不可用的蓝牙调用路径。

## 编译

从仓库根目录：

```bash
cd bluetooth-fix
gradle --no-daemon assembleDebug
```

APK：`bluetooth-fix/app/build/outputs/apk/debug/app-debug.apk`

也可在 GitHub Actions 手动运行 **Build XingTao Bluetooth Fix**，下载 `XingTaoBluetoothFix-debug` artifact。

## 先恢复安全基线

如果旧版模块仍启用，请先在 LSPosed 停用旧版模块并重启电视。确认蓝牙设置页面是否仍闪退。不要同时启用旧版和新版。

## 收集闪退日志（关键）

在 Termux 执行，打开蓝牙设置页面直到闪退后，再执行：

```bash
logcat -b crash -d -v threadtime | tail -n 120
```

如果 crash 缓冲区没有内容，再执行：

```bash
logcat -d -v threadtime | grep -iE 'FATAL EXCEPTION|AndroidRuntime|Bluetooth|SystemConfig|XingTaoBluetoothFix' | tail -n 200
```

把完整输出发回。重点是 `FATAL EXCEPTION`、`Caused by` 和崩溃进程名称。没有这段堆栈，不能安全地判断应修改 Settings、Bluetooth APK、Framework 还是 HAL。

## 回滚

在 LSPosed 停用模块并重启即可。模块本身不写入系统分区。
