package com.example.qrcode.model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 二维码生成结果（JavaBean）。
 *
 * <p>同时承载“成功/失败 + 提示信息 + 图片数据 + 统计信息”，
 * 由 Servlet 放入 request 作用域，JSP 直接读取渲染。</p>
 */
public class QrCodeResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 是否生成成功 */
    private boolean success;

    /** 提示信息：成功时是“生成成功”，失败时是具体原因 */
    private String message = "";

    /** 二维码承载的原始内容 */
    private String content = "";

    /** 图片边长（像素） */
    private int size;

    /** 纠错等级 L/M/Q/H */
    private String level = "M";

    /** 二维码版本号（1 ~ 40） */
    private int version;

    /** 去掉静区后的模块数，例如 Version 3 为 29 */
    private int modules;

    /** 生成时间（毫秒时间戳） */
    private long generatedAt;

    /** PNG 图片字节，供 /image 接口输出与下载 */
    private byte[] imageBytes;

    /** Base64 Data URI，直接写进 img 的 src，实现“二维码显示在当前页面” */
    private String dataUri = "";

    public QrCodeResult() {
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public int getModules() {
        return modules;
    }

    public void setModules(int modules) {
        this.modules = modules;
    }

    public long getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(long generatedAt) {
        this.generatedAt = generatedAt;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public void setImageBytes(byte[] imageBytes) {
        this.imageBytes = imageBytes;
    }

    public String getDataUri() {
        return dataUri;
    }

    public void setDataUri(String dataUri) {
        this.dataUri = dataUri;
    }

    /** 内容按 UTF-8 编码后的字节数 */
    public int getContentBytes() {
        return content == null ? 0 : content.getBytes(StandardCharsets.UTF_8).length;
    }

    /** 纠错等级的中文说明，供 JSP 直接展示 */
    public String getLevelText() {
        switch (level == null ? "" : level) {
            case "L":
                return "L（低，约可修复 7% 的破损）";
            case "Q":
                return "Q（较高，约可修复 25% 的破损）";
            case "H":
                return "H（高，约可修复 30% 的破损）";
            case "M":
            default:
                return "M（中，约可修复 15% 的破损）";
        }
    }

    /** 生成时间的展示格式 */
    public String getGeneratedAtText() {
        if (generatedAt <= 0) {
            return "-";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(generatedAt));
    }

    /** 内容过长时截断，避免把页面撑坏（完整内容仍在二维码里） */
    public String getContentPreview() {
        if (content == null) {
            return "";
        }
        return content.length() <= 60 ? content : content.substring(0, 60) + " ……";
    }

    @Override
    public String toString() {
        return "QrCodeResult{success=" + success + ", message='" + message + "', version=" + version + "}";
    }
}
