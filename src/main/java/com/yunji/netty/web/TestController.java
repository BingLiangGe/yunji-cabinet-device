package com.yunji.netty.web;

import com.yunji.netty.domain.Result;
import com.yunji.netty.service.ICabinetService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/11/2 17:04
 * @description : TODO
 **/
@RestController
@RequestMapping("/proxy/gateway")
public class TestController
{
    @Resource
    private ICabinetService cabinetService;

    @RequestMapping(value = "/testCabinetOnline")
    public Result<String> testCabinetOnline() {
        cabinetService.cabinetOnline("861561065606948",new Date());
        return Result.success("test");
    }

    @RequestMapping(value = "/testCabinetOffline")
    public Result<String> testCabinetOffline() {
        cabinetService.cabinetOffline("861561065606948",new Date());
        return Result.success("test");
    }
}
