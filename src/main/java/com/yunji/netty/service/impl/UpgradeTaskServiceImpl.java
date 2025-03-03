package com.yunji.netty.service.impl;

import com.yunji.netty.mapper.IUpgradeTaskMapper;
import com.yunji.netty.service.IUpgradeTaskService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UpgradeTaskServiceImpl implements IUpgradeTaskService {

    @Resource
    protected IUpgradeTaskMapper upgradeTaskMapper;

    @Override
    public void finishTask(Long infoId) {
        upgradeTaskMapper.finishTask(infoId);
    }
}
