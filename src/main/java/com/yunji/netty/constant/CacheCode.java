package com.yunji.netty.constant;

/**
 * 缓存的key 常量
 *
 * @author yunji
 */
public class CacheCode {
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";
    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";
    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";
    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";
    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";
    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";
    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";
    //设备开关柜redis
    public static final String CONTAINER_UNLOCK = "container:unlock:";
    public static final String CONTAINER_SLEEP = "container:sleep:";
    public static final String CONTAINER_LOCK = "container:lock:";
    //订单开柜reids
    public static final String OPEN_ORDER = "open_order:";
    // 员工操作库存
    public static final String OPERATE_STOCK = "operate_stock";

    public static final String CONTAINER_CYCLE = "container:cycle:";
    private CacheCode() {
    }

}
