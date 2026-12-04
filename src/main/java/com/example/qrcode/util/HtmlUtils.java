package com.example.qrcode.util;

/**
 * HTML 转义工具。
 *
 * <p>JSP 中把用户输入回显到页面（textarea 内容、结果信息）之前必须先转义，
 * 防止输入中出现 &lt;script&gt; 等内容造成 XSS。</p>
 */
public final class HtmlUtils {

    private HtmlUtils() {
    }

    /**
     * 转义 HTML 特殊字符，保留换行（换行由 CSS 的 white-space 控制显示）。
     */
    public static String escape(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&':
                    builder.append("&amp;");
                    break;
                case '<':
                    builder.append("&lt;");
                    break;
                case '>':
                    builder.append("&gt;");
                    break;
                case '"':
                    builder.append("&quot;");
                    break;
                case '\'':
                    builder.append("&#39;");
                    break;
                default:
                    builder.append(c);
            }
        }
        return builder.toString();
    }
}
