package com.yunji.netty.tools;

import io.netty.channel.Channel;

import java.util.Set;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName ChannelHashMap.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description Socket通道哈希表
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-30 09:34:31		1.0					通道表
 * @since JDK 1.8.0_202
 */
public final class ChannelHashMap {
    public static final short HEAD_DATA = 118;
    // 保存映射关系的双向Hash表
    private static final BiDirectionHashMap<String, Channel> CHANNEL_MAP = new BiDirectionHashMap<>();

    public static Set<String> getKeySet() {
        Set<String> strings = CHANNEL_MAP.getk2vKeySet();
        for (String string : strings) {
            System.out.println(string);
        }
        return strings;
    }

    public static BiDirectionHashMap<String, Channel> getMap() {
        return CHANNEL_MAP;
    }


    private ChannelHashMap() {
    }

    public static void put(String key, Channel channel) {
        CHANNEL_MAP.put(key, channel);
    }

    /**
     * @param key 键信息
     * @Title getByKey
     * @Desc 通过键获取值
     * @Date 2024-07-29 10:51:11.937
     * @Return Channel 通道信息
     */
    public static Channel get(String key) {
        return CHANNEL_MAP.getByKey(key);
    }

    /**
     * @param channel 通道信息
     * @Title getByValue
     * @Desc 通过值获取键
     * @Date 2024-07-29 10:51:54.904
     * @Return K 键信息
     */
    public static String get(Channel channel) {
        return CHANNEL_MAP.getByValue(channel);
    }

    /**
     * @Title size
     * @Desc 保存数据记录数
     * @Date 2024-07-29 11:37:06.202
     * @Return int 记录数
     */
    public static int size() {
        return CHANNEL_MAP.size();
    }

    /**
     * @param key 键信息
     * @Title remove
     * @Desc 通过键移除数据
     * @Date 2024-07-29 10:48:21.344
     * @Return boolean true:存在 false:不存在
     */
    public static boolean remove(String key) {
        return CHANNEL_MAP.removeByKey(key);
    }

    /**
     * @param channel 值信息
     * @Title remove
     * @Desc 通过值移除数据
     * @Date 2024-07-29 10:48:54.468
     * @Return boolean true:存在 false:不存在
     */
    public static boolean remove(Channel channel) {
        return CHANNEL_MAP.removeByValue(channel);
    }

    /**
     * @param key 唯一标识
     * @Title contains
     * @Desc 判断是否存在链接
     * @Date 2024-07-29 10:42:02.272
     * @Return boolean true:存在 false:不存在
     */
    public static boolean contains(String key) {
        return CHANNEL_MAP.containsKey(key);
    }

    /**
     * @param channel 唯一标识
     * @Title contains
     * @Desc 判断是否存在链接
     * @Date 2024-07-29 10:42:02.272
     * @Return boolean true:存在 false:不存在
     */
    public static boolean contains(Channel channel) {
        return CHANNEL_MAP.containsValue(channel);
    }
}
