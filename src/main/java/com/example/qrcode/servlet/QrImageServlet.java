package com.example.qrcode.servlet;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 二维码图片输出控制器。
 *
 * <p>GET /image            以 image/png 预览最近一次生成的二维码
 * <br>GET /image?download=1 以附件形式下载 qrcode.png</p>
 *
 * <p>图片直接从 session 读取，不落盘、不暴露文件路径。</p>
 */
public class QrImageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        byte[] image = session == null ? null : (byte[]) session.getAttribute(QrCodeServlet.SESSION_KEY_IMAGE);

        if (image == null || image.length == 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "还没有生成二维码，请先回到首页输入内容并点击“生成二维码”。");
            return;
        }

        boolean download = "1".equals(request.getParameter("download"))
                || "true".equalsIgnoreCase(request.getParameter("download"));

        response.setContentType("image/png");
        response.setContentLength(image.length);
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        if (download) {
            response.setHeader("Content-Disposition", "attachment; filename=\"qrcode.png\"");
        }

        try (OutputStream out = response.getOutputStream()) {
            out.write(image);
            out.flush();
        }
    }
}
