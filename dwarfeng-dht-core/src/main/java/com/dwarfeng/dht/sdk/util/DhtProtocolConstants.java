package com.dwarfeng.dht.sdk.util;

/**
 * DHT 协议常量。
 *
 * <p>
 * 定义协议相关的位宽限制、固定长度和字段最大值。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtProtocolConstants {

    /**
     * 协议帧头固定长度：9 字节。
     */
    public static final int PROTOCOL_FRAME_HEADER_SIZE = 9;

    /**
     * 数据子包头固定部分长度：4 字节。
     */
    public static final int SUB_PACKET_HEADER_SIZE = 4;

    /**
     * 通道 ID 最大值（7 位：0 - 127）。
     */
    public static final int MAX_CHANNEL_ID = 0x7F;

    /**
     * 毫秒时间戳最大值（41 位）。
     */
    public static final long MAX_TIMESTAMP = (1L << 41) - 1;

    /**
     * 子包数量最大值（20 位）。
     */
    public static final int MAX_SUB_PACKET_COUNT = 0xFFFFF;

    /**
     * 纳秒偏移协议字段最大值（20 位）。
     */
    public static final int MAX_NANO_OFFSET = 0xFFFFF;

    /**
     * 业务数据毫秒内纳秒偏移自然最大值。
     */
    public static final int MAX_NATURAL_NANO_OFFSET = 999_999;

    /**
     * 单个子包 payload 最大长度（10 位：0 - 1023 字节）。
     */
    public static final int MAX_DATA_LENGTH = 0x3FF;

    private DhtProtocolConstants() {
        throw new IllegalStateException("禁止外部实例化");
    }
}
