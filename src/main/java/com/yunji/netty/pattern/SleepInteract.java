package com.yunji.netty.pattern;

import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.util.JsonUtil;
import com.yunji.netty.util.TimeUtils;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import static java.util.concurrent.TimeUnit.HOURS;

/**
 * @author : peter-zhu
 * @date : 2024/10/30 11:11
 * @description : TODO
 **/
@Component
public class SleepInteract extends AbstractInteract {


    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        logs.info("SleepInteract message {}", JsonUtil.toJsonString(message));
        String key = CacheCode.CONTAINER_SLEEP + message.getCode();
        if (!redisCache.hasKey(key)) {
            redisCache.set(key, TimeUtils.dateTimeNow(), 2000, HOURS);
        }
    }
}
