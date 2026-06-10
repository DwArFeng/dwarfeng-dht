package com.dwarfeng.dht.stack.service;

import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.stack.exception.ServiceException;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * DHT QoS 服务。
 *
 * <p>
 * 参数 <code>handlerName</code> 为对应 {@link DhtHandler} 实例的 <code>bean name</code>。<br>
 * 当应用上下文中只有一个 {@link DhtHandler} 时，参数 <code>handlerName</code> 可以为 <code>null</code>。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public interface DhtQosService {

    /**
     * 列出所有 DHT 处理器名称。
     *
     * <p>
     * 返回结果按字典序排序且不可变。
     *
     * @return 所有处理器的名称组成的列表（按字典序排序，不可变）。
     * @throws ServiceException 服务异常。
     */
    List<String> listHandlerNames() throws ServiceException;

    /**
     * 将指定的数据列表编码为 DHT 二进制帧数组。
     *
     * @param handlerName 处理器名称，允许为 <code>null</code>。
     * @param datas    指定的数据列表。
     * @return 编码后的 DHT 二进制帧数组。
     * @throws ServiceException 服务异常。
     */
    @Nonnull
    byte[][] encode(@Nullable String handlerName, @Nonnull List<Data> datas) throws ServiceException;

    /**
     * 将指定的 DHT 二进制帧数组解码为数据列表。
     *
     * @param handlerName 处理器名称，允许为 <code>null</code>。
     * @param byteArrays  指定的 DHT 二进制帧数组。
     * @return 解码后的数据列表。
     * @throws ServiceException 服务异常。
     */
    @Nonnull
    List<Data> decode(@Nullable String handlerName, @Nonnull byte[][] byteArrays) throws ServiceException;
}
