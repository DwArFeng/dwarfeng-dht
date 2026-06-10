package com.dwarfeng.dht.stack.exception;

/**
 * 没有 DHT 处理器异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class NoDhtHandlerPresentException extends DhtQosException {

    private static final long serialVersionUID = -254097216691575992L;

    public NoDhtHandlerPresentException() {
        super();
    }

    public NoDhtHandlerPresentException(Throwable cause) {
        super(cause);
    }

    @Override
    public String getMessage() {
        return "应用上下文中没有 DHT 处理器";
    }
}
