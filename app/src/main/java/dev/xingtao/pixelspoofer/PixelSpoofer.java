package dev.xingtao.pixelspoofer;

import android.app.ActivityManager;
import android.os.Build;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Synthetic Pixel-style identity profile.
 * It changes reported values only; it does not upgrade Android or alter physical hardware.
 */
public final class PixelSpoofer implements IXposedHookLoadPackage {
    private static final String BRAND = "google";
    private static final String MANUFACTURER = "Google";
    private static final String MODEL = "Pixel 11 Pro";
    private static final String DEVICE = "pixel11pro_simulated";
    private static final String PRODUCT = "pixel11pro_simulated";
    private static final String BOARD = "tensor_g5_simulated";
    private static final String HARDWARE = "tensor_g5_simulated";
    private static final String FINGERPRINT =
            "google/pixel11pro_simulated/pixel11pro:9/PPR1.180610.011/9999999:user/release-keys";
    private static final long REPORTED_RAM = 16L * 1024L * 1024L * 1024L;

    private static String property(String key) {
        if (key == null) return null;
        switch (key) {
            case "ro.product.brand":
            case "ro.product.system.brand":
            case "ro.product.vendor.brand": return BRAND;
            case "ro.product.manufacturer":
            case "ro.product.system.manufacturer":
            case "ro.product.vendor.manufacturer": return MANUFACTURER;
            case "ro.product.model":
            case "ro.product.system.model":
            case "ro.product.vendor.model": return MODEL;
            case "ro.product.device":
            case "ro.product.system.device":
            case "ro.product.vendor.device": return DEVICE;
            case "ro.product.name":
            case "ro.product.system.name":
            case "ro.product.vendor.name": return PRODUCT;
            case "ro.product.board":
            case "ro.board.platform": return BOARD;
            case "ro.hardware": return HARDWARE;
            case "ro.build.characteristics": return "phone";
            case "ro.build.fingerprint":
            case "ro.vendor.build.fingerprint":
            case "ro.system.build.fingerprint": return FINGERPRINT;
            case "ro.product.cpu.abi":
            case "ro.product.cpu.abi2":
            case "ro.product.cpu.abilist":
            case "ro.product.cpu.abilist32":
            case "ro.product.cpu.abilist64": return null; // Preserve real ARM ABI for app compatibility.
            default: return null;
        }
    }

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        try {
            setBuild("BRAND", BRAND);
            setBuild("MANUFACTURER", MANUFACTURER);
            setBuild("MODEL", MODEL);
            setBuild("DEVICE", DEVICE);
            setBuild("PRODUCT", PRODUCT);
            setBuild("BOARD", BOARD);
            setBuild("HARDWARE", HARDWARE);
            setBuild("FINGERPRINT", FINGERPRINT);
            setBuild("TYPE", "user");
            setBuild("TAGS", "release-keys");
            hookSystemProperties(p.classLoader);
            hookReportedMemory(p.classLoader);
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer " + p.packageName + ": " + t);
        }
    }

    private static void setBuild(String field, String value) {
        try { XposedHelpers.setStaticObjectField(Build.class, field, value); }
        catch (Throwable t) { XposedBridge.log("PixelSpoofer Build." + field + ": " + t); }
    }

    private static void hookSystemProperties(ClassLoader loader) {
        try {
            Class<?> sp = XposedHelpers.findClass("android.os.SystemProperties", loader);
            XposedHelpers.findAndHookMethod(sp, "get", String.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    String value = property((String) param.args[0]);
                    if (value != null) param.setResult(value);
                }
            });
            XposedHelpers.findAndHookMethod(sp, "get", String.class, String.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    String value = property((String) param.args[0]);
                    if (value != null) param.setResult(value);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer SystemProperties: " + t);
        }
    }

    private static void hookReportedMemory(ClassLoader loader) {
        try {
            XposedHelpers.findAndHookMethod(ActivityManager.class, "getMemoryInfo",
                    ActivityManager.MemoryInfo.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object info = param.args[0];
                        XposedHelpers.setLongField(info, "totalMem", REPORTED_RAM);
                        long avail = XposedHelpers.getLongField(info, "availMem");
                        XposedHelpers.setLongField(info, "availMem", Math.min(avail, REPORTED_RAM));
                    } catch (Throwable t) {
                        XposedBridge.log("PixelSpoofer memory hook: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer ActivityManager hook: " + t);
        }
    }
}
