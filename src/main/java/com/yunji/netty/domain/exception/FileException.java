package com.yunji.netty.domain.exception;


/**
 * 文件信息异常类
 *
 * @author yunji
 */
public class FileException extends BaseException {
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args) {
        super("file", code, args, null);
    }

}
