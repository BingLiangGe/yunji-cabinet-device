package com.yunji.netty.pattern;

import com.yunji.netty.domain.CabinetMessage;
import com.yunji.netty.domain.CabinetProtocol;
import com.yunji.netty.domain.CabinetUpgrade;
import com.yunji.netty.tools.ChannelHashMap;
import com.yunji.netty.util.BeanUtils;
import com.yunji.netty.util.JsonUtil;
import com.yunji.netty.util.LockUtil;
import com.yunji.netty.util.StringUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.Objects;

import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE;
import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE_TASK;
import static com.yunji.netty.constant.LockCacheConstant.CABINET_UPGRADE_LOCK;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.pattern
 * @FileName UpgradeInteract.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-30 11:46:01
 * @Description 固件升级处理
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-27 20:40:26		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Component
public class UpgradeInteract extends AbstractUpgrade {
    private static final int UPGRADE_PACK = 256;

    @Value("${application.upload}")
    private String folder;

    /**
     * @return short 字符串超过两位为0
     * @Title getShort
     * @Desc 字符串转换为short
     * @Date 2024-03-30 15:46:07
     * @Param s 字符串
     */
    private short getShort(String s) {
        byte[] nums = s.getBytes();
        if (nums.length == 1) {
            return nums[0];
        }
        return (short) (nums.length != 2 ? 0 : ((nums[0] & 0xFF) << 8 | (nums[1] & 0xFF)));
    }

    @Override
    protected void handler(ChannelHandlerContext ctx, CabinetMessage message) {
        String chip = message.getSign();
        String upgradeKey = CABINET_UPGRADE + chip;
        int pack = UPGRADE_PACK;
        byte[] data = new byte[pack];
        // 转换为中文需要特殊转换
        short pos = 0;
        if (message.getCommand() == 10) {
            if (message.getCode().equals("error")) {
                redisCache.delete(upgradeKey);
                LockUtil.unLockWithoutThread(CABINET_UPGRADE_LOCK + chip);
                logs.error("【智能柜升级】UpgradeInteract handle  ,imei:{} 固件升级,分包大小:{},升级包进度:{}", chip, pack, pos);
                return;
            }
        }
        if (message.getCommand() == 11) {
            pos = getShort(message.getMsgId());
        }
        /// 循环请求 当长度大于本来长度的 说明已经读取完毕
        // 升级包数据
        // 处理读取位置
        int position = pos * pack;
        String key = CABINET_UPGRADE + chip;
        Long fileId = redisCache.getHash(key, "fileId");
        logs.info("【智能柜升级】UpgradeInteract handle cmd{} fileId{},imei:{} 固件升级,分包大小:{},升级包进度:{}", message.getCommand(), fileId, chip, pack, pos);
        byte[] bytes = upgradeFileService.getFile(fileId);
        logs.debug("【智能柜】UpgradeInteract handle 字节长度:{}", bytes.length);
        File file;
        try {
            file = File.createTempFile("temp", ".bin");
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bytes);
            fos.close();
        } catch (IOException e) {
            logs.error("【智能柜升级】UpgradeInteract handle  ", e);
            return;
        }
        try (RandomAccessFile access = new RandomAccessFile(file, "r")) {
            long len = access.length();
            logs.info("【智能柜】UpgradeInteract handle 固件升级,文件位置:{},文件大小:{}", position, len);
            if (position < len) {
                access.seek(position);
                access.read(data);
                message.setCommand((byte) 11);
                // 设置数据序号
                message.setMsgId((++pos) + "");
            } else {
                message.setCommand((byte) 12);
                message.setMsgId(pos + "");
            }
        } catch (IOException e) {
            logs.error("【智能柜】UpgradeInteract handle 读取升级文件失败", e);
            return;
        }
        redisCache.setHash(key, "progress", pos);

        byte command = message.getCommand();
        logs.info("【智能柜】UpgradeInteract handle 固件升级帧类:{}", command);
        if (message.getCommand() == 11) {
            // 合并下发数据
            byte[] signs = chip.getBytes();
            byte[] packet = new byte[pack + signs.length];
            System.arraycopy(data, 0, packet, 0, data.length);
            System.arraycopy(signs, 0, packet, 256, signs.length);
            message.setData(packet);
        } else {
            Long infoId = redisCache.getHash(upgradeKey, "infoId");
            logs.info("【智能柜】UpgradeInteract handle 升级完成芯片码：{}, infoId：{}", chip,infoId);
            redisCache.delete(upgradeKey);
            upgradeInfoService.finishTask(infoId);
            upgradeTaskService.finishTask(infoId);
            String infoRedis = CABINET_UPGRADE_TASK + chip + ":";
            Long currentId = redisCache.getHash(infoRedis, "currentId");
            if (currentId.equals(infoId)) {
                redisCache.delete(infoRedis);
            }
            // 释放锁
            LockUtil.unLockWithoutThread(CABINET_UPGRADE_LOCK + chip);
            message.setText(null);
            // 所有包下发完毕通知信息
            String text = signature(message);
            message.setData(text.getBytes());
        }
    }

    /**
     * @return byte[] 转换的字符数组
     * @Title getByte
     * @Desc short转换为byte数组
     * @Date 2024-03-30 15:47:46
     * @Param s short数据
     */
    private byte[] getByte(short s) {
        byte[] bytes = new byte[2];
        bytes[1] = (byte) (s & 0xFF);
        bytes[0] = (byte) ((s >> 8) & 0xFF);
        return bytes;
    }

    /**
     * @Title command
     * @Desc 升级下发数据
     * @Date 2024-03-30 17:56:14
     * @Param message 上送消息
     * @Param ctx 下发通道
     */
    @Override
    public void confirm(ChannelHandlerContext ctx, CabinetMessage message) {
        byte[] msgId;
        try {
            if (StringUtils.isEmpty(message.getMsgId())) {
                logs.error("【智能柜】 UpgradeInteract confirm code{} confirm is empty {}", message.getCode(), JsonUtil.toJsonString(message));
                return;
            }
            short ordinal = Short.parseShort(message.getMsgId());
            msgId = getByte(ordinal);
            logs.info("【智能柜】 UpgradeInteract confirm  [{}]下发升级包[{}]", message.getCode(), ordinal);
        } catch (Exception e) {
            logs.error("机柜升级发送失败", e);
            return;
        }
        byte[] data = message.getData();
        CabinetProtocol protocol = new CabinetProtocol(HEAD_DATA, message.getCommand(), msgId, (short) data.length, data);
        logs.info("【智能柜】 下发数据: UpgradeInteract confirm :{}", JsonUtil.toJsonString(protocol));
        ctx.writeAndFlush(protocol);
    }

    /**
     * ------------------------------ 分割线 ------------------------------
     */

    @Override
    public void business(String chip) {
        // 只能堆代码 拿到货柜的版本号
        String version = containerService.selectVersion(chip);
        CabinetUpgrade upgrade = getUpgrade(chip);
        Integer progress = upgrade.getProgress();
        String fileCode = upgradeFileService.getFileCode(upgrade.getFileId());
        String fileName = fileCode.substring(0, fileCode.lastIndexOf('-'));
        logs.info("【智能柜】 UpgradeInteract business(向硬件发送请求) 升级文件fileName:{}", fileName);
        if (BeanUtils.isNull(progress) || !Objects.equals(-1, progress)) {
            return;
        }
        Integer packet = upgrade.getPacket();
        if (BeanUtils.isNull(packet)) {
            packet = UPGRADE_PACK;
            upgrade.setPacket(packet);
        }
        logs.info("【智能柜】 UpgradeInteract business(向硬件发送请求) 分包大小:{}", packet);
        String key = CABINET_UPGRADE + chip;
        redisCache.setHash(key, "bootTime", new Date());
        redisCache.setHash(key, "progress", 0);
        redisCache.setHash(key, "packet", packet);
        Channel channel = ChannelHashMap.get(chip);
        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        logs.info("【智能柜】 UpgradeInteract business(向硬件发送请求) 升级货柜版本:{}", version);
        if (version.length() > 3) {
            message.setText(fileName);
        }
        String data = signature(message);
        feedback(channel, (byte) 10, data.getBytes());
    }
}