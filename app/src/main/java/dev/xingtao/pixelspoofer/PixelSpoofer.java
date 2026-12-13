package dev.xingtao.pixelspoofer;

import android.os.Build;
import java.util.HashMap;
import java.util.Map;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Synthetic device identity only; intentionally leaves Android version/API and hardware untouched. */
public final class PixelSpoofer implements IXposedHookLoadPackage {
    private static final String BRAND = "google";
    private static final String MANUFACTURER = "Google";
    private static final String MODEL = "Pixel 11 Pro";
    private static final String DEVICE = "pixel11pro_simulated";
    private static final String PRODUCT = "pixel11pro_simulated";
    // Deliberately synthetic; not an official Google-signed or certified fingerprint.
    private static final String FINGERPRINT = "google/pixel11pro_simulated/pixel11pro:9/PPR1.180610.011/9999999:user/release-keys";
    private static final Map<String, String> PROPERTIES = new HashMap<>();

    static {
        PROPERTIES.put("ro.product.brand", BRAND);
        PROPERTIES.put("ro.product.manufacturer", MANUFACTURER);
        PROPERTIES.put("ro.product.model", MODEL);
        PROPERTIES.put("ro.product.device", DEVICE);
        PROPERTIES.put("ro.product.name", PRODUCT);
        PROPERTIES.put("ro.build.fingerprint", FINGERPRINT);
        PROPERTIES.put("ro.vendor.build.fingerprint", FINGERPRINT);
        PROPERTIES.put("ro.product.system.brand", BRAND);
        PROPERTIES.put("ro.product.system.manufacturer", MANUFACTURER);
        PROPERTIES.put("ro.product.system.model", MODEL);
        PROPERTIES.put("ro.product.system.device", DEVICE);
        PROPERTIES.put("ro.product.system.name", PRODUCT);
    }

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // LSPosed scope is selected in the manager. This callback runs only in selected processes.
        try {
            setBuildField("BRAND", BRAND);
            setBuildField("MANUFACTURER", MANUFACTURER);
            setBuildField("MODEL", MODEL);
            setBuildField("DEVICE", DEVICE);
            setBuildField("PRODUCT", PRODUCT);
            setBuildField("FINGERPRINT", FINGERPRINT);
            hookSystemProperties(lpparam.classLoader);
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer: " + lpparam.packageName + ": " + t);
        }
    }

    private static void setBuildField(String name, String value) {
        try { XposedHelpers.setStaticObjectField(Build.class, name, value); }
        catch (Throwable t) { XposedBridge.log("PixelSpoofer: Build." + name + " unavailable: " + t); }
    }

    private static void hookSystemProperties(ClassLoader loader) {
        try {
            Class<?> sp = XposedHelpers.findClass("android.os.SystemProperties", loader);
            XposedHelpers.findAndHookMethod(sp, "get", String.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    String value = PROPERTIES.get((String) param.args[0]);
                    if (value != null) param.setResult(value);
                }
            });
            XposedHelpers.findAndHookMethod(sp, "get", String.class, String.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    String value = PROPERTIES.get((String) param.args[0]);
                    if (value != null) param.setResult(value);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("PixelSpoofer: SystemProperties hook failed: " + t);
        }
    }
}
