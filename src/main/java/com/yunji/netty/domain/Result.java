package com.yunji.netty.domain;

import com.yunji.netty.constant.Constants;
import com.yunji.netty.constant.HTTPStatus;
//import io.swagger.annotations.ApiModel;
//import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;


/**
 * 响应信息主体
 *
 * @author yunji
 */
//@ApiModel(value = "响应信息主体", description = "响应信息主体")
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 6972437283364450220L;

    //@ApiModelProperty(value = "返回代码")
    private int code;

    //@ApiModelProperty(value = "返回数据")
    private transient T data;

    //@ApiModelProperty(value = "返回状态")
    private int status;

    //@ApiModelProperty(value = "返回消息")
    private String msg;

    //@ApiModelProperty(value = "返回消息")
    private String message;

    //@ApiModelProperty(value = "成功标志")
    private boolean success = true;

    //@ApiModelProperty(value = "返回时间")
    private long time = System.currentTimeMillis();

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return success(data, Constants.SUCCESS);
    }

    public static <T> Result<T> success(T data, String message) {
        return getInstance(data, Boolean.TRUE, HTTPStatus.SUCCESS, message);
    }

    public static <T> Result<T> failure() {
        return failure(Constants.FAILURE);
    }

    public static <T> Result<T> failure(String message) {
        return failure(HTTPStatus.FAILURE, message);
    }

    public static <T> Result<T> failure(int code, String message) {
        return getInstance(null, Boolean.FALSE, code, message);
    }

    private static <T> Result<T> getInstance(T data, boolean success, int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setStatus(code);
        result.setData(data);
        result.setMsg(message);
        result.setMessage(message);
        result.setSuccess(success);
        return result;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
