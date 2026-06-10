package com.dwarfeng.dht.stack.exception;

/**
 * 不完整帧异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class IncompleteFrameException extends DhtProtocolException {

    private static final long serialVersionUID = -8781759385475762898L;

    public IncompleteFrameException() {
        super();
    }

    public IncompleteFrameException(String message) {
        super(message);
    }

    public IncompleteFrameException(String message, Throwable cause) {
        super(message, cause);
    }

    public IncompleteFrameException(Throwable cause) {
        super(cause);
    }
}
