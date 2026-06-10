package com.dwarfeng.dht.stack.struct;

import com.dwarfeng.dht.stack.handler.ValueCodec;
import com.dwarfeng.dht.stack.util.DhtConfigUtil;
import com.dwarfeng.dutil.basic.prog.Buildable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * DHT 编解码配置。
 *
 * <p>
 * 配置对象持有通道 ID 与 <code>ValueCodec</code> 的固定映射关系，用于编码和解码时查找通道值编解码器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtConfig {

    private final Map<Integer, ValueCodec> valueCodecMap;

    public DhtConfig(Map<Integer, ValueCodec> valueCodecMap) {
        this(valueCodecMap, false);
    }

    private DhtConfig(Map<Integer, ValueCodec> valueCodecMap, boolean paramReliable) {
        if (!paramReliable) {
            DhtConfigUtil.checkValueCodecMap(valueCodecMap);
        }
        this.valueCodecMap = Collections.unmodifiableMap(new HashMap<>(valueCodecMap));
    }

    /**
     * 获取通道 ID 与值编解码器的映射。
     *
     * @return 不可变的通道 ID 与值编解码器映射。
     */
    public Map<Integer, ValueCodec> getValueCodecMap() {
        return valueCodecMap;
    }

    @Override
    public String toString() {
        return "DhtConfig{" +
                "valueCodecMap=" + valueCodecMap +
                '}';
    }

    /**
     * DHT 编解码配置构建器。
     */
    public static final class Builder implements Buildable<DhtConfig> {

        private Map<Integer, ValueCodec> valueCodecMap;

        public Builder() {
        }

        /**
         * 设置通道 ID 与值编解码器的映射。
         *
         * @param valueCodecMap 指定的映射。
         * @return 构建器自身。
         */
        public Builder setValueCodecMap(Map<Integer, ValueCodec> valueCodecMap) {
            this.valueCodecMap = valueCodecMap;
            return this;
        }

        @Override
        public DhtConfig build() {
            DhtConfigUtil.checkValueCodecMap(valueCodecMap);
            return new DhtConfig(valueCodecMap, true);
        }

        @Override
        public String toString() {
            return "Builder{" +
                    "valueCodecMap=" + valueCodecMap +
                    '}';
        }
    }
}
