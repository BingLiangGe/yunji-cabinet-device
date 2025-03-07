package com.yunji.netty.business;


import com.alibaba.fastjson2.JSON;
import com.yunji.netty.domain.CabinetParams;
import com.yunji.netty.domain.CabinetProtocol;
import com.yunji.netty.enums.CabinetEnum;
import com.yunji.netty.enums.MessageEnum;
import com.yunji.netty.pattern.*;
import com.yunji.netty.util.BeanUtils;
import com.yunji.netty.util.SpringUtils;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.business
 * @FileName CabinetBusiness.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 17:39:01
 * @Description 硬件交互业务处理
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-07-30 17:39:01		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class InteractBusiness {
    private static final Logger logs = LoggerFactory.getLogger(InteractBusiness.class);

    private static final Map<String, Class<? extends AbstractInteract>> CABINET_HANDLER = new HashMap<>();

    static {
        //心跳
        CABINET_HANDLER.put("1", HealthyInteract.class);
        //
        CABINET_HANDLER.put("2", OperateInteract.class);
        //心跳查询
        CABINET_HANDLER.put("3", CheckedInteract.class);
        //版本
        CABINET_HANDLER.put("4", VersionInteract.class);
        //休眠
        CABINET_HANDLER.put("5", SleepInteract.class);
        //唤醒
        CABINET_HANDLER.put("6", WakeInteract.class);
        //信号强度
        CABINET_HANDLER.put("8",RssiInteract.class);
        //固件升级
        CABINET_HANDLER.put("10", UpgradeInteract.class);
        CABINET_HANDLER.put("11", UpgradeInteract.class);
        CABINET_HANDLER.put("12", UpgradeSuccess.class);
    }

    /**
     * @return AbsHandleMessage 业务处理信息
     * @Title getInstance
     * @Desc 获取帧类业务处理类
     * @Date 2024-03-28 10:20:33
     * @Param code 帧类
     */
    @SuppressWarnings("unchecked")
    private AbstractInteract getInstance(String code) {
        Assert.isTrue(CABINET_HANDLER.containsKey(code), MessageEnum.ERROR_00200010002.getInfo());
        Class<AbstractInteract> clazz = (Class<AbstractInteract>) CABINET_HANDLER.get(code);
        AbstractInteract interact = SpringUtils.getBean(clazz);
        Assert.isTrue(BeanUtils.isNotNull(interact), MessageEnum.ERROR_00200010002.getInfo());
        return interact;
    }

    /**
     * @Title handler
     * @Desc 处理器入口
     * @Date 2024-03-28 10:19:35
     * @Param ctx 通道信息
     * @Param protocol 协议信息
     */
    public void handler(ChannelHandlerContext ctx, CabinetProtocol protocol) {

        byte cmd = protocol.getCmd();
        AbstractInteract interact;
        try {
            interact = getInstance(String.valueOf(cmd));
        } catch (Exception e) {
            logs.info("【智能柜】 handler 未知业务信息【{}】", protocol);
            return;
        }
        interact.process(ctx, protocol);
    }

    /**
     * @param params 操作参数
     * @Title operate
     * @Desc 操作入口
     * @Date 2024-08-08 16:50:46.776
     */
    public boolean operate(CabinetParams params) {
        Integer code = params.getCode();
        if (code != null && code.equals(CabinetEnum.OPERATE.getCode())) {
            logs.info("InteractBusiness cabinet operate{}", JSON.toJSONString(params));
        }
        AbstractInteract interact;
        try {
            interact = getInstance(String.valueOf(code));
        } catch (Exception e) {
            logs.info("【智能柜】 operate 未知业务信息【{}】", params);
            return false;
        }
        interact.operate(params);
        return true;
    }
}