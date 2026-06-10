package com.dwarfeng.dht.stack.exception;

import com.dwarfeng.subgrade.stack.exception.HandlerException;

/**
 * 值编解码器异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class ValueCodecException extends HandlerException {

    private static final long serialVersionUID = -8705655468285591392L;

    public ValueCodecException() {
        super();
    }

    public ValueCodecException(Throwable cause) {
        super(cause);
    }

    @Override
    public String getMessage() {
        return "值编解码器异常";
    }
}
