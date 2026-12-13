package dev.xingtao.pixelspoofer;

import android.app.ActivityManager;
import android.content.pm.PackageManager;
import android.content.pm.FeatureInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Synthetic Pixel-style identity profile.
 * Reported identity/UI values are changed only; Android 9 and the real hardware remain unchanged.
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
            case "ro.product.board": return BOARD;
            case "ro.board.platform": return "tensor";
            case "ro.hardware": return HARDWARE;
            case "ro.build.characteristics": return "phone";
            case "ro.build.fingerprint":
            case "ro.vendor.build.fingerprint":
            case "ro.system.build.fingerprint": return FINGERPRINT;
            // Keep the actual ARM ABI. Replacing it with Pixel's 64-bit ABI would break apps.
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
            hookReportedMemory();
            hookPhoneFormFactor();
            hookFeatureList();
            hookUiConfiguration();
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

    private static void hookReportedMemory() {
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

    /** Makes apps select phone-oriented feature/layout branches, without inventing a modem. */
    private static void hookPhoneFormFactor() {
        try {
            XposedHelpers.findAndHookMethod(PackageManager.class, "hasSystemFeature",
                    String.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    String feature = (String) param.args[0];
                    if (feature == null) return;
                    if ("android.hardware.type.television".equals(feature)
                            || "android.software.leanback".equals(feature)
                            || "android.software.leanback_only".equals(feature)) {
                        param.setResult(false);
                    } else if ("android.hardware.touchscreen".equals(feature)
                            || "android.hardware.faketouch".equals(feature)) {
                        param.setResult(true);
                    }
                    // Telephony, GPS, NFC, camera and other physical capabilities are not fabricated.
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer PackageManager: " + t);
        }
    }

    /** Keeps the feature-list API consistent with the phone-form-factor checks. */
    private static void hookFeatureList() {
        try {
            XposedHelpers.findAndHookMethod(PackageManager.class, "getSystemAvailableFeatures",
                    new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        FeatureInfo[] original = (FeatureInfo[]) param.getResult();
                        java.util.ArrayList<FeatureInfo> filtered = new java.util.ArrayList<>();
                        boolean hasTouch = false;
                        if (original != null) {
                            for (FeatureInfo feature : original) {
                                if (feature == null || feature.name == null) {
                                    if (feature != null) filtered.add(feature);
                                    continue;
                                }
                                if ("android.hardware.type.television".equals(feature.name)
                                        || "android.software.leanback".equals(feature.name)
                                        || "android.software.leanback_only".equals(feature.name)) {
                                    continue;
                                }
                                if ("android.hardware.touchscreen".equals(feature.name)
                                        || "android.hardware.faketouch".equals(feature.name)) {
                                    hasTouch = true;
                                }
                                filtered.add(feature);
                            }
                        }
                        if (!hasTouch) {
                            FeatureInfo touch = new FeatureInfo();
                            touch.name = "android.hardware.faketouch";
                            touch.version = 1;
                            filtered.add(touch);
                        }
                        param.setResult(filtered.toArray(new FeatureInfo[0]));
                    } catch (Throwable t) {
                        XposedBridge.log("PixelSpoofer feature-list hook: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer getSystemAvailableFeatures: " + t);
        }
    }

    /** Reports a normal handset UI mode while leaving physical display dimensions/density intact. */
    private static void hookUiConfiguration() {
        try {
            XposedHelpers.findAndHookMethod(Resources.class, "getConfiguration",
                    new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Configuration c = (Configuration) param.getResult();
                        if (c == null) return;
                        c.uiMode = (c.uiMode & ~Configuration.UI_MODE_TYPE_MASK)
                                | Configuration.UI_MODE_TYPE_NORMAL;
                        c.screenLayout = (c.screenLayout & ~Configuration.SCREENLAYOUT_SIZE_MASK)
                                | Configuration.SCREENLAYOUT_SIZE_NORMAL;
                        c.smallestScreenWidthDp = 360;
                    } catch (Throwable t) {
                        XposedBridge.log("PixelSpoofer configuration: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer Resources: " + t);
        }
    }
}
