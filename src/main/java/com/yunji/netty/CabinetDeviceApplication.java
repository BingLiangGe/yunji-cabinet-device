package com.yunji.netty;

import com.yunji.netty.util.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji
 * @FileName ProxyApplication.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-02 10:09:27
 * @Description 代理启动类
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-08-02 10:09:27		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@EnableAsync
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class CabinetDeviceApplication {
    private static final Logger logs = LoggerFactory.getLogger(CabinetDeviceApplication.class);

    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext application = SpringApplication.run(CabinetDeviceApplication.class, args);
        Environment env = application.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        String netty = env.getProperty("netty.port");
        String path = BeanUtils.getString(env.getProperty("server.servlet.context-path"));
        String build = "\n----------------------------------------------------------\n\t" +
                "Application YUNJI Mall is running! Access URLs:\n\t" +
                "Native APIs: http://localhost:{}{} \n\t" +
                "Remote APIs: http://{}:{}{} \n\t" +
                "Knife4j文档 : http://{}:{}{}doc.html \n\t" +
                "智能柜交互端口: {}:{}" +
                "\n----------------------------------------------------------\n";
        logs.info(build, port, path, ip, port, path, ip, port, path, ip, netty);
    }
}