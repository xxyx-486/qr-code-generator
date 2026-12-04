package com.example.qrcode.servlet;

import com.example.qrcode.model.QrCodeRequest;
import com.example.qrcode.model.QrCodeResult;
import com.example.qrcode.service.QrCodeService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 二维码生成控制器。
 *
 * <p>POST /generate：接收表单 → 调用业务类生成图片 → 结果放入 request → 转发回首页展示。
 * 生成成功的图片同时存入 session，供 /image 接口预览和下载复用。</p>
 */
public class QrCodeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** session 中保存“最近一次生成的二维码图片”的键 */
    public static final String SESSION_KEY_IMAGE = "lastQrCodeImage";

    /** 视图：首页 JSP */
    private static final String VIEW = "/index.jsp";

    private final QrCodeService qrCodeService = new QrCodeService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        QrCodeRequest qrRequest = new QrCodeRequest();
        qrRequest.setContent(request.getParameter("content"));
        qrRequest.setSize(parseInt(request.getParameter("size"), QrCodeRequest.DEFAULT_SIZE));
        qrRequest.setLevel(request.getParameter("level"));
        qrRequest.normalize();

        QrCodeResult result = qrCodeService.generate(qrRequest);
        if (result.isSuccess() && result.getImageBytes() != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute(SESSION_KEY_IMAGE, result.getImageBytes());
        }

        request.setAttribute("result", result);
        request.setAttribute("form", qrRequest);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    /**
     * 直接访问 /generate 时回到首页，避免出现空白页。
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + VIEW);
    }

    private static int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
