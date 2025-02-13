package com.yunji.netty.pattern;

import com.alibaba.fastjson2.JSON;
import com.yunji.netty.constant.CabinetCode;
import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.constant.Constants;
import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.enums.MessageEnum;
import com.yunji.netty.enums.UnlockStatus;
import com.yunji.netty.tools.ChannelHashMap;
import com.yunji.netty.util.BeanUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName OperateInteract.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 11:46:01
 * @Description 固件升级处理
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-27 20:38:39		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class OperateInteract extends AbstractInteract {

    public static int convertLetterToNumber(char letter) {
        if (letter >= 48 && letter <= 57) {
            return Integer.parseInt(letter + "");
        } else {
            letter = Character.toUpperCase(letter);
            if (letter >= 'A' && letter <= 'Z') {
                return letter - 'A' + 10;
            }
        }
        return letter;
    }

    @Override
    protected void handler(ChannelHandlerContext context, CabinetMessage message) {
        String code = message.getCode();
        logs.info("【智能柜】[{}]货柜开关柜", code);

        String text = message.getText();
        String[] split = text.split("=");
        logs.info("OperateInteract handler code:{},text{}", code, text);
        logs.info("OperateInteract handler split:{},message{}", split, JSON.toJSONString(message));

        Assert.isTrue((split.length > 1), "数据解析失败");
        //int ordinal = Integer.parseInt(split[0]);
        int ordinal = convertLetterToNumber(split[0].charAt(0));

        Integer status = "1".equals(split[1]) ? UnlockStatus.UNLOCK.getCode() : UnlockStatus.LOCK.getCode();

        logs.info("【智能柜】[{}]货柜操作{},状态{}", code, text, status);
        if (Objects.equals(UnlockStatus.UNLOCK.getCode(), status)) {
            return;
        }

        String key = CacheCode.CONTAINER_UNLOCK + code;
        logs.info("【智能柜】[{}]货柜缓存键值:{}", code, key);
        if (Boolean.FALSE.equals(redisCache.hasKey(key))) {
            return;
        }

        String cache = redisCache.get(key);
        logs.info("【智能柜】[{}]货柜剩余未关闭{}", key, cache);
        String open = BeanUtils.getString(cache, Constants.STR_NULL);
        String str = open.replace((ordinal + ","), Constants.STR_NULL);
        redisCache.set(key, str);

        Long id = containerService.selectCabinet(code);
        containerService.cabinetCell(id, ordinal);
    }

    @Override
    public void business(String chip) {
        Channel channel = ChannelHashMap.get(chip);

        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        String key = CabinetCode.CABINET_OPERATE + chip;
        Assert.isTrue(redisCache.hasKey(key), MessageEnum.ERROR_02400010001.getInfo());

        String cell = redisCache.get(key);
        Assert.isTrue(BeanUtils.isNotNull(cell), MessageEnum.ERROR_02400010002.getInfo());

        String[] cells = cell.split(",");
        for (int i = 0, len = cells.length; i < len; i++) {
            String text = cells[i] + "=1";
            message.setText(text);
            message.setCommand((byte) 2);
            logs.info("OperateInteract business chip:{},text：{},data:{}", chip, text, JSON.toJSONString(message));
            String data = signature(message);

            feedback(channel, message.getCommand(), data.getBytes());
            if (i == len - 1) {
                continue;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logs.error("【智能柜】线程中断", e);
                Thread.currentThread().interrupt();
            }
        }
    }
}
