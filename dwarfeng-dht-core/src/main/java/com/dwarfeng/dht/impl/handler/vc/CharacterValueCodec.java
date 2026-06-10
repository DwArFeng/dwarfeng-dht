package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Character 值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class CharacterValueCodec extends AbstractBinaryValueCodec {

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof Character)) {
            throw new ValueCodecEncodeException(value);
        }
        ByteBuffer buffer = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN);
        buffer.putChar((Character) value);
        return buffer.array();
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null || bytes.length != 2) {
            throw new IllegalArgumentException("Character payload 长度必须为 2");
        }
        return ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).getChar();
    }
}
