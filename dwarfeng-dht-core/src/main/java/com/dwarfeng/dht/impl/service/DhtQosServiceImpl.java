package com.dwarfeng.dht.impl.service;

import com.dwarfeng.dht.stack.handler.DhtQosHandler;
import com.dwarfeng.dht.stack.service.DhtQosService;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.sdk.exception.ServiceExceptionHelper;
import com.dwarfeng.subgrade.stack.exception.ServiceException;
import com.dwarfeng.subgrade.stack.exception.ServiceExceptionMapper;
import com.dwarfeng.subgrade.stack.log.LogLevel;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * DHT QoS 服务实现。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtQosServiceImpl implements DhtQosService {

    private final DhtQosHandler dhtQosHandler;
    private final ServiceExceptionMapper sem;

    public DhtQosServiceImpl(DhtQosHandler dhtQosHandler, ServiceExceptionMapper sem) {
        this.dhtQosHandler = dhtQosHandler;
        this.sem = sem;
    }

    @Override
    public List<String> listHandlerNames() throws ServiceException {
        try {
            return dhtQosHandler.listHandlerNames();
        } catch (Exception e) {
            throw ServiceExceptionHelper.logParse("列出所有 DHT 处理器名称时发生异常", LogLevel.WARN, e, sem);
        }
    }

    @Nonnull
    @Override
    public byte[][] encode(@Nullable String handlerName, @Nonnull List<Data> datas) throws ServiceException {
        try {
            return dhtQosHandler.encode(handlerName, datas);
        } catch (Exception e) {
            throw ServiceExceptionHelper.logParse("DHT 编码时发生异常", LogLevel.WARN, e, sem);
        }
    }

    @Nonnull
    @Override
    public List<Data> decode(@Nullable String handlerName, @Nonnull byte[][] byteArrays) throws ServiceException {
        try {
            return dhtQosHandler.decode(handlerName, byteArrays);
        } catch (Exception e) {
            throw ServiceExceptionHelper.logParse("DHT 解码时发生异常", LogLevel.WARN, e, sem);
        }
    }
}
