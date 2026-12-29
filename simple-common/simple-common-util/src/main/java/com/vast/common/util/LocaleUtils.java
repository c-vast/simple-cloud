package com.vast.common.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 语言标签解析与优先级协商工具类（纯 Java，供 Servlet/WebFlux 模块共用）。
 *
 * <p>语言优先级：{@code lang} 查询参数 &gt; {@code X-Lang} 请求头 &gt; {@code Accept-Language} 请求头 &gt; 默认简体中文。
 */
public final class LocaleUtils {

    /** 系统默认语言：简体中文 */
    public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;

    private static final Pattern LANGUAGE_TAG_PATTERN = Pattern.compile("^[a-zA-Z]{2,3}(-[a-zA-Z0-9]{2,8})*$");

    private LocaleUtils() {
    }

    /**
     * 解析单个语言标签（同时兼容 {@code en_US} 与 {@code en-US} 写法）。
     *
     * @param lang 语言标签
     * @return 合法时返回对应 Locale，否则返回 null
     */
    public static Locale parseLanguageTag(String lang) {
        if (lang == null || lang.trim().isEmpty()) {
            return null;
        }
        String tag = lang.trim().replace('_', '-');
        int semicolon = tag.indexOf(';');
        if (semicolon >= 0) {
            tag = tag.substring(0, semicolon).trim();
        }
        if (!LANGUAGE_TAG_PATTERN.matcher(tag).matches()) {
            return null;
        }
        Locale locale = Locale.forLanguageTag(tag);
        if (locale.getLanguage().isEmpty()) {
            return null;
        }
        return normalize(locale);
    }

    /**
     * 解析 {@code Accept-Language} 请求头，按 q 权重选择优先级最高的语言。
     *
     * @param acceptLanguage Accept-Language 请求头
     * @return 最高优先级 Locale，无法解析时返回 null
     */
    public static Locale parseAcceptLanguage(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return null;
        }
        Locale best = null;
        double bestWeight = -1.0;
        for (String part : acceptLanguage.split(",")) {
            String[] segments = part.trim().split(";");
            Locale candidate = parseLanguageTag(segments[0]);
            if (candidate == null) {
                continue;
            }
            double weight = 1.0;
            for (int i = 1; i < segments.length; i++) {
                String param = segments[i].trim();
                if (param.toLowerCase(Locale.ROOT).startsWith("q=")) {
                    try {
                        weight = Double.parseDouble(param.substring(2).trim());
                    } catch (NumberFormatException ignored) {
                        weight = 0.0;
                    }
                    break;
                }
            }
            if (weight > bestWeight) {
                bestWeight = weight;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * 按优先级协商语言环境。
     *
     * @param langParam       lang 查询参数
     * @param xLang           X-Lang 请求头
     * @param acceptLanguage  Accept-Language 请求头
     * @return 协商后的 Locale，均未命中时返回 {@link #DEFAULT_LOCALE}
     */
    public static Locale resolve(String langParam, String xLang, String acceptLanguage) {
        Locale locale = parseLanguageTag(langParam);
        if (locale != null) {
            return locale;
        }
        locale = parseLanguageTag(xLang);
        if (locale != null) {
            return locale;
        }
        locale = parseAcceptLanguage(acceptLanguage);
        return locale == null ? DEFAULT_LOCALE : locale;
    }

    /**
     * 将语言环境转换为请求头使用的语言标签。
     *
     * @param locale 语言环境
     * @return 语言标签，null 时返回默认语言标签
     */
    public static String toHeaderValue(Locale locale) {
        return (locale == null ? DEFAULT_LOCALE : locale).toLanguageTag();
    }

    private static Locale normalize(Locale locale) {
        String language = locale.getLanguage().toLowerCase(Locale.ROOT);
        if (locale.getCountry().isEmpty()) {
            if ("zh".equals(language)) {
                return Locale.SIMPLIFIED_CHINESE;
            }
            if ("en".equals(language)) {
                return Locale.US;
            }
        }
        return locale;
    }
}
