package com.yunji.netty.pattern;


import com.yunji.netty.cache.RedisCache;
import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.domain.CabinetParams;
import com.yunji.netty.domain.CabinetProtocol;
import com.yunji.netty.enums.MessageEnum;
import com.yunji.netty.service.ICabinetService;
import com.yunji.netty.service.IUpgradeFileService;
import com.yunji.netty.service.IUpgradeInfoService;
import com.yunji.netty.service.IUpgradeTaskService;
import com.yunji.netty.tools.ChannelHashMap;
import com.yunji.netty.util.*;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Date;

import static com.yunji.netty.constant.CabinetCode.CABINET_ALIVE;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName AbsHandleMessage.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 抽象消息模板
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-25 10:44:17		1.0					业务消息体
 * @since JDK 1.8.0_202
 */
public abstract class AbstractInteract {
    public static final String CABINET_SIGN = "ul5pXV7sxt126688";
    protected static final short HEAD_DATA = 118;
    private static final String FORMAT_TIME = "yyyy-MM-dd HH:mm:ss";
    protected final Logger logs = LoggerFactory.getLogger(this.getClass());
    @Resource
    protected RedisCache redisCache;
    @Resource
    protected ICabinetService containerService;
    @Resource
    protected IUpgradeInfoService upgradeInfoService;
    @Resource
    protected IUpgradeTaskService upgradeTaskService;
    @Resource
    protected IUpgradeFileService upgradeFileService;

    protected abstract void handler(ChannelHandlerContext ctx, CabinetMessage message) throws FileNotFoundException;

    /**
     * @param protocol 智能柜信息
     * @Title verify
     * @Desc 验证消息的完整性
     * @Date 2024-07-30 18:07:09.355
     */
    protected void verify(CabinetProtocol protocol) {
        logs.debug("AbstractInteract verify" + JsonUtil.toJsonString(protocol));
        if (!BeanUtils.equals(String.valueOf(protocol.getCmd()), "10", "11", "12")) {
            String text = new String(protocol.getContent(), UTF_8);
            Assert.isTrue(text.contains(","), MessageEnum.ERROR_00100010001.getInfo());
            int index = text.lastIndexOf(",") + 1;
            String context = text.substring(0, index);
            String sign = text.substring(index);
            String result = Md5Utils.hash(context + CABINET_SIGN);
            logs.debug("上报验签:{},解密验签:{}", sign, result);
            Assert.isTrue(result.equals(sign), MessageEnum.ERROR_00100010001.getInfo());
        }
    }

    /**
     * @param chip 芯片代码
     * @Title keepalive
     * @Desc 保持机柜在线
     * @Date 2024-03-28 10:02:28
     * @Param ctx 通道信息
     */
    public void keepalive(ChannelHandlerContext ctx, CabinetMessage message, byte cmd) {
        try {
            Channel channel = ctx.channel();
            Date d = new Date();
            String time = TimeUtils.parseDateToStr(FORMAT_TIME, d);
            String chip = "";
            if (BeanUtils.equals(String.valueOf(cmd), "10", "11")) {
                chip = message.getSign();
            }else {chip = message.getCode();}

            ChannelHashMap.put(chip, channel);
            redisCache.set((CABINET_ALIVE + chip), time, 50, SECONDS);
            if (cmd == 1) {
                containerService.cabinetOnline(chip, d);
            }else {
                logs.info("keepalive channelId:{} , chip:{}, ip:{}", channel.id(), chip, channel.remoteAddress());
            }
            logs.debug("test keepalive channelId:{} , chip:{}, ip:{}", channel.id(), chip, channel.remoteAddress());
        } catch (Exception e) {
            logs.error("【硬件交互-在线保活】芯片[{}]更新最后时间失败", message, e);
        }
    }

    /**
     * @param ctx      通道
     * @param protocol 交互协议
     * @Title process
     * @Desc 硬件交互业务
     * @Date 2024-08-05 11:05:34.850
     */
    public void process(ChannelHandlerContext ctx, CabinetProtocol protocol) {
        CabinetMessage message = new CabinetMessage();
        try {
            byte cmd = protocol.getCmd();
            message.setCommand(cmd);
            String text = new String(protocol.getContent(), UTF_8);
            String msgId = new String(protocol.getMessageId(), UTF_8);
            logs.debug("上报内容:{}", text);
            message.setMsgId(msgId);

            String[] split = text.split(",");

            if (cmd == 12){
                message.setCode(text);
            }else {
                int len;
                Assert.isTrue(((len = split.length) >= 2), StringUtils.format(MessageEnum.ERROR_00200010001.getInfo(), text));

                message.setSign(split[len - 1]);
                message.setCode(split[len - 2]);
                if (split.length == 3) {
                    message.setText(split[0]);
                }
            }
        } catch (Exception e) {
            logs.error("【智能柜】消息处理失败:{}", JsonUtil.toJsonString(message), e);
            ctx.close();
            return;
        }

        try {
            keepalive(ctx, message, protocol.getCmd());
            verify(protocol);
            handler(ctx, message);
        } catch (Exception e) {
            logs.error("【智能柜】业务处理失败:{}", JsonUtil.toJsonString(message), e);
        }

        try {
            confirm(ctx, message);
        } catch (Exception e) {
            logs.error("【智能柜】响应处理失败:{}", JsonUtil.toJsonString(message), e);
        }
    }

    /**
     * @param message 智能柜交互信息
     * @Title signature
     * @Desc 数据进行添加签名
     * @Date 2024-08-07 09:51:37.703
     * @Return String 加签后信息
     */
    protected String signature(CabinetMessage message) {
        StringBuilder build = new StringBuilder();
        String text = message.getText();
        if (BeanUtils.isNotNull(text)) {
            build.append(text);
            build.append(",");
        }
        build.append(message.getCode());
        build.append(",");
        String sign = Md5Utils.hash(build + CABINET_SIGN);
        return build + sign;
    }

    /**
     * @param ctx  通道信息上下文
     * @param cmd  帧类,业务标识
     * @param data 下发数据
     * @Title feedback
     * @Desc 发送消息到固件
     * @Date 2024-08-07 09:50:42.086
     */
    protected void feedback(Channel ctx, byte cmd, byte[] data) {
        byte[] code = Md5Utils.generateRandomstring().getBytes();
        CabinetProtocol protocol = new CabinetProtocol(HEAD_DATA, cmd, code, (short) data.length, data);
        ctx.writeAndFlush(protocol);
    }

    /**
     * @param ctx     通道信息上下文
     * @param message 货柜交互信息
     * @Title confirm
     * @Desc 确认消息处理
     * @Date 2024-08-06 10:35:53.720
     */
    public void confirm(ChannelHandlerContext ctx, CabinetMessage message) {
        byte cmd = 1;
        message.setText("ok");
        String data = signature(message);
        feedback(ctx.channel(), cmd, data.getBytes());
    }

    /**
     * @param params 获取参数
     * @Title checked
     * @Desc 货柜操作检查
     * @Date 2024-08-08 15:43:21.057
     */
    public boolean checked(CabinetParams params) {
        String chip = params.getChip();
        if (!BeanUtils.isNotNull(chip)) {
            logs.error("AbstractInteract checked validate chip empty errorMsg:{},data:{}",
                    MessageEnum.ERROR_00300010001.getInfo(), JsonUtil.toJsonString(params));
            return false;
        }
        if (!ChannelHashMap.contains(chip)) {
            logs.error("AbstractInteract checked validate isOnline errorMsg:{},data:{}",
                    MessageEnum.ERROR_00300010002.getInfo(), JsonUtil.toJsonString(params));
            return false;
        }
        return true;
    }

    /**
     * @param chip 芯片代码
     * @Title business
     * @Desc 下发业务处理
     * @Date 2024-08-09 11:45:55.805
     */
    public void business(String chip) {
        logs.info("芯片:[{}]非法操作", chip);
    }

    public void operate(CabinetParams params) {
        boolean checked = checked(params);
        if (!checked)
            return;
        String chip = params.getChip();
        business(chip);
    }
}
