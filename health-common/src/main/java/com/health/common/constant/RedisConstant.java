package com.health.common.constant;

/**
 * Redis 缓存键常量
 */
public class RedisConstant {
    /** 用户Token缓存前缀 */
    public static final String TOKEN_PREFIX = "health:token:";
    /** 用户信息缓存前缀 */
    public static final String USER_PREFIX = "health:user:";
    /** 患者信息缓存前缀 */
    public static final String PATIENT_PREFIX = "health:patient:";
    /** 医生信息缓存前缀 */
    public static final String DOCTOR_PREFIX = "health:doctor:";
    /** 药品缓存前缀 */
    public static final String MEDICINE_PREFIX = "health:medicine:";
    /** 预约缓存前缀 */
    public static final String APPOINTMENT_PREFIX = "health:appointment:";
    /** 健康档案缓存前缀 */
    public static final String RECORD_PREFIX = "health:record:";
    /** 社区缓存前缀 */
    public static final String COMMUNITY_PREFIX = "health:community:";
    /** 验证码缓存前缀 */
    public static final String CAPTCHA_PREFIX = "health:captcha:";

    /** 默认缓存过期时间（分钟） */
    public static final long DEFAULT_EXPIRE_MINUTES = 30;
    /** Token过期时间（分钟） */
    public static final long TOKEN_EXPIRE_MINUTES = 1440;
}
