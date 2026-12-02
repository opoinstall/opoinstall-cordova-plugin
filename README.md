# opoinstall-cordova-plugin

opoinstall 的 cordova 插件

文档最后提供了在 capacitor 中使用需要做的配置

## 一、安装插件

前往 [opoinstall 官网](https://www.opoinstall.com/)，注册账户，登录管理控制台，创建应用后，跳过 "集成指引"，在 "应用集成" 的对应平台的 "应用配置" 中获取 `appkey` 和 `scheme` 以及 iOS 的关联域名。

![获取appkey和scheme](https://web.cdn.opoinstallcloud.com/doc/ios-appkey.png)

使用下列命令安装并配置 opoinstall 插件

```
cordova plugin add opoinstall-cordova-plugin --variable OPOINSTALL_APPKEY=appkey --variable OPOINSTALL_SCHEME=scheme
```

*如配置错误，可先卸载再重新安装插件*

```
cordova plugin rm opoinstall-cordova-plugin --variable OPOINSTALL_APPKEY=appkey --variable OPOINSTALL_SCHEME=scheme
```

## 二、调用API

### 1 初始化

App 启动时，请确保用户同意《隐私政策》之后，再调用初始化；如果用户不同意，则不进行 opoinstall SDK 初始化。参考 [应用合规指南](https://www.opoinstall.com/docs)

```js
window.opoinstall.init();
```

### 2 快速安装和一键拉起

#### 拉起参数获取

调用以下代码注册拉起回调，应尽早调用。如在 `deviceready` 事件回调之时注册

```js
window.opoinstall.registerWakeUpHandler(function(data){
  console.log("opoinstall.wakeup success : " + JSON.stringify(data));
}, function(msg){
  console.log("opoinstall.wakeup error : " + msg)
});
```

成功回调的data数据格式

```json
{"channel": "渠道号", "data": {"自定义key": "自定义value"}}
```

对于 iOS，为确保能正常跳转，AppID 必须开启 Associated Domains 功能，请到[苹果开发者网站](https://developer.apple.com)，选择 Certificate, Identifiers & Profiles，选择相应的 AppID，开启 Associated Domains。注意：当 AppID 重新编辑过之后，需要更新相应的 mobileprovision 证书。

![associatedDev](https://web.cdn.opoinstallcloud.com/doc/assciationDev.png)

在 Xcode 中配置 opoinstall 为当前应用生成的关联域名（Associated Domains）。

![添加associatedDomains](https://web.cdn.opoinstallcloud.com/doc/ios-associated-domains.png)

### 3 携带参数安装 （高级版功能）

#### 获取安装参数

```js
window.opoinstall.getInstall(function(data){
    console.log('opoinstall.getInstall success: ' + JSON.stringify(data));
}, function(msg){
    console.log('opoinstall.getInstall error: ' + msg);
});
```

也可传入一个整形数值，单位秒，指定时间未返回将超时

```js
window.opoinstall.getInstall(function(data){
    console.log('opoinstall.getInstall success: ' + JSON.stringify(data));
}, function(msg){
    console.log('opoinstall.getInstall error: ' + msg);
}, 10);
```

成功回调的data数据格式

```json
{"channel": "渠道号", "data": {"自定义key": "自定义value"}}
```

Android 平台还可调用 `getInstallCanRetry`，成功回调中会额外返回 `retry` 字段，表示是否可在合适时机重试。（已废弃，建议直接使用 `getInstall`）

```js
window.opoinstall.getInstallCanRetry(function(data){
    console.log('opoinstall.getInstallCanRetry success: ' + JSON.stringify(data));
}, function(msg){
    console.log('opoinstall.getInstallCanRetry error: ' + msg);
}, 3);
```

### 4 渠道统计 （高级版功能）

SDK 会自动完成访问量、点击量、安装量、活跃量、留存率等统计工作。其它业务相关统计由开发人员使用 api 上报

#### 4.1 注册量统计

根据自身的业务规则，在确保用户完成 app 注册的情况下调用 api

```js
window.opoinstall.reportRegister();
```

#### 4.2 渠道效果统计

统计终端用户对某些特殊业务的使用效果，如充值金额，分享次数等等。\
请在 [opoinstall 控制台](https://developer.opoinstall.com/) 的 “效果点管理” 中添加对应的效果点\
调用接口进行效果点的上报，第一个参数对应控制台中的 **效果点ID**

```js
window.opoinstall.reportEffectPoint("effect_test", 1);
```

#### 4.3 效果点明细统计

效果点建立在渠道基础之上，主要用来统计终端用户对某些特殊业务的使用效果。调用此接口时，请使用后台创建的 “效果点ID” 作为 pointId

```js
var extras = {
    "key1": "value1",
    "key2": "value2"
}
window.opoinstall.reportEffectPoint("effect_detail", 1, extras);
```

### 5 分享统计

```js
window.opoinstall.reportShare(function(data){
    console.log('opoinstall.reportShare success: ' + JSON.stringify(data));
}, function(msg){
    console.log('opoinstall.reportShare error: ' + msg);
}, "shareCode", "WechatSession");
```

## 三、导出apk/ipa包并上传

代码集成完毕后，需要导出安装包上传 opoinstall 后台，opoinstall 会自动完成所有的应用配置工作。
![上传安装包](https://web.cdn.opoinstallcloud.com/doc/upload-ipa-jump.png)  

上传完成后即可开始在线模拟测试，体验完整的App安装/拉起流程；待测试无误后，再完善下载配置信息。
![在线测试](https://web.cdn.opoinstallcloud.com/doc/js-test.png)

## 如有疑问

若您在集成或使用中有任何疑问或者困难，请 [联系 opoinstall 客服](https://www.opoinstall.com/)。

***

## 初始化前配置

### Android平台

在调用 init 之前调用，用于设置设备信息相关配置

```js
    var options = {
        androidId: "传入设备的 android_id，SDK 将不再获取",
        simulatorDisabled: true
    }
    window.opoinstall.configAndroid(options);
```

options 可选参数如下：

| 参数名               | 参数类型   | 描述                                       |
| ----------------- | ------ | ---------------------------------------- |
| androidId         | string | 传入设备的 android\_id，SDK 将不再获取；传入空字符串表示不再获取 |
| simulatorDisabled | bool   | 是否禁止 SDK 检测模拟器                           |

> 说明：新版本 SDK 已不再读取 imei、mac 地址、oaid、gaid、serialNumber 等设备信息，`adEnabled`、`imei`、`macAddress`、`oaid`、`gaid` 等旧参数会被忽略。

> 隐私清单：插件 `src/ios/libs/PrivacyInfo.xcprivacy` 提供了 SDK 的隐私声明内容，如工程已有 `PrivacyInfo.xcprivacy`，请将内容合并到已有文件，不要重复添加同名文件（会导致 iOS 构建冲突）。

## 如何在 capacitor 中使用？

#### 1.安装插件

```js
npm install opoinstall-cordova-plugin
```

#### 2.同步到原生平台

```js
npx cap sync
```

#### 3.手动修改：

**Android平台**

1）修改 capacitor-cordova-android-plugins module 下的 AndroidManifest.xml 文件，将

```xml
<meta-data
   android:name="com.opoinstall.APP_KEY"
   android:value="$OPOINSTALL_APPKEY"/>
```

中的 `$OPOINSTALL_APPKEY` 修改为 opoinstall 为应用分配的 appkey

2）修改 app module 下的 `AndroidManifest.xml` 文件，将

```xml
<intent-filter>
   <action android:name="android.intent.action.VIEW" />
   <category android:name="android.intent.category.DEFAULT" />
   <category android:name="android.intent.category.BROWSABLE" />
   <data android:scheme="@string/custom_url_scheme" />
</intent-filter>
```

的 `@string/custom_url_scheme` 修改为 opoinstall 为应用分配的 scheme 或者新增配置

```xml
<intent-filter>
   <action android:name="android.intent.action.VIEW" />
   <category android:name="android.intent.category.DEFAULT" />
   <category android:name="android.intent.category.BROWSABLE" />
   <data android:scheme="opoinstall为应用分配的scheme" />
</intent-filter>
```

**iOS平台**

不要同时使用 Cordova 模式和 Pod 模式安装插件或 SDK，会报错，最好使用 Cordova 模式安装插件，Pod 模式安装的是原生 SDK。

1）找到 `Info.plist` 文件，添加appkey

```xml
    <key>com.opoinstall.APP_KEY</key>
    <string>“从 opoinstall 官网后台获取应用的appkey”</string>
```

2）找到 `Info.plist` 文件，添加scheme

```xml
    <key>CFBundleURLTypes</key>
    <array>
        <dict>
        <key>CFBundleTypeRole</key>
        <string>Editor</string>
        <key>CFBundleURLName</key>
        <string>opoinstall</string>
        <key>CFBundleURLSchemes</key>
        <array>
            <string>"从 opoinstall 官网后台获取应用的scheme"</string>
        </array>
        </dict>
    </array>
```
