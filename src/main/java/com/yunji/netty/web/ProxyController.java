package com.yunji.netty.web;

import com.alibaba.fastjson2.JSON;
import com.yunji.netty.business.InteractBusiness;
import com.yunji.netty.business.ProxyBusiness;
import com.yunji.netty.cache.RedisCache;
import com.yunji.netty.domain.CabinetParams;
import com.yunji.netty.domain.Result;
import com.yunji.netty.tools.BiDirectionHashMap;
import com.yunji.netty.tools.ChannelHashMap;
import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.web
 * @FileName ProxyController.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-06 14:28:07
 * @Description 硬件交互
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-08-06 14:28:07		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@RestController
//@Api(tags = "交互端-硬件交互")
@RequestMapping("/proxy/gateway")
public class ProxyController {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected HttpServletRequest request;
    @Resource
    protected HttpServletResponse response;
    @Resource
    protected RedisCache redisCache;
    @Resource
    ProxyBusiness proxy;
    @Resource
    InteractBusiness interact;

    @PostMapping(value = "/cabinet")
    public Result<String> cabinet(@RequestBody CabinetParams params) {
        logger.info("ProxyController cabinet params:{}", JSON.toJSONString(params));
        interact.operate(params);
        return Result.success("处理成功");
    }

    @PostMapping(value = "/upload")
    public Result<String> upload(@RequestParam String path, @RequestParam(value = "file") MultipartFile file) {
        proxy.upload(path, file);
        return Result.success("处理成功");
    }

    @GetMapping(value = "/status/{imei}")
    public boolean status(@PathVariable String imei) {
        boolean contains = ChannelHashMap.contains(imei);
        logger.info("ProxyController status params:{},isOnline:{}", imei, contains);
        return contains;
    }

    @GetMapping(value = "/statusList")
    public BiDirectionHashMap<String, Channel> statusList() {
        return ChannelHashMap.getMap();
    }
}