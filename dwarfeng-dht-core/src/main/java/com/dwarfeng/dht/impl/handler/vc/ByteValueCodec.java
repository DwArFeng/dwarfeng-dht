package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

/**
 * Byte 值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class ByteValueCodec extends AbstractBinaryValueCodec {

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof Byte)) {
            throw new ValueCodecEncodeException(value);
        }
        return new byte[]{(Byte) value};
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null || bytes.length != 1) {
            throw new IllegalArgumentException("Byte payload 长度必须为 1");
        }
        return bytes[0];
    }
}
