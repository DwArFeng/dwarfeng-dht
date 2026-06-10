package com.dwarfeng.dht.stack.exception;

/**
 * DHT 处理器歧义异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class AmbiguousDhtHandlerException extends DhtQosException {

    private static final long serialVersionUID = 8108575519848585975L;

    public AmbiguousDhtHandlerException() {
        super();
    }

    public AmbiguousDhtHandlerException(Throwable cause) {
        super(cause);
    }

    @Override
    public String getMessage() {
        return "应用上下文中有多个 DHT 处理器, 但是没有指定 handlerName";
    }
}
