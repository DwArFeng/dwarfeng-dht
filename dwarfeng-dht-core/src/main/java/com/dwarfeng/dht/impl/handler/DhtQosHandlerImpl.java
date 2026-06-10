package com.dwarfeng.dht.impl.handler;

import com.dwarfeng.dht.stack.exception.AmbiguousDhtHandlerException;
import com.dwarfeng.dht.stack.exception.DhtHandlerNotFoundException;
import com.dwarfeng.dht.stack.exception.NoDhtHandlerPresentException;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.handler.DhtQosHandler;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.sdk.exception.HandlerExceptionHelper;
import com.dwarfeng.subgrade.stack.exception.HandlerException;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DHT QoS 处理器实现。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtQosHandlerImpl implements DhtQosHandler {

    private final Map<String, DhtHandler> dhtHandlerMap;

    public DhtQosHandlerImpl(Map<String, DhtHandler> dhtHandlerMap) {
        Map<String, DhtHandler> source = Optional.ofNullable(dhtHandlerMap).orElse(Collections.emptyMap());
        this.dhtHandlerMap = Collections.unmodifiableMap(new HashMap<>(source));
    }

    @Override
    public List<String> listHandlerNames() throws HandlerException {
        try {
            List<String> handlerNames = dhtHandlerMap.keySet().stream().sorted().collect(Collectors.toList());
            return Collections.unmodifiableList(handlerNames);
        } catch (Exception e) {
            throw HandlerExceptionHelper.parse(e);
        }
    }

    @Nonnull
    @Override
    public byte[][] encode(@Nullable String handlerName, @Nonnull List<Data> datas) throws HandlerException {
        try {
            return determineHandler(handlerName).encode(datas);
        } catch (Exception e) {
            throw HandlerExceptionHelper.parse(e);
        }
    }

    @Nonnull
    @Override
    public List<Data> decode(@Nullable String handlerName, @Nonnull byte[][] byteArrays) throws HandlerException {
        try {
            return determineHandler(handlerName).decode(byteArrays);
        } catch (Exception e) {
            throw HandlerExceptionHelper.parse(e);
        }
    }

    private DhtHandler determineHandler(@Nullable String handlerName) throws Exception {
        if (dhtHandlerMap.isEmpty()) {
            throw new NoDhtHandlerPresentException();
        }
        if (handlerName == null) {
            if (dhtHandlerMap.size() == 1) {
                return dhtHandlerMap.values().iterator().next();
            } else {
                throw new AmbiguousDhtHandlerException();
            }
        } else {
            if (!dhtHandlerMap.containsKey(handlerName)) {
                throw new DhtHandlerNotFoundException(handlerName);
            }
            return dhtHandlerMap.get(handlerName);
        }
    }

    @Override
    public String toString() {
        return "DhtQosHandlerImpl{" +
                "dhtHandlerMap=" + dhtHandlerMap +
                '}';
    }
}
