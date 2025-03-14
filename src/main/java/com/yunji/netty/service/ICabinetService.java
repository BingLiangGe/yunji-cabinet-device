package com.yunji.netty.service;


import java.util.Date;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.service
 * @FileName ICabinetService.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-09 13:40:35
 * @Description 货柜接口
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * XiaoZhang				2024-04-09 13:40:35		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public interface ICabinetService {
    Long selectCabinet(String chip);

    void cabinetOnline(String chip, Date time);

    void cabinetOffline(String chip ,Date time);

    void cabinetCell(Long id, Integer ordinal);

    String selectVersion(String chipImei);

    void updateVersion(String version, String code);

    void updateRssi(Integer rssi, String code);
}
