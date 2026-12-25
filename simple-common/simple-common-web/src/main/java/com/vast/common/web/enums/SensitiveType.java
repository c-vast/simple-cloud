package com.vast.common.web.enums;

import java.util.function.Function;

/**
 * 敏感信息脱敏类型枚举。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public enum SensitiveType {
    /** 手机号：138****1234 */
    PHONE(phone -> phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2")),
    /** 身份证：1101**********1234 */
    ID_CARD(id -> id.replaceAll("(\\d{4})\\d{10}(\\w{4})", "$1**********$2")),
    /** 邮箱：a***@example.com */
    EMAIL(email -> {
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(atIndex);
    }),
    /** 银行卡：6222************1234 */
    BANK_CARD(card -> card.replaceAll("(\\d{4})\\d+(\\d{4})", "$1************$2"));

    private final Function<String, String> maskFunction;

    SensitiveType(Function<String, String> maskFunction) {
        this.maskFunction = maskFunction;
    }

    /**
     * 按当前脱敏类型对字符串打码。
     *
     * @param value 原始字符串
     * @return 脱敏后的字符串，入参为 null 时返回 null
     */
    public String mask(String value) {
        return value == null ? null : maskFunction.apply(value);
    }
}
