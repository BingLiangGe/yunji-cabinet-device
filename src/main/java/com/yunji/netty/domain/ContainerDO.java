package com.yunji.netty.domain;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/10/31 16:27
 * @description : TODO
 **/
public class ContainerDO
{
    private Long  containerId;
    private String chipImei;
    private Integer onlineStatus;
    private Date onlineTime;
    private Date offlineTime;

    public Date getOnlineTime() {
        return onlineTime;
    }

    public void setOnlineTime(Date onlineTime) {
        this.onlineTime = onlineTime;
    }

    public Date getOfflineTime() {
        return offlineTime;
    }

    public void setOfflineTime(Date offlineTime) {
        this.offlineTime = offlineTime;
    }

    public Long getContainerId() {
        return containerId;
    }

    public void setContainerId(Long containerId) {
        this.containerId = containerId;
    }

    public String getChipImei() {
        return chipImei;
    }

    public void setChipImei(String chipImei) {
        this.chipImei = chipImei;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }
}
