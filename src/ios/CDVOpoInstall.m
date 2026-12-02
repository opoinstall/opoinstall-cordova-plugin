//
//  CDVOpoInstall.m
//  OpoInstallSDK
//
//  Created by cooper on 2018/2/27.
//  Copyright © 2018年 com.cooper.fenmiao. All rights reserved.
//

#import "CDVOpoInstall.h"
#import "CDVOpoInstallStorage.h"

@interface CDVOpoInstall()

@property (nonatomic, strong) NSMutableArray *timeoutTimersArr;

@end

@implementation CDVOpoInstall

static BOOL opoInstallInited = NO;

#pragma mark "API"
- (void)pluginInitialize {

    [self initOpoInstall];
    [[NSNotificationCenter defaultCenter] addObserver:self selector:@selector(handlerUniverallinks:) name:@"CapacitorOpenUniversalLinkNotification" object:nil];
}

- (void)initOpoInstall {
    if (opoInstallInited) {
        return;
    }
    opoInstallInited = YES;
    // appkey 由 SDK 从 Info.plist 的 com.opoinstall.APP_KEY 读取
    [OpoInstallSDK initWithDelegate:self];
}

-(void)init:(CDVInvokedUrlCommand *)command{
    [self initOpoInstall];
    CDVPluginResult *commandResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK];
    [self.commandDelegate sendPluginResult:commandResult callbackId:command.callbackId];
}

-(void)handlerUniverallinks:(NSNotification *)notification{
    if (notification.object) {
        NSUserActivity *activity = [[NSUserActivity alloc]initWithActivityType:NSUserActivityTypeBrowsingWeb];
        activity.webpageURL = notification.object[@"url"];
        [OpoInstallSDK continueUserActivity:activity];
    }
}

-(BOOL)setUniversallinksHandler:(NSUserActivity *)userActivity{
    [OpoInstallSDK continueUserActivity:userActivity];
    return NO;
}

#pragma mark "CDVPlugin Overrides"
- (void)handleOpenURL:(NSNotification *)notification
{
    NSURL* url = [notification object];
    
    if ([url isKindOfClass:[NSURL class]])
    {
        [OpoInstallSDK handLinkURL:url];
    }
}

-(void)getInstall:(CDVInvokedUrlCommand *)command{
    
    self.currentCallbackId = command.callbackId;
    float outtime = 10.0f;
    if (command.arguments.count != 0) {
        id time = [command.arguments objectAtIndex:0];
        if ([time isKindOfClass:[NSNumber class]]){
            NSNumber *timeResult = (NSNumber *)time;
            outtime = [timeResult floatValue];
        }
    }
    [[OpoInstallSDK defaultManager] getInstallParmsWithTimeoutInterval:outtime completed:^(OpoInstallData * _Nullable appData) {
        
        NSString *channelID = @"";
        NSString *datas = @"";
        if (appData.data) {
            datas = [self jsonStringWithObject:appData.data];
        }
        if (appData.channelCode) {
            channelID = appData.channelCode;
        }
        NSDictionary *installDicResult = @{@"channel":channelID,@"data":datas};

        CDVPluginResult *commandResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK messageAsDictionary:installDicResult];
        [self.commandDelegate sendPluginResult:commandResult callbackId:command.callbackId];
        
        self.currentCallbackId = nil;
        
    }];
    
}
-(void)registerWakeUpHandler:(CDVInvokedUrlCommand *)command{
    
    NSDictionary *resultDic;
    @synchronized(self){
        if (self.wakeupDic) {
            resultDic = [self.wakeupDic copy];
        }
    }
    self.wakeupCallbackId = command.callbackId;
    if (resultDic.count != 0) {
        CDVPluginResult *commandResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK messageAsDictionary:resultDic];
        commandResult.keepCallback = @(YES);
        [self.commandDelegate sendPluginResult:commandResult callbackId:command.callbackId];
        self.wakeupDic = nil;
    }else{
        if ([CDVOpoInstallStorage shareInstance].schemeUrl) {
            [OpoInstallSDK handLinkURL:[CDVOpoInstallStorage shareInstance].schemeUrl];
            [CDVOpoInstallStorage shareInstance].schemeUrl = nil;
        }else if ([CDVOpoInstallStorage shareInstance].userActivity){
            [OpoInstallSDK continueUserActivity:[CDVOpoInstallStorage shareInstance].userActivity];
            [CDVOpoInstallStorage shareInstance].userActivity = nil;
        }
    }
}

-(void)getWakeUp:(CDVInvokedUrlCommand *)command{
    
}

-(void)reportRegister:(CDVInvokedUrlCommand *)command{
    
    [OpoInstallSDK reportRegister];
    
}

-(void)reportEffectPoint:(CDVInvokedUrlCommand *)command{
    
    NSString *effectPoint = @"";
    long value = 0;
    if (command.arguments.count != 0) {
        id point = [command.arguments objectAtIndex:0];
        if ([point isKindOfClass:[NSString class]]) {
            effectPoint = (NSString *)point;
        }
        id val = [command.arguments objectAtIndex:1];
        if ([val isKindOfClass:[NSNumber class]]){
            NSNumber *valResult = (NSNumber *)val;
            value = [valResult longValue];
        }
        id extras = command.arguments.count > 2 ? [command.arguments objectAtIndex:2] : nil;
        if ([extras isKindOfClass:[NSDictionary class]]) {
            [[OpoInstallSDK defaultManager] reportEffectPoint:effectPoint effectValue:value effectDictionary:(NSDictionary *)extras];
        } else {
            [[OpoInstallSDK defaultManager] reportEffectPoint:effectPoint effectValue:value];
        }
    }
}

-(void)reportShare:(CDVInvokedUrlCommand *)command{
    
    NSString *shareCode = @"";
    NSString *sharePlatform = @"";
    if (command.arguments.count > 1) {
        id code = [command.arguments objectAtIndex:0];
        if ([code isKindOfClass:[NSString class]]) {
            shareCode = (NSString *)code;
        }
        id platform = [command.arguments objectAtIndex:1];
        if ([platform isKindOfClass:[NSString class]]) {
            sharePlatform = (NSString *)platform;
        }
    }
    [[OpoInstallSDK defaultManager] reportShareParametersWithShareCode:shareCode sharePlatform:sharePlatform completed:^(NSInteger code, NSString * _Nullable msg) {
        BOOL shouldRetry = (code == -1);
        NSDictionary *resultDic = @{@"shouldRetry":@(shouldRetry),@"message":msg ?: @""};
        CDVPluginResult *commandResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK messageAsDictionary:resultDic];
        [self.commandDelegate sendPluginResult:commandResult callbackId:command.callbackId];
    }];
}

#pragma mark "OpoInstallDelegate"
/**
 * 唤醒时获取h5页面动态参数（如果是渠道链接，渠道编号会一起返回）
 * @param appData 动态参数对象
 */
- (void)getWakeUpParams:(nullable OpoInstallData *)appData{
    
    NSString *channelID = @"";
    NSString *datas = @"";
    if (appData.data) {
        datas = [self jsonStringWithObject:appData.data];
    }
    if (appData.channelCode) {
        channelID = appData.channelCode;
    }
    NSDictionary *wakeupDicResult = @{@"channel":channelID,@"data":datas};
    
    NSString *wakeupcallbacId;
    @synchronized(self){
        wakeupcallbacId = [self.wakeupCallbackId copy];
    }
    if (wakeupcallbacId) {
        CDVPluginResult *commandResult = [CDVPluginResult resultWithStatus:CDVCommandStatus_OK messageAsDictionary:wakeupDicResult];
        commandResult.keepCallback = @(YES);
        [self.commandDelegate sendPluginResult:commandResult callbackId:self.wakeupCallbackId];
    }else{
        @synchronized(self){
            self.wakeupDic = [[NSDictionary alloc]init];
            self.wakeupDic = wakeupDicResult;
        }
    }
}

- (void)dealloc
{
    [[NSNotificationCenter defaultCenter] removeObserver:self];
}

- (NSString *)jsonStringWithObject:(id)jsonObject{
    
    id arguments = (jsonObject == nil ? [NSNull null] : jsonObject);
    
    NSArray* argumentsWrappedInArr = [NSArray arrayWithObject:arguments];
    
    NSString* argumentsJSON = [self cp_JSONString:argumentsWrappedInArr];
    
    if (argumentsJSON.length>2) {argumentsJSON = [argumentsJSON substringWithRange:NSMakeRange(1, [argumentsJSON length] - 2)];}
    
    return argumentsJSON;
}
- (NSString *)cp_JSONString:(NSArray *)array{
    NSError *error = nil;
    NSData *jsonData = [NSJSONSerialization dataWithJSONObject:array
                                                       options:0
                                                         error:&error];
    
    NSString *jsonString = [[NSString alloc] initWithData:jsonData
                                                 encoding:NSUTF8StringEncoding];
    
    if ([jsonString length] > 0 && error == nil){
        return jsonString;
    }else{
        return @"";
    }
}

@end
