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
 * Conservative Framework feature declaration repair.
 *
 * This can only restore PackageManager feature visibility. It cannot create
 * a Bluetooth HAL, kernel driver, firmware, power rail, or physical radio.
 */
public final class BluetoothFix implements IXposedHookLoadPackage {
    private static final String TAG = "XingTaoBluetoothFix";
    private static final String SYSTEM_SERVER = "android";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (!SYSTEM_SERVER.equals(lpparam.packageName)) return;

        try {
            Class<?> systemConfig = XposedHelpers.findClass(
                    "com.android.server.SystemConfig", lpparam.classLoader);

            XposedBridge.hookAllMethods(systemConfig, "getAvailableFeatures",
                    new XC_MethodHook() {
                        @Override
                        @SuppressWarnings("unchecked")
                        protected void afterHookedMethod(MethodHookParam param) {
                            Object result = param.getResult();
                            if (!(result instanceof Map)) {
                                Log.w(TAG, "SystemConfig feature result is not a Map; no change made");
                                return;
                            }

                            Map<String, FeatureInfo> features =
                                    (Map<String, FeatureInfo>) result;
                            boolean changed = addFeature(features, "android.hardware.bluetooth");
                            changed |= addFeature(features, "android.hardware.bluetooth_le");

                            Log.i(TAG, "Framework Bluetooth feature check: changed="
                                    + changed + ", bluetooth="
                                    + features.containsKey("android.hardware.bluetooth")
                                    + ", bluetooth_le="
                                    + features.containsKey("android.hardware.bluetooth_le"));
                        }
                    });

            Log.i(TAG, "Hook installed in system_server");
        } catch (Throwable t) {
            Log.e(TAG, "Unable to hook SystemConfig; no system files were changed", t);
        }
    }

    private static boolean addFeature(Map<String, FeatureInfo> features, String name) {
        if (features.containsKey(name)) return false;
        FeatureInfo info = new FeatureInfo();
        info.name = name;
        info.version = 1;
        features.put(name, info);
        return true;
    }
}
