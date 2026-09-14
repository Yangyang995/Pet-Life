package com.petlife.base.listener;

import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.URLUtil;
import com.petlife.base.common.code.ErrorCodeRegister;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * <p>
 * WebServerListener <br>
 * 启动监听器 <br>
 * 用于监听Web服务器的启动和停止事件，在Web服务器启动时执行一些初始化操作，在Web服务器停止时执行一些清理操作。<br>
 * 实现方式：<br>
 * 1. 实现ServletContextListener接口，重写contextInitialized和contextDestroyed方法。<br>
 * 2. 使用@WebListener注解，将监听器注册到Web应用中。<br>
 * 3. 使用@WebServlet注解，将Servlet注册到Web应用中。<br>
 * 4. 使用@WebFilter注解，将Filter注册到Web应用中。<br>
 * 5. 使用@WebInitParam注解，设置Servlet、Filter的初始化参数。<br>
 * </p>
 *
 * @author han
 * @since 2025/11/7
 */
@Slf4j
@Component
@Order(value = 100)
public class WebServerListener implements ApplicationListener<WebServerInitializedEvent> {

    // 从配置文件注入数据源信息
    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;


    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
       // 初始化reload功能
        initReload(event.getApplicationContext());
       // 显示项目信息
        showProjectMessage(event);

    }

    public void showProjectMessage(WebServerInitializedEvent event){
        // 获取上下文和环境信息
        WebServerApplicationContext context = event.getApplicationContext();
        Environment env = context.getEnvironment();

        // 收集各种信息
        String ip = env.getProperty("server.external-ip");
        if (ip == null || ip.trim().isEmpty()) {
            ip = NetUtil.getLocalhost().getHostAddress();
        }
        Integer port = event.getWebServer().getPort();
        String contextPath = env.getProperty("server.servlet.context-path");
        if (contextPath == null) {
            contextPath = "";
        }
        //Integer port = event.getWebServer().getPort();
        //String contextPath = env.getProperty("server.servlet.context-path");
        //String profile = env.getProperty("spring.profiles.active");
        String projectName = env.getProperty("project.name","Pet-Life");
        //拼接服务地址
        String title = String.format("-------------【%s】 服务已成功启动 （%s started successfully）-------------", projectName, projectName);

        // 初始化状态码
        int codeCount = ErrorCodeRegister.initialize();

        // 构建各种URL地址
        String localhostUrl = URLUtil.normalize(String.format("http://localhost:%d%s", port, contextPath), false, true);
        String externalUrl = URLUtil.normalize(String.format("http://%s:%d%s", ip, port, contextPath), false, true);
        //String swaggerUrl = URLUtil.normalize(String.format("http://localhost:%d%s/swagger-ui/index.html", port, contextPath), false, true);
        String knife4jUrl = URLUtil.normalize(String.format("http://localhost:%d%s/doc.html", port, contextPath), false, true);

        // 打印项目信息
        log.warn("\n{}\n" +
                        "\n\t返回码初始化:\t完成{}个返回码初始化" +
                        "\n\t数据源地址:\t{}" +
                        "\n\t数据源用户:\t{}" +
                        "\n\t服务本机地址:\t{}" +
                        "\n\t服务外网地址:\t{}" +
                        "\n\tknife4j地址:\t{}" +
                        "\n-----------------------------------------------------------------------------\n",
                title, codeCount, datasourceUrl, datasourceUsername, localhostUrl, externalUrl, knife4jUrl);
    }

    // 初始化reload功能
    private void initReload(WebServerApplicationContext applicationContext) {}

}
