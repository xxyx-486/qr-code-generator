package com.example.qrcode.model;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/**
 * 二维码生成请求参数（JavaBean）。
 *
 * <p>负责把表单提交的原始字符串整理成合法的业务参数，并给出友好的校验提示，
 * 这样 Servlet 只做“取参数 + 调用业务 + 转发”，业务规则集中在模型类里。</p>
 */
public class QrCodeRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 内容最多允许的字符数（与页面 textarea 的 maxlength 保持一致） */
    public static final int MAX_CONTENT_LENGTH = 1000;

    /** 图片边长范围（像素） */
    public static final int MIN_SIZE = 200;
    public static final int MAX_SIZE = 800;
    public static final int DEFAULT_SIZE = 300;

    /** 默认纠错等级 */
    public static final String DEFAULT_LEVEL = "M";

    /** 二维码内容：一段文字、一个网址、一段电话号码等 */
    private String content = "";

    /** 生成图片的边长（像素），取值 200 ~ 800 */
    private int size = DEFAULT_SIZE;

    /** 纠错等级：L / M / Q / H */
    private String level = DEFAULT_LEVEL;

    public QrCodeRequest() {
    }

    public QrCodeRequest(String content, int size, String level) {
        this.content = content;
        this.size = size;
        this.level = level;
        normalize();
    }

    /**
     * 归一化：把外部传入的不可靠参数修正为合法值。
     * 该方法不返回错误，只负责“兜底”，真正的校验交给 {@link #validate()}。
     */
    public void normalize() {
        if (content == null) {
            content = "";
        }
        // 只去掉首尾空白，保留用户输入中的换行（多行文本也能生成二维码）
        content = content.trim();

        if (level == null) {
            level = DEFAULT_LEVEL;
        }
        level = level.trim().toUpperCase();
        if (!"L".equals(level) && !"M".equals(level) && !"Q".equals(level) && !"H".equals(level)) {
            level = DEFAULT_LEVEL;
        }

        if (size < MIN_SIZE) {
            size = MIN_SIZE;
        }
        if (size > MAX_SIZE) {
            size = MAX_SIZE;
        }
    }

    /**
     * 业务校验。
     *
     * @return 校验失败的提示信息；返回 {@code null} 表示校验通过
     */
    public String validate() {
        if (content.isEmpty()) {
            return "请输入要生成二维码的内容";
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            return "内容最多 " + MAX_CONTENT_LENGTH + " 个字符，请精简后重试";
        }
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        int limit = maxBytesOf(level);
        if (bytes.length > limit) {
            return "当前纠错等级（" + level + "）最多支持约 " + limit
                    + " 字节内容（1 个中文约 3 字节），请缩短内容或降低纠错等级";
        }
        return null;
    }

    /**
     * 各纠错等级下二维码能容纳的最大字节数（按 QR Code 版本 40 的容量保守取值）。
     */
    private static int maxBytesOf(String level) {
        switch (level) {
            case "H":
                return 1200;
            case "Q":
                return 1600;
            case "M":
                return 2200;
            case "L":
            default:
                return 2800;
        }
    }

    /**
     * 内容按 UTF-8 编码后的字节数，用于页面展示“内容长度”。
     */
    public int getContentBytes() {
        if (content == null) {
            return 0;
        }
        try {
            return content.getBytes("UTF-8").length;
        } catch (UnsupportedEncodingException e) {
            return content.getBytes(StandardCharsets.UTF_8).length;
        }
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "QrCodeRequest{size=" + size + ", level='" + level + "', contentLength=" + content.length() + "}";
    }
}
