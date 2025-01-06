package com.yunji.netty.pattern;

import com.alibaba.fastjson2.JSONObject;
import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.domain.CabinetUpgrade;
import com.yunji.netty.util.BeanUtils;
import com.yunji.netty.util.LockUtil;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE;
import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE_SUCCESS;
import static com.yunji.netty.constant.LockCacheConstant.CABINET_UPGRADE_LOCK;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName UpgradeSuccess.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 11:46:01
 * @Description 固件升级成功
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-04-02 10:07:24		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class UpgradeSuccess extends AbstractUpgrade {

    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        String code = message.getCode();

        Map<String, String> map = redisCache.getMap(CABINET_UPGRADE + code);

        String infoId = map.get("infoId");

        String key = CABINET_UPGRADE + code;
        logs.info("【智能柜】[{}]升级成功", code);
        redisCache.delete(key);

        upgradeInfoService.finishTask(Long.valueOf(infoId));
        // 释放锁
        LockUtil.unlock(CABINET_UPGRADE_LOCK + code);
    }

}
