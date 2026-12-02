var exec = require('cordova/exec');

module.exports = {

    /**
     * android初始化前配置
     * @param options 配置参数：
     * {
     *      androidId: "传入设备的 android_id，SDK 将不再获取",
     *      simulatorDisabled: true
     * }
     */
    configAndroid: function(options){
        function pass() {};
        
        exec(pass, pass, "OpoInstallPlugin", "config", [options]);
    },

    /**
     * 初始化
     */
    init: function(){
        function pass() {};
        exec(pass, pass, "OpoInstallPlugin", "init", []);
    },

    /**
     * 获取安装参数
     * @param onSuccess 成功回调：数据格式为 {'channel': 1002, 'data': {'key': 'value'}}
     * @param onError 错误回调：返回错误信息
     * @param time 超时时间：整形值，单位秒
     */
    getInstall: function (onSuccess, onError, time){
        exec(onSuccess, onError, "OpoInstallPlugin", "getInstall", [time]);
    },

    /**
     * 获取安装参数（仅 Android 支持）
     * @param onSuccess 成功回调：数据格式为 {'channel': 1002, 'data': {'key': 'value'}, 'retry': false}
     * @param onError 错误回调：返回错误信息
     * @param time 超时时间：整形值，单位秒
     */
    getInstallCanRetry: function (onSuccess, onError, time){
        exec(onSuccess, onError, "OpoInstallPlugin", "getInstallCanRetry", [time]);
    },

    /**
     * 注册唤醒监听
     * @param onSuccess 成功回调：数据格式为 {'channel': 1002, 'data': {'key': 'value'}}
     * @param onError 错误回调：返回错误信息
     */
    registerWakeUpHandler: function(onSuccess, onError){
        exec(onSuccess, onError, "OpoInstallPlugin", "registerWakeUpHandler", []);
    },

    /**
     * 上报注册量
     */
    reportRegister: function(){
        function pass() {};
        exec(pass, pass, "OpoInstallPlugin", "reportRegister", []);
    },

    /**
     * 上报效果点
     * @param pointId 效果点ID
     * @param pointValue 效果点值 (数字类型)
     * @param extras 效果点自定义参数 <string,string>
     */
    reportEffectPoint: function(pointId, pointValue, extras){
        function pass() {};
        exec(pass, pass, "OpoInstallPlugin", "reportEffectPoint", [pointId, pointValue, extras||{}]);
    },

    /**
     * 分享统计
     * @param shareCode 分享渠道编号
     * @param sharePlatform 分享平台
     */
    reportShare: function(onSuccess, onError, shareCode, sharePlatform){
        
        exec(onSuccess, onError, "OpoInstallPlugin", "reportShare", [shareCode, sharePlatform]);
    }

};
