package com.yunji.netty.business;

import com.yunji.netty.cache.RedisCache;
import com.yunji.netty.util.FileUploadUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.business
 * @FileName ProxyBusiness.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-13 11:06:20
 * @Description 代理业务处理
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-08-13 11:06:20		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class ProxyBusiness {
    protected final Logger logs = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected RedisCache redisCache;
    @Resource
    protected HttpServletRequest request;
    @Resource
    protected HttpServletResponse response;
    @Resource
    protected PlatformTransactionManager transaction;
    @Value("${application.upload}")
    private String upload;

    public void upload(String path, MultipartFile file) {
        boolean b = false;
        try {
//            logs.info("【文件上传】同步地址:{}", path);
            String suffix = FileUploadUtils.getExtension(file);
            logs.info("【文件上传】文件后缀:{}", suffix);
            Assert.isTrue("bin".equalsIgnoreCase(suffix), "文件格式不支持");
            String location = upload + path;
            logs.info("【文件上传】本地地址:{}", suffix);
            File f = new File(location);
            if (f.exists()) {
                return;
            }

            int index = location.lastIndexOf(File.separator) + 1;
            String filename = location.substring(index);
            String folder = location.substring(0, index);
            String address = FileUploadUtils.getAbsoluteFile(folder, filename).getAbsolutePath();
            logs.info("【文件上传】目录地址:{},文件名称:{}", folder, filename);
            file.transferTo(Paths.get(address));
            b = true;
        } catch (IOException e) {
            logs.error("【文件上传】上传失败:{}", path, e);
        }
        Assert.isTrue(b, "上传失败");
    }
}