package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

/**
 * Boolean 值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class BooleanValueCodec extends AbstractBinaryValueCodec {

    private static final byte TRUE_BYTE = 1;
    private static final byte FALSE_BYTE = 0;

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof Boolean)) {
            throw new ValueCodecEncodeException(value);
        }
        return new byte[]{(Boolean) value ? TRUE_BYTE : FALSE_BYTE};
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null || bytes.length != 1) {
            throw new IllegalArgumentException("Boolean payload 长度必须为 1");
        }
        if (bytes[0] == TRUE_BYTE) {
            return Boolean.TRUE;
        }
        if (bytes[0] == FALSE_BYTE) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Boolean payload 非法: " + bytes[0]);
    }
}
