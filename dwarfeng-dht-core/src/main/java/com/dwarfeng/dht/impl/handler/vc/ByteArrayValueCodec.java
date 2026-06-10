package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

import java.util.Arrays;

/**
 * 字节数组值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class ByteArrayValueCodec extends AbstractBinaryValueCodec {

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof byte[])) {
            throw new ValueCodecEncodeException(value);
        }
        return Arrays.copyOf((byte[]) value, ((byte[]) value).length);
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("byte[] payload 不能为 null");
        }
        return Arrays.copyOf(bytes, bytes.length);
    }
}
