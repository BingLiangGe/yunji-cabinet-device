package com.yunji.netty.service;


public interface IUpgradeFileService {
    byte[] getFile(Long fileId);

    String getFileCode(Long fileId);
}
