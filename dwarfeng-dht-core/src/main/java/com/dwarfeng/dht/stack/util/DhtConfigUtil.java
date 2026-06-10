package com.dwarfeng.dht.stack.util;

import com.dwarfeng.dht.sdk.util.DhtProtocolConstants;
import com.dwarfeng.dht.stack.handler.ValueCodec;

import java.util.Map;
import java.util.Objects;

/**
 * DHT 编解码配置工具类。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtConfigUtil {

    /**
     * 检查指定的通道值编解码器映射是否合法。
     *
     * @param valueCodecMap 指定的通道值编解码器映射。
     */
    public static void checkValueCodecMap(Map<Integer, ValueCodec> valueCodecMap) {
        if (Objects.isNull(valueCodecMap) || valueCodecMap.isEmpty()) {
            throw new NullPointerException("通道值编解码器映射不能为 null 或空");
        }
        for (Map.Entry<Integer, ValueCodec> entry : valueCodecMap.entrySet()) {
            if (Objects.isNull(entry.getKey())) {
                throw new NullPointerException("通道 ID 不能为 null");
            }
            int channelId = entry.getKey();
            if (channelId < 0 || channelId > DhtProtocolConstants.MAX_CHANNEL_ID) {
                throw new IllegalArgumentException(
                        "通道 ID 超出范围：[0, " + DhtProtocolConstants.MAX_CHANNEL_ID + "], 实际: " + channelId
                );
            }
            if (Objects.isNull(entry.getValue())) {
                throw new NullPointerException("通道 " + channelId + " 的值编解码器不能为 null");
            }
        }
    }

    private DhtConfigUtil() {
        throw new IllegalStateException("禁止外部实例化");
    }
}
