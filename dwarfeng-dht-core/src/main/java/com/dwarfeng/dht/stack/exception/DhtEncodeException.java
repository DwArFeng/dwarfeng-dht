package com.dwarfeng.dht.stack.exception;

/**
 * DHT 编码入口兜底异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtEncodeException extends DhtException {

    private static final long serialVersionUID = -3573198494204745611L;

    public DhtEncodeException() {
        super();
    }

    public DhtEncodeException(String message) {
        super(message);
    }

    public DhtEncodeException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtEncodeException(Throwable cause) {
        super(cause);
    }
}
