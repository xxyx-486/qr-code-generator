package com.example.qrcode.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 统一字符编码过滤器。
 *
 * <p>在读取任何请求参数之前把编码设为 UTF-8，避免中文内容（例如“你好，二维码”）
 * 在 POST 提交时变成乱码。JSP 的响应编码由页面自身的 pageEncoding 控制。</p>
 */
public class CharacterEncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) {
        String initParameter = filterConfig.getInitParameter("encoding");
        if (initParameter != null && !initParameter.trim().isEmpty()) {
            this.encoding = initParameter.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
