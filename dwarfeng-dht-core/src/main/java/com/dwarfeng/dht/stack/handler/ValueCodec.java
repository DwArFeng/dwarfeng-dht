package com.dwarfeng.dht.stack.handler;

/**
 * 值编解码器。
 *
 * <p>
 * 值编解码器负责单个通道业务值与协议 payload 字节数组之间的互转。
 * 通道 ID 由 <code>DhtConfig.valueCodecMap</code> 决定，不在本接口中传递。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public interface ValueCodec {

    /**
     * 将指定的业务值编码为 payload 字节数组。
     *
     * @param value 指定的业务值。
     * @return 编码后的 payload 字节数组。
     * @throws Exception 任何可能的异常。
     */
    byte[] encode(Object value) throws Exception;

    /**
     * 将指定的 payload 字节数组解码为业务值。
     *
     * @param bytes 指定的 payload 字节数组。
     * @return 解码后的业务值。
     * @throws Exception 任何可能的异常。
     */
    Object decode(byte[] bytes) throws Exception;
}
