package dev.xingtao.bluetoothfix;

import android.content.pm.FeatureInfo;
import android.util.Log;

import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Diagnostic-only build. It deliberately does not add fake hardware features
 * or alter Bluetooth state. Real repair must be based on the device crash log.
 */
public final class BluetoothFix implements IXposedHookLoadPackage {
    private static final String TAG = "XingTaoBluetoothFix";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam p) {
        if ("android".equals(p.packageName)) {
            hookSystemConfig(p);
        } else if ("com.android.settings".equals(p.packageName)) {
            Log.i(TAG, "Settings process loaded; diagnostic mode, no behavior changes");
        } else if ("com.android.bluetooth".equals(p.packageName)) {
            Log.i(TAG, "Bluetooth app process loaded; diagnostic mode, no behavior changes");
        }
    }

    private void hookSystemConfig(XC_LoadPackage.LoadPackageParam p) {
        try {
            Class<?> cls = XposedHelpers.findClass(
                    "com.android.server.SystemConfig", p.classLoader);
            XposedBridge.hookAllMethods(cls, "getAvailableFeatures", new XC_MethodHook() {
                @Override
                @SuppressWarnings("unchecked")
                protected void afterHookedMethod(MethodHookParam param) {
                    Object value = param.getResult();
                    if (!(value instanceof Map)) {
                        Log.w(TAG, "SystemConfig.getAvailableFeatures returned "
                                + (value == null ? "null" : value.getClass().getName()));
                        return;
                    }
                    Map<String, FeatureInfo> map = (Map<String, FeatureInfo>) value;
                    Log.i(TAG, "REAL feature state: bluetooth="
                            + map.containsKey("android.hardware.bluetooth")
                            + ", bluetooth_le="
                            + map.containsKey("android.hardware.bluetooth_le")
                            + ", featureCount=" + map.size());
                }
            });
            Log.i(TAG, "Read-only SystemConfig diagnostic hook installed");
        } catch (Throwable t) {
            Log.e(TAG, "SystemConfig diagnostic hook unavailable", t);
        }
    }
}
