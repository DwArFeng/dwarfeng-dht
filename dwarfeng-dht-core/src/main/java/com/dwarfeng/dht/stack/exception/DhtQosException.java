package com.dwarfeng.dht.stack.exception;

import com.dwarfeng.subgrade.stack.exception.HandlerException;

/**
 * DHT QoS 路由异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtQosException extends HandlerException {

    private static final long serialVersionUID = -5072316897541819013L;

    public DhtQosException() {
        super();
    }

    public DhtQosException(String message) {
        super(message);
    }

    public DhtQosException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtQosException(Throwable cause) {
        super(cause);
    }
}
