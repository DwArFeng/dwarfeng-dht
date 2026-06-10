package com.dwarfeng.dht.stack.exception;

/**
 * 非法协议字段异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class IllegalProtocolFieldException extends DhtProtocolException {

    private static final long serialVersionUID = -1010207392717552649L;

    public IllegalProtocolFieldException() {
        super();
    }

    public IllegalProtocolFieldException(String message) {
        super(message);
    }

    public IllegalProtocolFieldException(String message, Throwable cause) {
        super(message, cause);
    }

    public IllegalProtocolFieldException(Throwable cause) {
        super(cause);
    }
}
