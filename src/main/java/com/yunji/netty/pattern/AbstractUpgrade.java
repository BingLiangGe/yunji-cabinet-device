package com.yunji.netty.pattern;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yunji.netty.domain.CabinetUpgrade;
import org.springframework.util.Assert;

import java.util.Map;

import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName UpgradeHandler.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-08 18:16:37
 * @Description 升级处理器
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-08-08 18:16:37		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public abstract class AbstractUpgrade extends AbstractInteract {
    /**
     * @param chip 芯片代码
     * @Title getUpgrade
     * @Desc 获取升级信息
     * @Date 2024-08-08 18:21:05.069
     * @Return CabinetUpgrade 升级信息
     */
    protected CabinetUpgrade getUpgrade(String chip) {
        String key = CABINET_UPGRADE + chip;
        Assert.isTrue(redisCache.hasKey(key), "获取升级信息失败"+key);
        Map<String, Object> map = redisCache.getMap(key);
        String json = JSON.toJSONString(map);
        return JSONObject.parseObject(json, CabinetUpgrade.class);
    }
}