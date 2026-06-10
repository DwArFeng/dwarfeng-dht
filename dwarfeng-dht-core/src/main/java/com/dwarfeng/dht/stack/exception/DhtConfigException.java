package com.dwarfeng.dht.stack.exception;

/**
 * DHT 配置异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtConfigException extends DhtException {

    private static final long serialVersionUID = -5255955707598360998L;

    public DhtConfigException() {
        super();
    }

    public DhtConfigException(String message) {
        super(message);
    }

    public DhtConfigException(String message, Throwable cause) {
        super(message, cause);
    }

    public DhtConfigException(Throwable cause) {
        super(cause);
    }
}
