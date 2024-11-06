package com.yunji.netty.tools;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName BiDirectionHashMap.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 11:46:01
 * @Description 双向哈希表
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-07-30 11:46:01		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public class BiDirectionHashMap<K, V> {
    // key -> value
    final ConcurrentHashMap<K, V> k2v;

    // value -> key
    final ConcurrentHashMap<V, K> v2k;

    BiDirectionHashMap() {
        this.k2v = new ConcurrentHashMap<>();
        this.v2k = new ConcurrentHashMap<>();
    }

    /**
     * @param k 键信息
     * @param v 值信息
     * @Title put
     * @Desc 添加数据信息
     * @Date 2024-07-29 10:45:36.407
     */
    void put(K k, V v) {
        k2v.put(k, v);
        v2k.put(v, k);
    }

    /**
     * @Title size
     * @Desc 数据大小
     * @Date 2024-07-29 10:46:32.051
     * @Return int 数据结果
     */
    public int size() {
        return k2v.size();
    }

    /**
     * @param k 键信息
     * @Title containsKey
     * @Desc 查询是否存在键
     * @Date 2024-07-29 10:47:08.303
     * @Return boolean true:存在 false:不存在
     */
    public boolean containsKey(K k) {
        return k2v.containsKey(k);
    }

    /**
     * @param v 值信息
     * @Title containsValue
     * @Desc 查看是否存在值
     * @Date 2024-07-29 10:47:57.669
     * @Return boolean true:存在 false:不存在
     */
    public boolean containsValue(V v) {
        return v2k.containsKey(v);
    }

    /**
     * @param k 键信息
     * @Title removeByKey
     * @Desc 通过键移除数据
     * @Date 2024-07-29 10:48:21.344
     * @Return boolean true:存在 false:不存在
     */
    public boolean removeByKey(K k) {
        if (!k2v.containsKey(k)) {
            return false;
        }
        V v = k2v.get(k);
        k2v.remove(k);
        v2k.remove(v);
        return true;
    }

    /**
     * @param v 值信息
     * @Title removeByValue
     * @Desc 通过值移除数据
     * @Date 2024-07-29 10:48:54.468
     * @Return boolean true:存在 false:不存在
     */
    public boolean removeByValue(V v) {
        if (!v2k.containsKey(v)) {
            return false;
        }

        K k = v2k.get(v);
        v2k.remove(v);
        k2v.remove(k);
        return true;
    }

    /**
     * @param k 键信息
     * @Title getByKey
     * @Desc 通过键获取值
     * @Date 2024-07-29 10:51:11.937
     * @Return V 值信息
     */
    public V getByKey(K k) {
        return k2v.getOrDefault(k, null);
    }

    /**
     * @param v 值信息
     * @Title getByValue
     * @Desc 通过值获取键
     * @Date 2024-07-29 10:51:54.904
     * @Return K 键信息
     */
    public K getByValue(V v) {
        return v2k.getOrDefault(v, null);
    }

    public ConcurrentMap<K, V> getInstance() {
        return this.k2v;
    }


    public Set<K> getk2vKeySet() {
        return k2v.keySet();
    }

    public Set<V> getv2kKeySet() {
        return v2k.keySet();
    }
}