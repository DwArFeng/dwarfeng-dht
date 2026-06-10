package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.sdk.handler.vc.AbstractBinaryValueCodec;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Date;

/**
 * Date 值编解码器。
 *
 * <p>
 * 使用 8 字节大端毫秒时间戳表示 <code>Date</code>。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DateValueCodec extends AbstractBinaryValueCodec {

    @Override
    protected byte[] doEncode(Object value) throws Exception {
        if (!(value instanceof Date)) {
            throw new ValueCodecEncodeException(value);
        }
        ByteBuffer buffer = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN);
        buffer.putLong(((Date) value).getTime());
        return buffer.array();
    }

    @Override
    protected Object doDecode(byte[] bytes) {
        if (bytes == null || bytes.length != 8) {
            throw new IllegalArgumentException("Date payload 长度必须为 8");
        }
        long time = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).getLong();
        return new Date(time);
    }
}
