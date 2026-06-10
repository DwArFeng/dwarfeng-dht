package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Long 值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class LongValueCodec extends AbstractBinaryValueCodec {

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof Long)) {
            throw new ValueCodecEncodeException(value);
        }
        ByteBuffer buffer = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN);
        buffer.putLong((Long) value);
        return buffer.array();
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null || bytes.length != 8) {
            throw new IllegalArgumentException("Long payload 长度必须为 8");
        }
        return ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).getLong();
    }
}
