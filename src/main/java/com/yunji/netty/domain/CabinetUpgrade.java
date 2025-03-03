package com.yunji.netty.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.domain
 * @FileName CabinetUpgrade.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-08 17:58:35
 * @Description 货柜升级对象
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-08-08 17:58:35		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public class CabinetUpgrade implements Serializable {
    private static final long serialVersionUID = 394765853316007694L;

    //@ApiModelProperty("芯片代码")
    private String chip;

    //@ApiModelProperty("文件地址")
    private String bootFile;

    //@ApiModelProperty("文件版本")
    private String version;

    private Long fileId;

    //@ApiModelProperty("分包大小")
    private Integer packet;

    //@ApiModelProperty("升级进度")
    private Integer progress;

    //@ApiModelProperty("启动时间")
    private Date bootTime;

    //@ApiModelProperty("消耗时间")
    private Long costTime;

    public String getChip() {
        return chip;
    }

    public void setChip(String chip) {
        this.chip = chip;
    }

    public String getBootFile() {
        return bootFile;
    }

    public void setBootFile(String bootFile) {
        this.bootFile = bootFile;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public Integer getPacket() {
        return packet;
    }

    public void setPacket(Integer packet) {
        this.packet = packet;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Date getBootTime() {
        return bootTime;
    }

    public void setBootTime(Date bootTime) {
        this.bootTime = bootTime;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    @Override
    public String toString() {
        return "CabinetUpgrade{" +
                "chip='" + chip + '\'' +
                ", bootFile='" + bootFile + '\'' +
                ", version='" + version + '\'' +
                ", fileId=" + fileId +
                ", packet=" + packet +
                ", progress=" + progress +
                ", bootTime=" + bootTime +
                ", costTime=" + costTime +
                '}';
    }
}