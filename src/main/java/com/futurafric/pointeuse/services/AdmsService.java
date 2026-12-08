package com.futurafric.pointeuse.services;

public interface AdmsService {

    boolean isDeviceAuthorized(String sn);

    String handleHandshake(String sn, String clientIp, String pushVersion);

    String handleRegistry(String sn, String clientIp, String body);

    String handlePushInit(String sn, String clientIp);

    int processData(String sn, String table, String stamp, String body, String clientIp);

    String pollCommands(String sn, String clientIp);

    String acknowledgeCommand(String sn, String body);
}
