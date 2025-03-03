package com.yunji.netty.mapper;

import org.apache.ibatis.annotations.Select;

public interface IUpgradeTaskMapper {
    
    @Select(" UPDATE tt_tc_upgrade_task ts SET ts.task_status = 3,ts.close_time = NOW() WHERE ts.task_code = ( SELECT task_code FROM tt_tc_upgrade_info WHERE info_id = #{infoId}  ) " +
            " AND NOT EXISTS ( SELECT" +
            " inf.info_id" +
            " FROM" +
            " tt_tc_upgrade_info inf" +
            " WHERE" +
            "   ts.task_code = inf.task_code" +
            " AND inf.info_status IN (0,1,2)" +
            " )")
    void finishTask(Long infoId);
}
