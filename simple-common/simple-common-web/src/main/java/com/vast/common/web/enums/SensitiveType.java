package com.vast.common.web.enums;

import java.util.function.Function;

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

    public String mask(String value) {
        return value == null ? null : maskFunction.apply(value);
    }
}
