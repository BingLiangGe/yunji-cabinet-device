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
import org.springframework.util.Assert;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.Map;

import static com.yunji.netty.constant.CabinetCode.CABINET_UPGRADE;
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
        CabinetUpgrade upgrade = getUpgrade(chip);
        int pack = upgrade.getPacket();

        byte[] data = new byte[pack];
        // 转换为中文需要特殊转换
        short ordinal = 0;
        if (message.getCommand() == 11) {
            ordinal = getShort(message.getMsgId());
        }
        logs.info("【智能柜】固件升级,分包大小:{},升级包进度:{}", pack, ordinal);
        /// 循环请求 当长度大于本来长度的 说明已经读取完毕
        // 升级包数据
        // 处理读取位置
        int position = ordinal * pack;
        String key = CABINET_UPGRADE + chip;
        String address = redisCache.getHash(key, "bootFile");
        File file = new File(address);
        try (RandomAccessFile access = new RandomAccessFile(file, "r")) {
            long len = access.length();
            logs.info("【智能柜】固件升级,文件位置:{},文件大小:{}", position, len);
            if (position < len) {
                access.seek(position);
                access.read(data);
                message.setCommand((byte) 11);
                // 设置数据序号
                message.setMsgId((++ordinal) + "");
            } else {
                message.setCommand((byte) 12);
                message.setMsgId(ordinal + "");
            }
        } catch (IOException e) {
            logs.error("【智能柜】读取升级文件失败", e);
            return;
        }
        redisCache.setHash(key, "progress", ordinal);

        byte command = message.getCommand();
        logs.info("【智能柜】固件升级帧类:{}", command);
        if (message.getCommand() == 11) {
            // 合并下发数据
            byte[] signs = chip.getBytes();
            byte[] packet = new byte[pack + signs.length];
            System.arraycopy(data, 0, packet, 0, data.length);
            System.arraycopy(signs, 0, packet, 256, signs.length);
            message.setData(packet);
        } else {
            String code = message.getSign();
            logs.info("【智能柜】升级完成芯片码：{}", code);

            String upgradeKey = CABINET_UPGRADE + code;
            logs.info("【智能柜】upgradeKey:{}", upgradeKey);
            Map<String, String> map = redisCache.getMap(upgradeKey);
            logs.info("【智能柜】缓存信息:{}", map.toString());

            String infoId = map.get("infoId");
            logs.info("【智能柜】[{}]升级成功", code);
            redisCache.delete(upgradeKey);

            upgradeInfoService.finishTask(Long.valueOf(infoId));
            upgradeTaskService.finishTask(Long.valueOf(infoId));

            // 释放锁
            LockUtil.unLockWithoutThread(CABINET_UPGRADE_LOCK + code);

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
                logs.debug("UpgradeInteract code{} confirm is empty {}", message.getCode(), JsonUtil.toJsonString(message));
                return;
            }
            short ordinal = Short.parseShort(message.getMsgId());
            msgId = getByte(ordinal);
            logs.info("【智能柜】[{}]下发升级包[{}]", message.getCode(), ordinal);
        } catch (Exception e) {
            logs.error("机柜升级发送失败", e);
            return;
        }
        byte[] data = message.getData();
        CabinetProtocol protocol = new CabinetProtocol(HEAD_DATA, message.getCommand(), msgId, (short) data.length, data);
        ctx.writeAndFlush(protocol);
    }

    /**
     * ------------------------------ 分割线 ------------------------------
     */

    @Override
    public void business(String chip) {
        CabinetUpgrade upgrade = getUpgrade(chip);
        Integer progress = upgrade.getProgress();
//        if (BeanUtils.isNull(progress) || !Objects.equals(-1, progress)) {return;}

        String address = upgrade.getBootFile();
        logs.info("【智能柜】相对地址:{}", address);
        String location = folder + address;
        File file = new File(location);
        Assert.isTrue(file.exists(), StringUtils.format("【智能柜】未找到升级文件:{}", location));

        Integer packet = upgrade.getPacket();
        logs.info("【智能柜】分包大小:{}", packet);
        if (BeanUtils.isNull(packet)) {
            packet = UPGRADE_PACK;
            upgrade.setPacket(packet);
        }
        logs.info("【智能柜】分包大小:{}", packet);
        String key = CABINET_UPGRADE + chip;
        redisCache.setHash(key, "bootFile", location);
        redisCache.setHash(key, "bootTime", new Date());
        redisCache.setHash(key, "progress", 0);
        redisCache.setHash(key, "packet", packet);
        Channel channel = ChannelHashMap.get(chip);
        CabinetMessage message = new CabinetMessage();
        message.setCode(chip);
        String data = signature(message);
        feedback(channel, (byte) 10, data.getBytes());
    }
}