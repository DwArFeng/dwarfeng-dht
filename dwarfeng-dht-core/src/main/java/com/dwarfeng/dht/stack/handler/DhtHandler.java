package com.dwarfeng.dht.stack.handler;

import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.stack.exception.HandlerException;
import com.dwarfeng.subgrade.stack.handler.Handler;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * DHT 协议处理器。
 *
 * <p>
 * DHT 协议处理器将业务数据列表编码为 DHT 二进制帧数组，或者将 DHT 二进制帧数组解码为业务数据列表。
 * 本接口是 dwarfeng-dht 对外提供的唯一主 Handler。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public interface DhtHandler extends Handler {

    /**
     * 将指定的数据列表编码为 DHT 二进制帧数组。
     *
     * <p>
     * 输入数据可能包含不同通道、不同毫秒时间戳的数据，一次调用可能生成多帧。
     *
     * @param datas 指定的数据列表。
     * @return 编码后的 DHT 二进制帧数组。
     * @throws HandlerException 处理器异常。
     */
    @Nonnull
    byte[][] encode(@Nonnull List<Data> datas) throws HandlerException;

    /**
     * 将指定的 DHT 二进制帧数组解码为数据列表。
     *
     * <p>
     * 解码结果按输入帧顺序和帧内子包顺序输出。
     *
     * @param byteArrays 指定的 DHT 二进制帧数组。
     * @return 解码后的数据列表。
     * @throws HandlerException 处理器异常。
     */
    @Nonnull
    List<Data> decode(@Nonnull byte[][] byteArrays) throws HandlerException;
}
