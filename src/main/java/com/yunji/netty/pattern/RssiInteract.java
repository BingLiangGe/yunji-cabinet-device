package com.yunji.netty.pattern;

import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.tools.ChannelHashMap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;

@Component
public class RssiInteract extends AbstractInteract{
    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) throws FileNotFoundException {
        String code = message.getCode();
        String text = message.getText();
        logs.info("获取信号强度imei:{},大小:{}", code, text);

        Integer rssi = -1;
        try {
            rssi = Integer.valueOf(text);
        } catch (NumberFormatException e) {
            throw new RuntimeException(e);
        }
        containerService.updateRssi(rssi,code);
    }

    @Override
    public void business(String chip) {
        Channel channel = ChannelHashMap.get(chip);

        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        String data = signature(message);

        feedback(channel, (byte) 8, data.getBytes());
    }
}
