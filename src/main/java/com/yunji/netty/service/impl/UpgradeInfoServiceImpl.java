package com.yunji.netty.service.impl;

import com.yunji.netty.mapper.IUpgradeInfoMapper;
import com.yunji.netty.service.IUpgradeInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UpgradeInfoServiceImpl implements IUpgradeInfoService {

    @Resource
    IUpgradeInfoMapper upgradeInfoMapper;

    @Override
    public void finishTask(String infoId) {
        upgradeInfoMapper.finishTask(infoId);
    }
}
