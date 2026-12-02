package io.opoinstall.cordova;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;

import com.opoinstall.api.OpoData;
import com.opoinstall.api.OpoError;
import com.opoinstall.api.OpoInstall;
import com.opoinstall.api.ResultCallBack;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaArgs;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PluginResult;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


public class OpoInstallPlugin extends CordovaPlugin {

    private static final String TAG = "OpoInstallPlugin";

    private static final String METHOD_CONFIG = "config";
    private static final String METHOD_INIT = "init";
    private static final String METHOD_INSTALL = "getInstall";
    private static final String METHOD_INSTALL_RETRY = "getInstallCanRetry";
    private static final String METHOD_WAKEUP = "registerWakeUpHandler";
    private static final String METHOD_REGISTER = "reportRegister";
    private static final String METHOD_EFFECT = "reportEffectPoint";
    private static final String METHOD_SHARE = "reportShare";

    private volatile OpoInstall opoInstall = null;
    private JSONObject configJson = null;
    private CallbackContext wakeupCallbackContext = null;

    @Override
    public boolean execute(String action, CordovaArgs args, CallbackContext callbackContext) throws JSONException {
        Log.d(TAG, "execute # action=" + action);
        if (TextUtils.isEmpty(action)) {
            return false;
        }
        if (METHOD_CONFIG.equals(action)) {
            config(args, callbackContext);
            return true;
        } else if (METHOD_INIT.equals(action)) {
            init(callbackContext);
            return true;
        } else if (METHOD_INSTALL.equals(action)) {
            getInstall(args, callbackContext);
            return true;
        } else if (METHOD_INSTALL_RETRY.equals(action)) {
            getInstallCanRetry(args, callbackContext);
            return true;
        } else if (METHOD_WAKEUP.equals(action)) {
            registerWakeUpHandler(callbackContext);
            return true;
        } else if (METHOD_REGISTER.equals(action)) {
            reportRegister(callbackContext);
            return true;
        } else if (METHOD_EFFECT.equals(action)) {
            reportEffectPoint(args, callbackContext);
            return true;
        } else if (METHOD_SHARE.equals(action)) {
            reportShare(args, callbackContext);
            return true;
        }
        return false;
    }

    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (wakeupCallbackContext != null) {
            getWakeUp(intent, wakeupCallbackContext);
        }
    }

    protected void config(CordovaArgs args, final CallbackContext callbackContext) {
        JSONObject jsonObject;
        if (args != null && !args.isNull(0)) {
            jsonObject = args.optJSONObject(0);
        } else {
            jsonObject = new JSONObject();
        }
        configJson = jsonObject;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (opoInstall != null) {
                    applyConfig(opoInstall, configJson);
                }
                callbackContext.success();
            }
        });
    }

    protected void init(final CallbackContext callbackContext) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getOpoInstall();
                callbackContext.success();
            }
        });
    }

    protected void getInstall(CordovaArgs args, final CallbackContext callbackContext) {
        int timeout = 10;
        if (args != null && !args.isNull(0)) {
            timeout = args.optInt(0);
        }
        final int installTimeout = timeout;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getOpoInstall().getInstallParam(installTimeout, new ResultCallBack<OpoData>() {
                    @Override
                    public void onResult(OpoData opData) {
                        Log.d(TAG, "getInstall # " + opData);
                        callbackContext.success(parseData(opData));
                    }

                    @Override
                    public void onError(OpoError opError) {
                        Log.d(TAG, "getInstall error # " + opError);
                        callbackContext.error(opError.getErrorMsg());
                    }
                });
            }
        });
    }

    protected void getInstallCanRetry(CordovaArgs args, final CallbackContext callbackContext) {
        int timeout = 3;
        if (args != null && !args.isNull(0)) {
            timeout = args.optInt(0);
        }
        final int installTimeout = timeout;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getOpoInstall().getInstallParam(installTimeout, new ResultCallBack<OpoData>() {
                    @Override
                    public void onResult(OpoData opData) {
                        Log.d(TAG, "getInstallCanRetry # " + opData);
                        JSONObject jsonObject = parseData(opData);
                        putRetry(jsonObject, false);
                        callbackContext.success(jsonObject);
                    }

                    @Override
                    public void onError(OpoError opError) {
                        Log.d(TAG, "getInstallCanRetry error # " + opError);
                        JSONObject jsonObject = new JSONObject();
                        putRetry(jsonObject, opError != null && opError.shouldRetry());
                        callbackContext.success(jsonObject);
                    }
                });
            }
        });
    }

    protected void registerWakeUpHandler(CallbackContext callbackContext) {
        this.wakeupCallbackContext = callbackContext;
        PluginResult result = new PluginResult(PluginResult.Status.NO_RESULT);
        result.setKeepCallback(true);
        callbackContext.sendPluginResult(result);
        // 首次调用，程序启动时
        final Intent intent = cordova.getActivity().getIntent();
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getWakeUp(intent, wakeupCallbackContext);
            }
        });
    }

    private void getWakeUp(final Intent intent, final CallbackContext callbackContext) {
        getOpoInstall().handleDeepLink(intent, new ResultCallBack<OpoData>() {
            @Override
            public void onResult(OpoData opData) {
                Log.d(TAG, "getWakeUp # " + opData);
                PluginResult result = new PluginResult(PluginResult.Status.OK, parseData(opData));
                result.setKeepCallback(true);
                callbackContext.sendPluginResult(result);
            }

            @Override
            public void onError(OpoError opError) {
                // 非拉起场景保持回调存活，返回空数据
                Log.d(TAG, "getWakeUp error # " + opError);
                PluginResult result = new PluginResult(PluginResult.Status.OK, new JSONObject());
                result.setKeepCallback(true);
                callbackContext.sendPluginResult(result);
            }
        });
    }

    protected void reportRegister(final CallbackContext callbackContext) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getOpoInstall().register();
                callbackContext.success();
            }
        });
    }

    protected void reportEffectPoint(CordovaArgs args, final CallbackContext callbackContext) {
        if (args != null && !args.isNull(0) && !args.isNull(1)) {
            final String pointId = args.optString(0);
            final long pointValue = args.optLong(1);
            Log.d(TAG, "reportEffectPoint # pointId:" + pointId + ", pointValue:" + pointValue);
            final Map<String, String> extraMap = new HashMap<String, String>();
            JSONObject jsonObject = args.isNull(2) ? null : args.optJSONObject(2);
            if (jsonObject != null) {
                Iterator<String> keys = jsonObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    extraMap.put(key, jsonObject.optString(key));
                }
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    getOpoInstall().saveEvent(pointId, pointValue, extraMap);
                    callbackContext.success();
                }
            });
        } else {
            callbackContext.success();
        }
    }

    protected void reportShare(CordovaArgs args, final CallbackContext callbackContext) {
        if (args != null && !args.isNull(0) && !args.isNull(1)) {
            final String shareCode = args.optString(0);
            final String sharePlatform = args.optString(1);
            Log.d(TAG, "reportShare # shareCode:" + shareCode + ", sharePlatform:" + sharePlatform);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    getOpoInstall().reportShare(shareCode, sharePlatform, new ResultCallBack<Boolean>() {
                        @Override
                        public void onResult(Boolean result) {
                            callbackContext.success(1);
                        }

                        @Override
                        public void onError(OpoError opError) {
                            callbackContext.error(opError.getErrorMsg());
                        }
                    });
                }
            });
        } else {
            callbackContext.error("参数错误");
        }
    }

    private void runOnUiThread(Runnable action) {
        Activity activity = cordova.getActivity();
        if (activity != null) {
            activity.runOnUiThread(action);
        } else {
            action.run();
        }
    }

    private synchronized OpoInstall getOpoInstall() {
        if (opoInstall == null) {
            Context context = cordova.getActivity().getApplicationContext();
            opoInstall = OpoInstall.initialize(context);
            applyConfig(opoInstall, configJson);
            opoInstall.start(cordova.getActivity());
        }
        return opoInstall;
    }

    private void applyConfig(OpoInstall sdk, JSONObject jsonObject) {
        if (jsonObject == null) {
            return;
        }
        // 新 SDK 仅支持 androidId、simulatorDisabled 配置，
        // adEnabled/oaid/gaid/imei/macAddress/serialNumber 等配置已不再支持
        if (jsonObject.has("androidId")) {
            String androidId = jsonObject.optString("androidId");
            if (TextUtils.isEmpty(androidId)) {
                sdk.disableFetchAndroidId();
            } else {
                sdk.setAndroidId(androidId);
            }
        }
        if (jsonObject.optBoolean("simulatorDisabled", false)) {
            sdk.disableCheckSimulator();
        }
    }

    private JSONObject parseData(OpoData opData) {
        JSONObject jsonObject = new JSONObject();
        if (opData != null) {
            try {
                jsonObject.put("channel", opData.getChannelCode());
                jsonObject.put("data", opData.getBindData());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return jsonObject;
    }

    private void putRetry(JSONObject jsonObject, boolean retry) {
        try {
            jsonObject.put("retry", retry);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
