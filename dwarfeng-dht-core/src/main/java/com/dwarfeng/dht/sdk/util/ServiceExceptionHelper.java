package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.*;
import com.dwarfeng.subgrade.stack.exception.ServiceException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 异常的帮助工具类。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class ServiceExceptionHelper {

    /**
     * 向指定的映射中添加 dwarfeng-dht 默认的目标映射。
     *
     * @param map 指定的映射，允许为 null。
     * @return 添加了默认目标的映射。
     */
    public static Map<Class<? extends Exception>, ServiceException.Code> putDefaultDestination(
            Map<Class<? extends Exception>, ServiceException.Code> map) {
        if (Objects.isNull(map)) {
            map = new HashMap<>();
        }

        map.put(DhtException.class, ServiceExceptionCodes.DHT_FAILED);
        map.put(DhtEncodeException.class, ServiceExceptionCodes.DHT_ENCODE_FAILED);
        map.put(DhtDecodeException.class, ServiceExceptionCodes.DHT_DECODE_FAILED);
        map.put(DhtConfigException.class, ServiceExceptionCodes.DHT_CONFIG_FAILED);
        map.put(ChannelCodecNotFoundException.class, ServiceExceptionCodes.CHANNEL_CODEC_NOT_FOUND);
        map.put(DhtDataException.class, ServiceExceptionCodes.DHT_DATA_FAILED);
        map.put(DuplicateDataException.class, ServiceExceptionCodes.DUPLICATE_DATA);
        map.put(IllegalDataFieldException.class, ServiceExceptionCodes.ILLEGAL_DATA_FIELD);
        map.put(DhtProtocolException.class, ServiceExceptionCodes.DHT_PROTOCOL_FAILED);
        map.put(IllegalProtocolFieldException.class, ServiceExceptionCodes.ILLEGAL_PROTOCOL_FIELD);
        map.put(IncompleteFrameException.class, ServiceExceptionCodes.INCOMPLETE_FRAME);
        map.put(ValueCodecException.class, ServiceExceptionCodes.VALUE_CODEC_FAILED);
        map.put(ValueCodecEncodeException.class, ServiceExceptionCodes.VALUE_CODEC_ENCODE_FAILED);
        map.put(ValueCodecDecodeException.class, ServiceExceptionCodes.VALUE_CODEC_DECODE_FAILED);
        map.put(DhtQosException.class, ServiceExceptionCodes.DHT_QOS_FAILED);
        map.put(AmbiguousDhtHandlerException.class, ServiceExceptionCodes.AMBIGUOUS_DHT_HANDLER);
        map.put(NoDhtHandlerPresentException.class, ServiceExceptionCodes.NO_DHT_HANDLER_PRESENT);
        map.put(DhtHandlerNotFoundException.class, ServiceExceptionCodes.DHT_QOS_HANDLER_NOT_FOUND);

        return map;
    }

    private ServiceExceptionHelper() {
        throw new IllegalStateException("禁止外部实例化");
    }
}
