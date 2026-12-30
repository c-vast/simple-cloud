package com.vast.notice.push;

/**
 * 短信网关抽象：生产环境可注册自定义 Bean 对接具体短信服务商。
 */
public interface NoticeSmsGateway {

    void send(String mobile, String content) throws Exception;
}
