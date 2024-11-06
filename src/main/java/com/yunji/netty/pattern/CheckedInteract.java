package com.yunji.netty.pattern;

import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.tools.ChannelHashMap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName AbsHandleMessage.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 检查货柜是否在线
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-25 10:47:51		1.0					业务消息体
 * @since JDK 1.8.0_202
 */
@Component
public class CheckedInteract extends AbstractInteract {
    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        String code = message.getCode();
        logs.info("【智能柜】[{}]检查货柜状态", code);
    }

    @Override
    public void business(String chip) {
        Channel channel = ChannelHashMap.get(chip);
        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        String data = signature(message);
        feedback(channel, (byte) 3, data.getBytes());
    }
}
