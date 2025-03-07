package com.yunji.netty.domain;

public class UpgradeFile {

    private Long fileId;
    private String fileName;
    private String fileCode;
    private String factoryBrand;
    private String modelType;
    private String chipType;
    private String version;
    private byte[] pack;
    private String packSize;

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getChipType() {
        return chipType;
    }

    public void setChipType(String chipType) {
        this.chipType = chipType;
    }

    public String getPackSize() {
        return packSize;
    }

    public void setPackSize(String packSize) {
        this.packSize = packSize;
    }

    public byte[] getPack() {
        return pack;
    }

    public void setPack(byte[] pack) {
        this.pack = pack;
    }

    public String getFileCode() {
        return fileCode;
    }

    public void setFileCode(String fileCode) {
        this.fileCode = fileCode;
    }

    public String getFactoryBrand() {
        return factoryBrand;
    }

    public void setFactoryBrand(String factoryBrand) {
        this.factoryBrand = factoryBrand;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }
}