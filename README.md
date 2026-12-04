# 在线二维码生成系统（Servlet + JSP）

一个基于 **Servlet + JSP** 的经典 Java Web 小项目：输入任意文字或网址，点击按钮即可在**当前页面**看到生成的二维码，并支持下载 PNG。

- 服务端使用 **ZXing** 实时渲染二维码，不调用任何第三方在线接口
- 采用 **Servlet + JSP + JavaBean** 的 MVC 分层结构，配合 Filter 统一编码
- 项目自带**内嵌 Tomcat 启动类**，在 IDEA 中直接 Run 即可访问，无需单独安装配置 Tomcat

> 详细的需求分析、设计思路、测试记录见 [`docs/需求分析与设计说明.md`](docs/需求分析与设计说明.md)

---

## 一、环境要求

| 项目 | 要求 |
| --- | --- |
| JDK | 8 及以上（实测 JDK 11 / 17） |
| Maven | 3.6 及以上 |
| IDE | IntelliJ IDEA（社区版即可） |
| Web 容器 | 项目内置 Tomcat 9.0.124，**无需单独安装** |
| 网络 | 首次运行需下载 Maven 依赖（约 20 MB） |

---

## 二、在 IDEA 中运行（推荐，3 步）

**第 1 步：导入项目**

解压后，IDEA 选择 `File → Open`，选中 `qr-code-generator` 目录（或直接选中里面的 `pom.xml`），
IDEA 会自动识别为 Maven 项目并下载依赖，右下角进度条走完即可。

**第 2 步：运行启动类**

打开 `src/main/java/com/example/qrcode/QrCodeApplication.java`，点击 `main` 方法左侧的绿色三角 → `Run 'QrCodeApplication.main()'`。

**第 3 步：访问页面**

控制台出现下面内容就说明启动成功，浏览器打开对应地址即可：

```
========================================================
  二维码生成系统启动成功
  访问地址：http://localhost:8080/
  停止服务：在控制台按 Ctrl + C
========================================================
```

### 两个注意事项

1. **工作目录必须是项目根目录**（含 `pom.xml` 的那一层）。IDEA 新建运行配置时默认就是 `$MODULE_DIR$`，一般无需修改；
   如果控制台提示「找不到 Web 目录」，检查 `Run → Edit Configurations → Working directory`。
2. **端口被占用**：在运行配置的 `VM options` 里加 `-Dserver.port=8081`，重启后访问 `http://localhost:8081/`。
   程序启动前会检测端口，被占用时会直接给出提示而不是「假装启动成功」。

---

## 三、命令行运行（可选）

```bash
# 1. 编译打包
mvn clean package

# 2. 导出依赖 classpath
mvn dependency:build-classpath -Dmdep.outputFile=cp.txt

# 3. 启动（Windows 用分号分隔，Linux/Mac 用冒号）
java -cp "target/classes:$(cat cp.txt)" com.example.qrcode.QrCodeApplication
```

也可以只打包 war，部署到**独立安装的 Tomcat 9**（注意必须是 Tomcat 9，不是 Tomcat 10）：

```bash
mvn clean package
cp target/qr-code-generator.war $TOMCAT_HOME/webapps/
# 访问 http://localhost:8080/qr-code-generator/
```

war 包已排除内嵌容器相关 jar，不会与外部 Tomcat 冲突。

---

## 四、目录结构

```
qr-code-generator/
├── pom.xml                                  Maven 配置（war 打包 + 内嵌 Tomcat）
├── README.md                                本文件：运行说明
├── docs/
│   ├── 需求分析与设计说明.md                 作业文档：需求分析、设计、测试
│   └── images/                             页面截图
└── src/main/
    ├── java/com/example/qrcode/
    │   ├── QrCodeApplication.java           启动类（内嵌 Tomcat）
    │   ├── filter/CharacterEncodingFilter.java   统一 UTF-8 编码
    │   ├── model/QrCodeRequest.java         请求参数 JavaBean（校验、归一化）
    │   ├── model/QrCodeResult.java          生成结果 JavaBean
    │   ├── service/QrCodeService.java       业务层：ZXing 编码 + 图片渲染
    │   ├── servlet/QrCodeServlet.java       控制器：POST /generate
    │   ├── servlet/QrImageServlet.java      控制器：GET /image
    │   └── util/HtmlUtils.java              HTML 转义，防 XSS
    └── webapp/
        ├── index.jsp                        唯一页面：输入 + 预览（含结果回显）
        ├── static/css/style.css             页面样式
        ├── static/js/main.js                字数统计、快速填充、防重复提交
        └── WEB-INF/web.xml                  Servlet / Filter / 会话配置
```

---

## 五、功能与接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/` | 首页（`index.jsp`），输入表单 + 结果区 |
| POST | `/generate` | 接收 `content`、`size`、`level`，生成二维码后**转发回首页**，二维码显示在页面右侧 |
| GET | `/image` | 输出最近一次生成的 PNG（预览用） |
| GET | `/image?download=1` | 以附件形式下载 `qrcode.png` |

表单参数：

| 参数 | 取值 | 默认 | 说明 |
| --- | --- | --- | --- |
| `content` | 1 ~ 1000 字符 | 必填 | 二维码内容，UTF-8 编码 |
| `size` | 200 / 300 / 400 / 500 | 300 | 图片边长（像素） |
| `level` | L / M / Q / H | M | 纠错等级，越高越抗遮挡 |

---

## 六、实现要点

1. **二维码显示在当前页面**：Servlet 生成 PNG 后做 Base64 编码，以 `data:image/png;base64,...` 写入 `<img src>`，
   页面无需二次请求即可显示，刷新或下载都不会重新生成。
2. **模块整数像素渲染**：先用 `1×1` 尺寸编码拿到模块数，再按整数倍数重新编码并绘制到目标画布，
   避免 ZXing 直接拉伸导致某些模块宽 3px、某些宽 4px 的锯齿问题，二维码边缘锐利、识别率高。
3. **分层与职责**：JSP 只负责展示，Servlet 只负责取参/调用/转发，`QrCodeService` 承载业务，`QrCodeRequest/Result` 承载数据。
4. **输入校验**：空内容、超长内容、超出容量、非法尺寸/等级都会被拦截并给出中文提示，业务异常不会变成 500 错误页。
5. **安全**：所有回显内容经 `HtmlUtils.escape` 转义，防止 `<script>` 注入；图片只从 session 读取，不暴露服务器路径。

---

## 七、常见问题

| 现象 | 原因与解决办法 |
| --- | --- |
| 中文显示为乱码 | 确认 `web.xml` 中 `CharacterEncodingFilter` 生效、JSP 的 `pageEncoding="UTF-8"`，IDEA 的 `File Encodings` 全部设为 UTF-8 |
| 启动报「找不到 Web 目录」 | 运行配置的 Working directory 不是项目根目录，改成 `$MODULE_DIR$` |
| 端口被占用 | VM options 加 `-Dserver.port=8081` |
| 依赖下载很慢或失败 | 项目已优先使用阿里云仓库；若仍失败，检查网络/代理，或在 `~/.m2/settings.xml` 配置镜像 |
| 部署到 Tomcat 10 报 `ClassNotFoundException: javax.servlet.*` | Tomcat 10 改用 `jakarta.servlet` 命名空间，本项目基于 Servlet 4.0（`javax`），请使用 **Tomcat 9** |
| JSP 页面首次访问较慢 | 正常现象，Jasper 需要把 JSP 编译成 Servlet，之后会走缓存 |

---

## 八、提交内容清单

| 内容 | 位置 |
| --- | --- |
| 需求分析 | `docs/需求分析与设计说明.md` 第二章 |
| 设计思路 | `docs/需求分析与设计说明.md` 第三章 |
| 全套源代码 | `src/main/java`、`src/main/webapp`、`pom.xml` |
| 测试记录 | `docs/需求分析与设计说明.md` 第五章 |
