package com.yunji.netty.service.impl;

import com.yunji.netty.domain.UpgradeFile;
import com.yunji.netty.mapper.IUpgradeFileMapper;
import com.yunji.netty.service.IUpgradeFileService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;

@Service
public class UpgradeFileServiceImpl implements IUpgradeFileService {

    @Resource
    private IUpgradeFileMapper upgradeFileMapper;
    @Override
    public byte[] getFile(Long fileId) {
        UpgradeFile upgradeFile = upgradeFileMapper.select(fileId);
        return upgradeFile.getPack();
    }

    @Override
    public String getFileCode(Long fileId) {
        UpgradeFile upgradeFile = upgradeFileMapper.select(fileId);
        return upgradeFile.getFileCode();
    }
}
