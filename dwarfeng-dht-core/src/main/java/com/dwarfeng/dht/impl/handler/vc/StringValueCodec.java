package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * String 值编解码器。
 *
 * <p>
 * 默认使用 UTF-8 编码。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class StringValueCodec extends AbstractBinaryValueCodec {

    private final Charset charset;

    public StringValueCodec() {
        this(StandardCharsets.UTF_8);
    }

    public StringValueCodec(Charset charset) {
        this.charset = charset;
    }

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof String)) {
            throw new ValueCodecEncodeException(value);
        }
        return ((String) value).getBytes(charset);
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("String payload 不能为 null");
        }
        return new String(bytes, charset);
    }
}
