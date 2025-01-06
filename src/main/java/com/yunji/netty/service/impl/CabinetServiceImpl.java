package com.yunji.netty.service.impl;

import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.domain.ContainerCycleBO;
import com.yunji.netty.domain.ContainerDO;
import com.yunji.netty.enums.OnlineStatus;
import com.yunji.netty.mapper.ICabinetMapper;
import com.yunji.netty.service.ICabinetService;
import com.yunji.netty.util.JsonUtil;
import com.yunji.netty.util.LockUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.cabinet.service.impl
 * @FileName CabinetServiceImpl.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-08 19:50:14
 * @Description 货柜业务接口实现
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * XiaoZhang				2024-04-08 19:50:14		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Service
public class CabinetServiceImpl implements ICabinetService {

    private final Logger logs = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ICabinetMapper cabinetMapper;

    @Override
    public Long selectCabinet(String chip) {
        return cabinetMapper.selectCabinet(chip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cabinetOnline(String chip, Date time) {
        boolean b = addCycle(chip, time, OnlineStatus.ONLINE.getCode());
        logs.debug("ICabinetService cabinetOnline:{}", chip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cabinetOffline(String chip, Date time) {
        boolean b = addCycle(chip, time, OnlineStatus.OFFLINE.getCode());
        logs.debug("ICabinetService cabinetOffline:{}", chip);
    }

    private boolean addCycle(String chip, Date time, Integer newStatus) {
        String key = CacheCode.CONTAINER_CYCLE + chip;
        boolean getLock = LockUtil.tryLock(key, 20, 30, TimeUnit.SECONDS);
        try {
            if (getLock) {
                //类型 1 在线记录 0 离线记录
                ContainerDO container = cabinetMapper.getContainer(chip);
                logs.debug("addCycle getcabinet:{}", JsonUtil.toJsonString(container));
                Integer originStatus = OnlineStatus.ONLINE.getCode().equals(newStatus) ? OnlineStatus.OFFLINE.getCode() : OnlineStatus.ONLINE.getCode();
                // 如果container不为空 并且是在线转离线 或者离线转在线的时候  比如离线调用时候原来的售卖柜是在线才触发
                if (container != null && container.getOnlineStatus().equals(originStatus)) {
                    ContainerCycleBO cycle = new ContainerCycleBO();
                    cycle.setContainerId(container.getContainerId());
                    cycle.setChipImei(chip);
                    cycle.setCycleType(newStatus);
                    cycle.setStartTime(time);
                    //查找最新记录补上结束时间
                    Long newestCycleId = cabinetMapper.getNewestCycleId(chip, originStatus);
                    int rs = 0;
                    if (OnlineStatus.ONLINE.getCode().equals(newStatus))
                        rs = cabinetMapper.cabinetOnline(chip, time);
                    else
                        rs = cabinetMapper.cabinetOffline(chip, time);
                    boolean modifySuccess = rs > 0;
                    if (modifySuccess) {
                        cabinetMapper.modifyNewestCycle(time, newestCycleId);
                        cabinetMapper.insertCycle(cycle);
                    }
                    return modifySuccess;
                }
            }
        } finally {
            LockUtil.unlock(key);
        }
        return false;
    }

    @Override
    public void cabinetCell(Long id, Integer ordinal) {
        cabinetMapper.cabinetCell(id, ordinal);
    }

    @Override
    public String selectVersion(String chipImei) {
        return cabinetMapper.selectVersion(chipImei);
    }

    @Override
    public void updateVersion(String chipType, String version, String imei) {
        cabinetMapper.updateVersion(chipType,version,imei);
    }
}
