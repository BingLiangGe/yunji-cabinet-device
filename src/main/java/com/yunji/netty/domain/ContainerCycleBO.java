package com.yunji.netty.domain;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/10/31 15:47
 * @description : TODO
 **/

public class ContainerCycleBO
{
    private Long  id;
    private Long  containerId;
    private String chipImei;
    private Date startTime;
    private Date endTime;
    private Integer cycleType;
    public ContainerCycleBO() {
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

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getCycleType() {
        return cycleType;
    }

    public void setCycleType(Integer cycleType) {
        this.cycleType = cycleType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
