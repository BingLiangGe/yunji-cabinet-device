package com.yunji.netty.mapper;

import com.yunji.netty.domain.ContainerCycleBO;
import com.yunji.netty.domain.ContainerDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.cabinet.mapper
 * @FileName CabinetMapper.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-03-30 19:50:14
 * @Description 货柜业务数据交互
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * XiaoZhang				2024-03-30 19:50:14		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public interface ICabinetMapper {
    @Select("select container_id from t_container  where chip_imei = #{chip} and del_flag = 0 limit 1")
    Long selectCabinet(@Param("chip") String chip);

    @Update("update t_container set online_time = #{time},online_status=1 where chip_imei = #{chip} and del_flag = 0 and online_status=0")
    int cabinetOnline(@Param("chip") String chip, @Param("time") Date time);

    @Update("update t_container set offline_time = #{time},online_status=0 where chip_imei = #{chip} and del_flag = 0 and online_status=1")
    int cabinetOffline(@Param("chip") String chip, @Param("time") Date time);

    @Update("update t_container_cell set `unlock` = 1 where del_flag = 0 and ordinal = #{ordinal} and container_id = #{id}")
    int cabinetCell(@Param("id") Long id, @Param("ordinal") Integer ordinal);

    @Insert(" INSERT INTO `cabinet_mall`.`tl_ct_container_cycle` (`container_id`, `chip_imei`, `start_time`, `end_time`, `cycle_type`)" +
            " VALUES ( #{containerId}, #{chipImei}, #{startTime}, #{endTime}, #{cycleType})")
    int insertCycle(ContainerCycleBO containerCycle);

    @Select("SELECT id FROM tl_ct_container_cycle WHERE chip_imei = #{chip} and cycle_type = #{cycleType} ORDER BY create_time DESC limit 1")
    Long getNewestCycleId(@Param("chip") String chip, @Param("cycleType") Integer cycleType);

    @Update("UPDATE tl_ct_container_cycle SET end_time = #{time} WHERE id = #{id}")
    int modifyNewestCycle(@Param("time") Date time, @Param("id") Long id);

    @Select("select container_id, chip_imei, online_status,online_time,offline_time from  t_container where chip_imei = #{chip} and del_flag = 0 limit 1")
    ContainerDO getContainer(@Param("chip") String chip);

    @Select("select version  from  t_container where chip_imei = #{chipImei} and del_flag = 0")
    String selectVersion(@Param("chipImei") String chipImei);

    @Select("update t_container set version = #{version} where chip_imei = #{imei} and del_flag = 0")
    void updateVersion(@Param("version") String version,@Param("imei") String imei);

    @Select("update t_container set rssi = #{rssi} where chip_imei = #{imei} and del_flag = 0")
    void updateRssi(@Param("rssi") Integer rssi,@Param("imei") String imei);

}
