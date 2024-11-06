package com.yunji.netty.pattern;

import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.util.JsonUtil;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author : peter-zhu
 * @date : 2024/10/30 11:29
 * @description : TODO
 **/
@Component
public class WakeInteract extends AbstractInteract {

    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        logs.info("WakeInteract message {}", JsonUtil.toJsonString(message));
        String key = CacheCode.CONTAINER_SLEEP + message.getCode();
        if (redisCache.hasKey(key)) {
            redisCache.delete(key);
        }
    }

}
