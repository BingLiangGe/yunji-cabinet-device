package com.yunji.netty.domain;

public class UpgradeFile {
    private Long fileId;

    private String fileName;

    private String filePath;

    private String version;

    private String chipType;

    private String packSize;

    private byte[] pack;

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

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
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
}
