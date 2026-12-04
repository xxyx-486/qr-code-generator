<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.example.qrcode.model.QrCodeRequest" %>
<%@ page import="com.example.qrcode.model.QrCodeResult" %>
<%@ page import="com.example.qrcode.util.HtmlUtils" %>
<%
    String ctx = request.getContextPath();

    // form：本次提交的参数（用于回显输入框）；result：本次生成结果（可能为空，表示首次进入页面）
    QrCodeRequest form = (QrCodeRequest) request.getAttribute("form");
    QrCodeResult result = (QrCodeResult) request.getAttribute("result");

    String content = form == null ? "" : form.getContent();
    int size = form == null ? QrCodeRequest.DEFAULT_SIZE : form.getSize();
    String level = form == null ? QrCodeRequest.DEFAULT_LEVEL : form.getLevel();

    boolean hasResult = result != null;
    boolean hasImage = hasResult && result.isSuccess();
    boolean hasError = hasResult && !result.isSuccess();
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>在线二维码生成器 | Servlet + JSP</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/style.css">
</head>
<body>
<div class="page">

    <header class="page-header">
        <div class="logo">▦</div>
        <div>
            <h1>在线二维码生成器</h1>
            <p class="subtitle">输入文字或网址，点击生成，二维码直接显示在当前页面</p>
        </div>
        <div class="tech-tags">
            <span>Servlet 4.0</span>
            <span>JSP 2.3</span>
            <span>ZXing 3.5</span>
        </div>
    </header>

    <% if (hasError) { %>
    <div class="alert alert-error" role="alert">
        <strong>提示：</strong><%= HtmlUtils.escape(result.getMessage()) %>
    </div>
    <% } %>

    <main class="layout">

        <!-- 左栏：输入区 -->
        <section class="card">
            <h2 class="card-title"><span class="step">1</span> 输入二维码内容</h2>

            <form id="qrForm" action="<%= ctx %>/generate" method="post" autocomplete="off">
                <label class="field-label" for="content">内容</label>
                <textarea id="content" name="content" rows="7" maxlength="1000"
                          placeholder="例如：https://www.example.com&#10;或者一段中文文本、电话号码、WiFi 信息……"><%= HtmlUtils.escape(content) %></textarea>

                <div class="field-foot">
                    <span class="hint">支持文字、网址、电话等，UTF-8 编码</span>
                    <span class="counter"><span id="charCount">0</span> / 1000</span>
                </div>

                <div class="examples">
                    <span class="hint">快速填充：</span>
                    <button type="button" class="chip" data-value="https://www.example.com">网址</button>
                    <button type="button" class="chip" data-value="你好，这是我的第一个二维码！">中文文本</button>
                    <button type="button" class="chip" data-value="TEL:+8613800138000">电话</button>
                </div>

                <div class="field-row">
                    <div class="field">
                        <label class="field-label" for="size">图片尺寸</label>
                        <select id="size" name="size">
                            <option value="200" <%= size == 200 ? "selected" : "" %>>200 × 200 px</option>
                            <option value="300" <%= size == 300 ? "selected" : "" %>>300 × 300 px</option>
                            <option value="400" <%= size == 400 ? "selected" : "" %>>400 × 400 px</option>
                            <option value="500" <%= size == 500 ? "selected" : "" %>>500 × 500 px</option>
                        </select>
                    </div>
                    <div class="field">
                        <label class="field-label" for="level">纠错等级</label>
                        <select id="level" name="level">
                            <option value="L" <%= "L".equals(level) ? "selected" : "" %>>L（低，7%）</option>
                            <option value="M" <%= "M".equals(level) ? "selected" : "" %>>M（中，15%）</option>
                            <option value="Q" <%= "Q".equals(level) ? "selected" : "" %>>Q（较高，25%）</option>
                            <option value="H" <%= "H".equals(level) ? "selected" : "" %>>H（高，30%）</option>
                        </select>
                    </div>
                </div>
                <p class="hint hint-block">纠错等级越高，二维码被遮挡或磨损后越容易被识别，但图案也更密集。</p>

                <button type="submit" class="btn btn-primary" id="submitBtn">生成二维码</button>
            </form>
        </section>

        <!-- 右栏：结果区 -->
        <section class="card">
            <h2 class="card-title"><span class="step">2</span> 生成结果</h2>

            <% if (hasImage) { %>
            <div class="preview">
                <img class="qr-image" src="<%= result.getDataUri() %>" alt="生成的二维码"
                     width="<%= result.getSize() %>" height="<%= result.getSize() %>">
            </div>

            <dl class="meta">
                <div class="meta-item">
                    <dt>内容</dt>
                    <dd class="meta-content"><%= HtmlUtils.escape(result.getContentPreview()) %></dd>
                </div>
                <div class="meta-item">
                    <dt>版本 / 模块</dt>
                    <dd>Version <%= result.getVersion() %>（<%= result.getModules() %> × <%= result.getModules() %> 模块）</dd>
                </div>
                <div class="meta-item">
                    <dt>纠错等级</dt>
                    <dd><%= HtmlUtils.escape(result.getLevelText()) %></dd>
                </div>
                <div class="meta-item">
                    <dt>内容长度</dt>
                    <dd><%= result.getContentBytes() %> 字节</dd>
                </div>
                <div class="meta-item">
                    <dt>图片尺寸</dt>
                    <dd><%= result.getSize() %> × <%= result.getSize() %> px</dd>
                </div>
                <div class="meta-item">
                    <dt>生成时间</dt>
                    <dd><%= result.getGeneratedAtText() %></dd>
                </div>
            </dl>

            <div class="actions">
                <a class="btn btn-ghost" href="<%= ctx %>/image?download=1">下载 PNG</a>
                <a class="btn btn-ghost" href="<%= ctx %>/image" target="_blank" rel="noopener">新窗口打开</a>
            </div>
            <% } else { %>
            <div class="empty">
                <div class="empty-icon">▦</div>
                <p class="empty-title">还没有生成二维码</p>
                <p class="hint">在左侧输入内容后点击「生成二维码」，结果会显示在这里</p>
            </div>
            <% } %>
        </section>

    </main>

    <footer class="page-footer">
        Java Web 课程作业 · Servlet + JSP + ZXing · 图片由服务端实时渲染，不依赖第三方接口
    </footer>
</div>

<script src="<%= ctx %>/static/js/main.js"></script>
</body>
</html>
