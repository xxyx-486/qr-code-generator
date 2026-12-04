package com.example.qrcode.service;

import com.example.qrcode.model.QrCodeRequest;
import com.example.qrcode.model.QrCodeResult;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;

/**
 * 二维码生成业务类（无状态，可被多个请求线程同时调用）。
 *
 * <p>职责：把“内容 + 尺寸 + 纠错等级”渲染成 PNG 图片，并回填统计信息。</p>
 */
public class QrCodeService {

    /** 静区（二维码四周必须保留的空白）宽度，单位为模块；4 个模块是行业推荐值 */
    private static final int QUIET_ZONE = 4;

    /**
     * 生成二维码。
     *
     * <p>无论成功或失败都返回一个 {@link QrCodeResult}，由调用方决定如何展示，
     * 业务异常不会以 500 页面的形式抛给用户。</p>
     */
    public QrCodeResult generate(QrCodeRequest request) {
        QrCodeResult result = new QrCodeResult();
        result.setContent(request.getContent());
        result.setSize(request.getSize());
        result.setLevel(request.getLevel());
        result.setGeneratedAt(System.currentTimeMillis());
        result.setSuccess(false);

        String error = request.validate();
        if (error != null) {
            result.setMessage(error);
            return result;
        }

        try {
            ErrorCorrectionLevel level = ErrorCorrectionLevel.valueOf(request.getLevel());
            RenderedQrCode qrCode = render(request.getContent(), request.getSize(), level);

            result.setSuccess(true);
            result.setMessage("生成成功");
            result.setImageBytes(qrCode.png);
            result.setDataUri("data:image/png;base64," + Base64.getEncoder().encodeToString(qrCode.png));
            result.setVersion(qrCode.version);
            result.setModules(qrCode.modules);
        } catch (WriterException e) {
            // 内容超过该纠错等级/版本矩阵的容量时抛出
            result.setMessage("生成失败：内容超出二维码容量，请缩短内容或降低纠错等级");
        } catch (IOException | RuntimeException e) {
            result.setMessage("生成失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 渲染二维码图片。
     *
     * <p>关键点：先编码一次取到“模块数”，再按整数倍数重新编码，
     * 保证每个模块都是整数像素、大小一致，扫出来边缘清晰不模糊。</p>
     */
    private RenderedQrCode render(String content, int size, ErrorCorrectionLevel level)
            throws WriterException, IOException {

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, level);
        hints.put(EncodeHintType.MARGIN, QUIET_ZONE);

        QRCodeWriter writer = new QRCodeWriter();

        // 第一步：用最小尺寸编码，得到“含静区的模块数”
        BitMatrix probe = writer.encode(content, BarcodeFormat.QR_CODE, 1, 1, hints);
        int modulesWithQuietZone = probe.getWidth();

        // 每个模块放大到整数像素，保证图案锐利不模糊
        int moduleSize = Math.max(1, size / modulesWithQuietZone);
        int qrSize = modulesWithQuietZone * moduleSize;

        // 第二步：按“1 像素 = 1 模块”重新编码，得到只含逻辑模块的矩阵
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE,
                modulesWithQuietZone, modulesWithQuietZone, hints);

        // 第三步：画到 size × size 的白色画布中央
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, size, size);
            graphics.setColor(Color.BLACK);
            int offset = (size - qrSize) / 2;
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    if (matrix.get(x, y)) {
                        graphics.fillRect(offset + x * moduleSize, offset + y * moduleSize, moduleSize, moduleSize);
                    }
                }
            }
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", outputStream);

        RenderedQrCode qrCode = new RenderedQrCode();
        qrCode.png = outputStream.toByteArray();
        qrCode.modules = modulesWithQuietZone - QUIET_ZONE * 2;
        // 版本号与模块数关系：模块数 = 17 + 4 × 版本号（Version 1 为 21 × 21 模块）
        qrCode.version = (qrCode.modules - 17) / 4;
        return qrCode;
    }

    /**
     * 简易的二维码图片容器，避免为了两个统计字段再单独定义一个模型类。
     */
    private static final class RenderedQrCode {
        private byte[] png;
        private int modules;
        private int version;
    }
}
