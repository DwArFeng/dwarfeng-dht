package com.dwarfeng.dht.stack.exception;

import java.util.Arrays;

/**
 * 值编解码器解码异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class ValueCodecDecodeException extends ValueCodecException {

    private static final long serialVersionUID = 5741344918563318064L;
    
    private final byte[] bytes;

    public ValueCodecDecodeException(byte[] bytes) {
        this.bytes = bytes;
    }

    public ValueCodecDecodeException(Throwable cause, byte[] bytes) {
        super(cause);
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }

    @Override
    public String getMessage() {
        return "值编解码器解码异常, payload: " + Arrays.toString(bytes);
    }
}
