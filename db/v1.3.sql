-- 售卖柜生命周期日志
CREATE TABLE `tl_ct_container_cycle`  (
                                          `id` bigint NOT NULL AUTO_INCREMENT,
                                          `container_id` bigint NOT NULL COMMENT '容器ID',
                                          `chip_imei` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '芯片imei',
                                          `start_time` datetime NOT NULL COMMENT '开始时间',
                                          `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                          `cycle_type` int NOT NULL DEFAULT 1 COMMENT '类型 1 在线 2 离线',
                                          `del_flag` int NOT NULL DEFAULT 0 COMMENT '删除状态 0-未删除 1-已删除',
                                          `creator` bigint NULL DEFAULT NULL COMMENT '创建人ID',
                                          `create_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人名称',
                                          `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          `updater` bigint NULL DEFAULT NULL COMMENT '修改人ID',
                                          `update_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人名称',
                                          `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                          PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

ALTER TABLE t_container ADD COLUMN offline_time datetime DEFAULT NULL COMMENT '最后离线时间' AFTER `online_time`;