package com.dwarfeng.dht.stack.exception;

/**
 * 非法数据字段异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class IllegalDataFieldException extends DhtDataException {

    private static final long serialVersionUID = 767124368012070656L;

    public IllegalDataFieldException() {
        super();
    }

    public IllegalDataFieldException(String message) {
        super(message);
    }

    public IllegalDataFieldException(String message, Throwable cause) {
        super(message, cause);
    }

    public IllegalDataFieldException(Throwable cause) {
        super(cause);
    }
}
