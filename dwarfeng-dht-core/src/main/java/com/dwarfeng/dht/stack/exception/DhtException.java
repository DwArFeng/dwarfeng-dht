package com.dwarfeng.dht.stack.exception;

import com.dwarfeng.subgrade.stack.exception.HandlerException;

/**
 * DHT 模块 Handler 层基础异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtException extends HandlerException {

    private static final long serialVersionUID = 1578181193545398913L;

    public DhtException() {
        super();
    }

    public DhtException(String message) {
        super(message);
    }

    public DhtException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtException(Throwable cause) {
        super(cause);
    }
}
