package com.vast.common.web.util;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Slf4j
public final class IpUtils {

    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";
    private static final String COMMA = ",";
    private static final int MAX_IP_LENGTH = 15;
    private static final int MIN_IP_LENGTH = 7;
    private static final int IP_SEGMENT_COUNT = 4;
    private static final int MAX_IP_SEGMENT = 255;

    private IpUtils() {
    }

    public static String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (isInvalidIp(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (isInvalidIp(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (isInvalidIp(ipAddress)) {
            ipAddress = request.getRemoteAddr();
            if (LOCALHOST_IPV4.equals(ipAddress) || LOCALHOST_IPV6.equals(ipAddress)) {
                ipAddress = getHostAddress();
            }
        }
        if (ipAddress != null && ipAddress.length() > MAX_IP_LENGTH && ipAddress.indexOf(COMMA) > 0) {
            ipAddress = ipAddress.substring(0, ipAddress.indexOf(COMMA));
        }
        return ipAddress;
    }

    private static boolean isInvalidIp(String ipAddress) {
        return ipAddress == null || ipAddress.length() == 0 || UNKNOWN.equalsIgnoreCase(ipAddress);
    }

    public static String getHostAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.error("获取本机地址失败", e);
            return null;
        }
    }

    public static boolean isCorrectIp(String ipString) {
        if (ipString == null || ipString.length() < MIN_IP_LENGTH || ipString.length() > MAX_IP_LENGTH) {
            return false;
        }
        String[] ipArray = ipString.split("\\.");
        if (ipArray.length != IP_SEGMENT_COUNT) {
            return false;
        }
        for (String segment : ipArray) {
            try {
                int number = Integer.parseInt(segment);
                if (number < 0 || number > MAX_IP_SEGMENT) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }
}
