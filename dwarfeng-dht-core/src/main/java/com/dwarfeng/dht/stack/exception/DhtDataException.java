package com.dwarfeng.dht.stack.exception;

/**
 * DHT 数据相关异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtDataException extends DhtException {

    private static final long serialVersionUID = 5601754036125942358L;

    public DhtDataException() {
        super();
    }

    public DhtDataException(String message) {
        super(message);
    }

    public DhtDataException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtDataException(Throwable cause) {
        super(cause);
    }
}
