package com.dwarfeng.dht.stack.exception;

/**
 * DHT 解码入口兜底异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtDecodeException extends DhtException {

    private static final long serialVersionUID = -8303784715983380379L;

    public DhtDecodeException() {
        super();
    }

    public DhtDecodeException(String message) {
        super(message);
    }

    public DhtDecodeException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtDecodeException(Throwable cause) {
        super(cause);
    }
}
