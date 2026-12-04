package com.example.qrcode;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;

/**
 * 启动类：用内嵌 Tomcat 运行本项目。
 *
 * <p>在 IDEA 里直接右键运行本类的 main 方法即可，不需要额外安装/配置 Tomcat 服务器：
 * 容器会加载 src/main/webapp 作为 Web 根目录，并把 target/classes 当作 WEB-INF/classes。</p>
 *
 * <p>端口可通过 -Dserver.port=8081 或第一个命令行参数指定。</p>
 */
public class QrCodeApplication {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        int port = resolvePort(args);

        File projectDir = new File(System.getProperty("user.dir"));
        File webappDir = new File(projectDir, "src/main/webapp");
        File classesDir = new File(projectDir, "target/classes");

        if (!webappDir.isDirectory()) {
            System.err.println("× 找不到 Web 目录：" + webappDir.getAbsolutePath());
            System.err.println("  请在项目根目录（含 pom.xml 的目录）下运行，");
            System.err.println("  或把 IDEA 运行配置中的 Working directory 设为 $MODULE_DIR$。");
            System.exit(1);
        }

        try {
            ensurePortAvailable(port);

            Tomcat tomcat = new Tomcat();
            tomcat.setBaseDir(new File(projectDir, "target/tomcat").getAbsolutePath());
            tomcat.setPort(port);
            // Tomcat 9 需要显式创建 Connector，否则内嵌模式不会监听端口
            tomcat.getConnector();

            Context context = tomcat.addWebapp("", webappDir.getAbsolutePath());

            // 把编译输出目录映射为 WEB-INF/classes，容器才能找到 Servlet 类
            WebResourceRoot resources = new StandardRoot(context);
            if (classesDir.isDirectory()) {
                resources.addPreResources(new DirResourceSet(
                        resources, "/WEB-INF/classes", classesDir.getAbsolutePath(), "/"));
            }
            context.setResources(resources);

            tomcat.start();
            printBanner(port);
            openBrowser(port);
            // 阻塞主线程，直到控制台按 Ctrl+C 结束
            tomcat.getServer().await();
        } catch (Exception e) {
            Throwable rootCause = rootCause(e);
            if (rootCause instanceof BindException) {
                System.err.println("× 端口 " + port + " 已被占用，可用 -Dserver.port=8081 换一个端口后重试。");
            } else {
                System.err.println("× 启动失败：" + rootCause);
                e.printStackTrace();
            }
            System.exit(1);
        }
    }

    /**
     * 启动前先探测端口：被占用时直接给出明确提示，避免出现“日志报错但界面说启动成功”的误导。
     */
    private static void ensurePortAvailable(int port) {
        try (ServerSocket socket = new ServerSocket()) {
            socket.bind(new InetSocketAddress("0.0.0.0", port), 1);
        } catch (IOException e) {
            System.err.println("× 端口 " + port + " 已被占用（可能已有 Tomcat、其他项目或代理程序在运行）。");
            System.err.println("  换一个端口再启动，例如：在运行配置的 VM options 中加 -Dserver.port=8081，");
            System.err.println("  或先结束占用该端口的进程。");
            System.exit(1);
        }
    }

    private static int resolvePort(String[] args) {
        int port = DEFAULT_PORT;
        String property = System.getProperty("server.port");
        if (property != null) {
            port = parseInt(property, port);
        }
        if (args.length > 0) {
            port = parseInt(args[0], port);
        }
        return port;
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue;
        }
    }

    private static void printBanner(int port) {
        String url = "http://localhost:" + port + "/";
        System.out.println();
        System.out.println("========================================================");
        System.out.println("  二维码生成系统启动成功");
        System.out.println("  访问地址：" + url);
        System.out.println("  停止服务：在控制台按 Ctrl + C");
        System.out.println("========================================================");
        System.out.println();
    }

    private static void openBrowser(int port) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:" + port + "/"));
            }
        } catch (Exception ignored) {
            // 服务器/无桌面环境打开浏览器失败属于正常情况，忽略即可
        }
    }

    private static Throwable rootCause(Throwable throwable) {
        Throwable cause = throwable;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }
}
