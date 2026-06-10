package com.dwarfeng.dht.sdk.handler.vc;

import com.dwarfeng.dht.sdk.util.ValueCodecExceptionHelper;
import com.dwarfeng.dht.stack.handler.ValueCodec;

/**
 * 二进制值编解码器的抽象实现。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public abstract class AbstractBinaryValueCodec implements ValueCodec {

    @Override
    public byte[] encode(Object value) throws Exception {
        try {
            return doEncode(value);
        } catch (Exception e) {
            throw ValueCodecExceptionHelper.parseEncode(e, value);
        }
    }

    @Override
    public Object decode(byte[] bytes) throws Exception {
        try {
            return doDecode(bytes);
        } catch (Exception e) {
            throw ValueCodecExceptionHelper.parseDecode(e, bytes);
        }
    }

    /**
     * 编码方法的具体实现。
     *
     * @param value 指定的业务值。
     * @return 编码后的 payload 字节数组。
     * @throws Exception 任何可能的异常。
     */
    protected abstract byte[] doEncode(Object value) throws Exception;

    /**
     * 解码方法的具体实现。
     *
     * @param bytes 指定的 payload 字节数组。
     * @return 解码后的业务值。
     * @throws Exception 任何可能的异常。
     */
    protected abstract Object doDecode(byte[] bytes) throws Exception;
}
