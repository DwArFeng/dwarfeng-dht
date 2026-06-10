package com.dwarfeng.dht.stack.exception;

/**
 * DHT 处理器未找到异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtHandlerNotFoundException extends DhtQosException {

    private static final long serialVersionUID = 4871677852679050655L;

    private final String handlerName;

    public DhtHandlerNotFoundException(String handlerName) {
        this.handlerName = handlerName;
    }

    public DhtHandlerNotFoundException(Throwable cause, String handlerName) {
        super(cause);
        this.handlerName = handlerName;
    }

    public String getHandlerName() {
        return handlerName;
    }

    @Override
    public String getMessage() {
        return "应用上下文中没有找到名称为 " + handlerName + " 的 DHT 处理器";
    }
}
