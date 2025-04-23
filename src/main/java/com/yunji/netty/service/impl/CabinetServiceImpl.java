package com.yunji.netty.service.impl;

import com.yunji.netty.cache.RedisCache;
import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.domain.*;
import com.yunji.netty.enums.OnlineStatus;
import com.yunji.netty.mapper.ICabinetMapper;
import com.yunji.netty.mapper.IUpgradeFileMapper;
import com.yunji.netty.service.ICabinetService;
import com.yunji.netty.tools.ChannelHashMap;
import com.yunji.netty.util.BeanUtils;
import com.yunji.netty.util.JsonUtil;
import com.yunji.netty.util.LockUtil;
import com.yunji.netty.util.Md5Utils;
import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE;
import static com.yunji.netty.constant.LockCacheConstant.CABINET_UPGRADE_LOCK;
import static com.yunji.netty.pattern.AbstractInteract.CABINET_SIGN;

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
    private RedisCache redisCache;

    @Resource
    private ICabinetMapper cabinetMapper;

    @Resource
    private IUpgradeFileMapper fileMapper;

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
//        boolean getLock = LockUtil.tryLock(key, 3, 10, TimeUnit.SECONDS);
//        try {
//            if (getLock) {
                //类型 1 在线记录 0 离线记录
                ContainerDO container = cabinetMapper.getContainer(chip);
                logs.debug("addCycle getcabinet:{}", JsonUtil.toJsonString(container));
                Integer originStatus = OnlineStatus.ONLINE.getCode().equals(newStatus) ? OnlineStatus.OFFLINE.getCode() : OnlineStatus.ONLINE.getCode();
                // 如果container不为空 并且是在线转离线 或者离线转在线的时候  比如离线调用时候原来的售卖柜是在线才触发
                if (container != null && container.getOnlineStatus().equals(originStatus)) {
                    String upgradeInfoCode = CABINET_UPGRADE + chip;
                    if (redisCache.hasKey(upgradeInfoCode) && newStatus.equals(OnlineStatus.ONLINE.getCode())) {
                        logs.debug("===================重试升级=====================");
                        // 先释放锁 再加锁
                        LockUtil.unLockWithoutThread(CABINET_UPGRADE_LOCK + chip);
                        LockUtil.lockWithoutThread(CABINET_UPGRADE_LOCK + chip, 40, 80, TimeUnit.SECONDS);
                        String key2 = CABINET_UPGRADE + chip;
                        redisCache.setHash(key2, "bootTime", new Date());
                        redisCache.setHash(key2, "progress", 0);
                        redisCache.setHash(key2, "packet", 256);
                        Channel channel = ChannelHashMap.get(chip);
                        CabinetMessage message = new CabinetMessage();
                        message.setCode(chip);
                        StringBuilder build = new StringBuilder();
                        String version = cabinetMapper.selectVersion(chip);
                        Long fileId =redisCache.getHash(key2, "fileId");
                        UpgradeFile upgradeFile = fileMapper.select(fileId);
                        if (version.length() > 3) {
                            build.append(upgradeFile.getFileCode().substring(0, upgradeFile.getFileCode().lastIndexOf('-')));
                            build.append(",");
                        }
                        build.append(message.getCode());
                        build.append(",");
                        logs.debug("【重试升级】版本号:{}",version);
                        String sign = Md5Utils.hash(build + CABINET_SIGN);
                        String feedback = build + sign;
                        byte[] bytes = feedback.getBytes();
                        short ss = (short) bytes.length;
                        CabinetProtocol protocol = new CabinetProtocol((short) 118, (byte) 10, Md5Utils.generateRandomstring().getBytes(), ss, bytes);
                        channel.writeAndFlush(protocol);
                    }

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
           // }
//        } finally {
//            LockUtil.unlock(key);
//        }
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
    public void updateVersion(String version, String imei) {
        cabinetMapper.updateVersion(version,imei);
    }

    @Override
    public void updateRssi(Integer rssi, String imei) {
        cabinetMapper.updateRssi(rssi,imei);
    }
}
