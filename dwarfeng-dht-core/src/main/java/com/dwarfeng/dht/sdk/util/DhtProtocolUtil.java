package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.IllegalProtocolFieldException;
import com.dwarfeng.dht.stack.exception.IncompleteFrameException;
import com.dwarfeng.dutil.basic.bit.BitUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * DHT 协议转换工具。
 *
 * <p>
 * 负责 DHT 二进制帧的编码与解析，协议帧结构仅作为内部实现细节使用。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtProtocolUtil {

    private static final int PROTOCOL_FRAME_HEADER_RESERVED_BIT_OFFSET = 0;
    private static final int PROTOCOL_FRAME_HEADER_RESERVED_BIT_LENGTH = 4;
    private static final int PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_OFFSET = 4;
    private static final int PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_LENGTH = 7;
    private static final int PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_OFFSET = 11;
    private static final int PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_LENGTH = 41;
    private static final int PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_OFFSET = 52;
    private static final int PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_LENGTH = 20;

    private static final int SUB_PACKET_HEADER_RESERVED_BIT_OFFSET = 0;
    private static final int SUB_PACKET_HEADER_RESERVED_BIT_LENGTH = 2;
    private static final int SUB_PACKET_HEADER_NS_OFFSET_BIT_OFFSET = 2;
    private static final int SUB_PACKET_HEADER_NS_OFFSET_BIT_LENGTH = 20;
    private static final int SUB_PACKET_HEADER_DATA_LENGTH_BIT_OFFSET = 22;
    private static final int SUB_PACKET_HEADER_DATA_LENGTH_BIT_LENGTH = 10;

    /**
     * 将协议帧描述编码为 DHT 二进制帧。
     *
     * @param frame 协议帧描述。
     * @return 编码后的字节数组。
     */
    public static byte[] encodeFrame(ProtocolFramePayload frame) throws Exception {
        // 编码前先校验帧头各字段是否落在协议位宽允许范围内。
        validateFrameFields(frame.getChannelId(), frame.getTimestamp(), frame.getSubPackets().size());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            // 帧结构 = 9 字节协议帧头 + N 个（4 字节子包头 + payload）。
            out.write(encodeHeader(frame.getChannelId(), frame.getTimestamp(), frame.getSubPackets().size()));
            for (SubPacketPayload subPacket : frame.getSubPackets()) {
                out.write(encodeSubPacket(subPacket));
            }
        } catch (IOException e) {
            // 内存流不应产生 IO 异常，若发生则视为内部错误。
            throw new IllegalStateException("编码 DHT 帧失败", e);
        }
        return out.toByteArray();
    }

    /**
     * 将 DHT 二进制帧解码为协议帧描述。
     *
     * @param bytes 指定的字节数组。
     * @return 解码后的协议帧描述。
     */
    public static ProtocolFramePayload decodeFrame(byte[] bytes) throws Exception {
        if (Objects.isNull(bytes)) {
            throw new IncompleteFrameException("帧字节数组不能为 null");
        }
        if (bytes.length < DhtProtocolConstants.PROTOCOL_FRAME_HEADER_SIZE) {
            throw new IncompleteFrameException(
                    "帧长度不足，至少需要 " + DhtProtocolConstants.PROTOCOL_FRAME_HEADER_SIZE + " 字节"
            );
        }

        // 协议帧头 byte0 高 4 位为预留位，必须为 0。
        int protocolFrameHeaderHigh4 = BitUtil.getBitsAsInt(
                bytes, PROTOCOL_FRAME_HEADER_RESERVED_BIT_OFFSET, PROTOCOL_FRAME_HEADER_RESERVED_BIT_LENGTH
        );
        if (protocolFrameHeaderHigh4 != 0) {
            throw new IllegalProtocolFieldException("协议帧头预留位必须为 0");
        }

        // 解析 9 字节协议帧头（大端序位拼接）：
        // 预留 4 位 | 通道 ID 7 位 | 毫秒时间戳 41 位 | 子包数量 20 位。
        int channelId = BitUtil.getBitsAsInt(
                bytes, PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_OFFSET, PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_LENGTH
        );
        long timestamp = BitUtil.getBitsAsLong(
                bytes, PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_OFFSET, PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_LENGTH
        );
        int subPacketCount = BitUtil.getBitsAsInt(
                bytes,
                PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_OFFSET,
                PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_LENGTH
        );

        int offset = DhtProtocolConstants.PROTOCOL_FRAME_HEADER_SIZE;
        List<SubPacketPayload> subPackets = new ArrayList<>(subPacketCount);

        // 按协议帧头声明的子包数量逐个子包解析。
        for (int i = 0; i < subPacketCount; i++) {
            if (offset + DhtProtocolConstants.SUB_PACKET_HEADER_SIZE > bytes.length) {
                throw new IncompleteFrameException(
                        "数据不足: 解码第 " + (i + 1) + " 个子包头时，剩余字节不够"
                );
            }
            // 子包头 byte0 高 2 位为预留位，必须为 0。
            int subPacketHeaderBitOffset = offset * BitUtil.BITS_PER_BYTE;
            int subPacketHeaderHigh2 = BitUtil.getBitsAsInt(
                    bytes,
                    subPacketHeaderBitOffset + SUB_PACKET_HEADER_RESERVED_BIT_OFFSET,
                    SUB_PACKET_HEADER_RESERVED_BIT_LENGTH
            );
            if (subPacketHeaderHigh2 != 0) {
                throw new IllegalProtocolFieldException("子包预留位必须为 0");
            }

            // 解析 4 字节子包头：预留 2 位 | 纳秒偏移 20 位 | 数据长度 10 位。
            int nanoOffset = BitUtil.getBitsAsInt(
                    bytes,
                    subPacketHeaderBitOffset + SUB_PACKET_HEADER_NS_OFFSET_BIT_OFFSET,
                    SUB_PACKET_HEADER_NS_OFFSET_BIT_LENGTH
            );
            int dataLen = BitUtil.getBitsAsInt(
                    bytes,
                    subPacketHeaderBitOffset + SUB_PACKET_HEADER_DATA_LENGTH_BIT_OFFSET,
                    SUB_PACKET_HEADER_DATA_LENGTH_BIT_LENGTH
            );
            offset += DhtProtocolConstants.SUB_PACKET_HEADER_SIZE;

            if (offset + dataLen > bytes.length) {
                throw new IncompleteFrameException(
                        "数据不足: 解码第 " + (i + 1) + " 个子包数据时，需要 "
                                + dataLen + " 字节，但只剩 " + (bytes.length - offset) + " 字节"
                );
            }

            byte[] data = new byte[dataLen];
            if (dataLen > 0) {
                System.arraycopy(bytes, offset, data, 0, dataLen);
            }
            offset += dataLen;
            subPackets.add(new SubPacketPayload(nanoOffset, data));
        }

        // 不允许帧尾残留无法归属到任何子包的字节。
        if (offset != bytes.length) {
            throw new IncompleteFrameException("帧尾部存在无法归属到子包的残留字节");
        }

        return new ProtocolFramePayload(channelId, timestamp, subPackets);
    }

    /**
     * 校验帧头字段的协议合法范围。
     */
    private static void validateFrameFields(int channelId, long timestamp, int subPacketCount) throws Exception {
        if (channelId < 0 || channelId > DhtProtocolConstants.MAX_CHANNEL_ID) {
            throw new IllegalProtocolFieldException(
                    "channelId 超出范围: [0," + DhtProtocolConstants.MAX_CHANNEL_ID + "]"
            );
        }
        if (timestamp < 0 || timestamp > DhtProtocolConstants.MAX_TIMESTAMP) {
            throw new IllegalProtocolFieldException(
                    "timestamp 超出范围: [0, " + DhtProtocolConstants.MAX_TIMESTAMP + "]"
            );
        }
        if (subPacketCount < 0 || subPacketCount > DhtProtocolConstants.MAX_SUB_PACKET_COUNT) {
            throw new IllegalProtocolFieldException(
                    "subPacketCount 超出范围: [0, " + DhtProtocolConstants.MAX_SUB_PACKET_COUNT + "]"
            );
        }
    }

    /**
     * 编码 9 字节协议帧头。
     *
     * <p>
     * 位布局与 fm-dht 参考协议一致，高 4 位预留恒为 0。
     */
    private static byte[] encodeHeader(int channelId, long timestamp, int subPacketCount) throws Exception {
        validateFrameFields(channelId, timestamp, subPacketCount);
        byte[] header = new byte[DhtProtocolConstants.PROTOCOL_FRAME_HEADER_SIZE];
        // 预留位保持默认 0，仅写入协议字段。
        BitUtil.setBitsFromInt(
                header,
                PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_OFFSET,
                channelId,
                PROTOCOL_FRAME_HEADER_CHANNEL_ID_BIT_LENGTH
        );
        BitUtil.setBitsFromLong(
                header,
                PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_OFFSET,
                timestamp,
                PROTOCOL_FRAME_HEADER_TIMESTAMP_BIT_LENGTH
        );
        BitUtil.setBitsFromInt(
                header,
                PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_OFFSET,
                subPacketCount,
                PROTOCOL_FRAME_HEADER_SUB_PACKET_COUNT_BIT_LENGTH
        );
        return header;
    }

    /**
     * 编码单个子包（4 字节子包头 + payload）。
     */
    // 为了保证代码的可读性，此处代码不做简化。
    @SuppressWarnings("ExtractMethodRecommender")
    private static byte[] encodeSubPacket(SubPacketPayload subPacket) throws Exception {
        int nanoOffset = subPacket.getNanoOffset();
        byte[] data = subPacket.getData();
        int dataLen = subPacket.getDataLength();
        if (nanoOffset < 0 || nanoOffset > DhtProtocolConstants.MAX_NANO_OFFSET) {
            throw new IllegalProtocolFieldException(
                    "nanoOffset 超出范围: [0, " + DhtProtocolConstants.MAX_NANO_OFFSET + "]"
            );
        }
        if (dataLen > DhtProtocolConstants.MAX_DATA_LENGTH) {
            throw new IllegalProtocolFieldException(
                    "payload 长度超出范围: [0, " + DhtProtocolConstants.MAX_DATA_LENGTH + "]"
            );
        }

        byte[] result = new byte[DhtProtocolConstants.SUB_PACKET_HEADER_SIZE + dataLen];
        // 子包头预留位保持默认 0，仅写入协议字段。
        BitUtil.setBitsFromInt(
                result, SUB_PACKET_HEADER_NS_OFFSET_BIT_OFFSET, nanoOffset, SUB_PACKET_HEADER_NS_OFFSET_BIT_LENGTH
        );
        BitUtil.setBitsFromInt(
                result, SUB_PACKET_HEADER_DATA_LENGTH_BIT_OFFSET, dataLen, SUB_PACKET_HEADER_DATA_LENGTH_BIT_LENGTH
        );
        if (dataLen > 0) {
            System.arraycopy(data, 0, result, DhtProtocolConstants.SUB_PACKET_HEADER_SIZE, dataLen);
        }
        return result;
    }

    private DhtProtocolUtil() {
        throw new IllegalStateException("禁止外部实例化");
    }

    /**
     * 协议帧描述。
     *
     * <p>
     * 聚合帧头三要素（通道 ID、毫秒时间戳、子包列表），供编码器一次性生成完整帧字节。
     *
     * @author DwArFeng
     * @since 1.0.0
     */
    public static final class ProtocolFramePayload {

        private final int channelId;
        private final long timestamp;
        private final List<SubPacketPayload> subPackets;

        public ProtocolFramePayload(int channelId, long timestamp, List<SubPacketPayload> subPackets) {
            this.channelId = channelId;
            this.timestamp = timestamp;
            // 防御性拷贝并冻结子包列表，避免外部修改影响编码结果。
            this.subPackets = Collections.unmodifiableList(new ArrayList<>(subPackets));
        }

        public int getChannelId() {
            return channelId;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public List<SubPacketPayload> getSubPackets() {
            return subPackets;
        }

        @Override
        public String toString() {
            return "ProtocolFramePayload{" +
                    "channelId=" + channelId +
                    ", timestamp=" + timestamp +
                    ", subPackets=" + subPackets +
                    '}';
        }
    }

    /**
     * 协议子包描述。
     *
     * <p>
     * 对应线缆格式中的数据子包头及其 payload 数据区，纳秒偏移相对帧头毫秒时间戳表达。
     *
     * @author DwArFeng
     * @since 1.0.0
     */
    public static final class SubPacketPayload {

        private final int nanoOffset;
        private final byte[] data;

        public SubPacketPayload(int nanoOffset, byte[] data) {
            this.nanoOffset = nanoOffset;
            // null 数据视为零长度 payload，避免编码时出现 NPE。
            this.data = Objects.nonNull(data) ? data : new byte[0];
        }

        public int getNanoOffset() {
            return nanoOffset;
        }

        public byte[] getData() {
            return data;
        }

        public int getDataLength() {
            return data.length;
        }

        @Override
        public String toString() {
            return "SubPacketPayload{" +
                    "nanoOffset=" + nanoOffset +
                    ", data=" + Arrays.toString(data) +
                    '}';
        }
    }
}
