package com.dwarfeng.dht.stack.exception;

/**
 * DHT 协议相关异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtProtocolException extends DhtException {

    private static final long serialVersionUID = 5645526949859361772L;

    public DhtProtocolException() {
        super();
    }

    public DhtProtocolException(String message) {
        super(message);
    }

    public DhtProtocolException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtProtocolException(Throwable cause) {
        super(cause);
    }
}
