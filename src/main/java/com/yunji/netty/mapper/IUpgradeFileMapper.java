package com.yunji.netty.mapper;

import com.yunji.netty.domain.UpgradeFile;
import org.apache.ibatis.annotations.Select;


public interface IUpgradeFileMapper {
    @Select("<script>select file_id ,file_name,file_path,version,chip_type,pack_size,pack from t_upgrade_file where file_id = #{fileId} </script>")
    UpgradeFile getPack(Long fileId);
}
