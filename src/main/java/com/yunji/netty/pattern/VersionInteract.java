package com.yunji.netty.pattern;

import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.tools.ChannelHashMap;
import com.yunji.netty.util.BeanUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import static com.yunji.netty.constant.CabinetCode.CABINET_VERSION;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName VersionMessage.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 11:46:01
 * @Description 固件版本处理
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-04-02 10:07:24		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class VersionInteract extends AbstractInteract {

    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        String code = message.getCode();
        String text = message.getText();
        logs.info("【智能柜】[{}]硬件版本信息：{}", code, text);
        redisCache.set(CABINET_VERSION + code, text);

        String version = containerService.selectVersion(code);

        if (BeanUtils.isNull(version) || !text.equals(version)){
            String chipType = text.substring(0,2);
            containerService.updateVersion(chipType,text,code);
        }

    }

    /**
     * ----------------------------------------- 分割线 -----------------------------------------
     */

    @Override
    public void business(String chip) {
        Channel channel = ChannelHashMap.get(chip);

        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        String data = signature(message);

        feedback(channel, (byte) 4, data.getBytes());
    }
}
