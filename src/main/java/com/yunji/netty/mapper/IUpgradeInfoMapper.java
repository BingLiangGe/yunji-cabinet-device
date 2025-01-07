package com.yunji.netty.mapper;

import org.apache.ibatis.annotations.Select;

public interface IUpgradeInfoMapper {
    @Select("update tt_tc_upgrade_info set info_status = 3 ,close_time = now() where del_flag = 0 and info_id = #{infoId} ")
    void finishTask(Long infoId);
}
