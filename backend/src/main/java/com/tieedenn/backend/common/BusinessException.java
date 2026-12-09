package com.tieedenn.backend.common;

/**
 * 业务异常：抛出后由全局异常处理器转成 code=0 + msg
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
