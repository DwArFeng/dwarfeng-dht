package com.dwarfeng.dht.impl.handler;

import com.dwarfeng.dht.sdk.util.DhtExceptionHelper;
import com.dwarfeng.dht.sdk.util.DhtProtocolConstants;
import com.dwarfeng.dht.sdk.util.DhtProtocolUtil;
import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.exception.ChannelCodecNotFoundException;
import com.dwarfeng.dht.stack.exception.DuplicateDataException;
import com.dwarfeng.dht.stack.exception.IllegalDataFieldException;
import com.dwarfeng.dht.stack.exception.IncompleteFrameException;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.handler.ValueCodec;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.dht.stack.struct.DhtConfig;
import com.dwarfeng.subgrade.sdk.interceptor.analyse.BehaviorAnalyse;
import com.dwarfeng.subgrade.sdk.interceptor.analyse.SkipRecord;
import com.dwarfeng.subgrade.stack.exception.HandlerException;

import javax.annotation.Nonnull;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * DHT 协议处理器实现。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtHandlerImpl implements DhtHandler {

    private final DhtConfig config;
    private final Lock lock = new ReentrantLock();

    public DhtHandlerImpl(DhtConfig config) {
        this.config = config;
    }

    @Nonnull
    @BehaviorAnalyse
    @SkipRecord
    @Override
    public byte[][] encode(@Nonnull @SkipRecord List<Data> datas) throws HandlerException {
        lock.lock();
        try {
            return doEncode(datas);
        } catch (Exception e) {
            throw DhtExceptionHelper.parseEncode(e);
        } finally {
            lock.unlock();
        }
    }

    private byte[][] doEncode(List<Data> datas) throws Exception {
        if (Objects.isNull(datas)) {
            throw new IllegalDataFieldException("数据列表不能为 null");
        }
        // 空列表不产生任何帧，直接返回空数组。
        if (datas.isEmpty()) {
            return new byte[0][];
        }

        // 先校验每条数据的字段合法性，并检查是否存在重复的唯一键。
        validateAndCheckDuplicate(datas);

        // 按 channelId + 毫秒时间戳分组：同一通道、同一毫秒的数据会合并为一帧。
        // 使用 LinkedHashMap 保持与输入列表一致的分组出现顺序。
        Map<FrameGroupKey, List<Data>> groupedData = new LinkedHashMap<>();
        for (Data data : datas) {
            FrameGroupKey key = new FrameGroupKey(data.getChannelId(), data.getHappenedDate().getTime());
            groupedData.computeIfAbsent(key, ignored -> new ArrayList<>()).add(data);
        }

        byte[][] frames = new byte[groupedData.size()][];
        int index = 0;
        for (Map.Entry<FrameGroupKey, List<Data>> entry : groupedData.entrySet()) {
            FrameGroupKey key = entry.getKey();
            List<Data> groupDatas = entry.getValue();
            List<DhtProtocolUtil.SubPacketPayload> subPackets = new ArrayList<>(groupDatas.size());

            // 组内每条 Data 对应一个子包：业务值经通道 codec 编码为 payload，
            // 毫秒内纳秒偏移写入子包纳秒偏移字段。
            for (Data data : groupDatas) {
                ValueCodec valueCodec = lookupValueCodec(key.channelId);
                byte[] payload = valueCodec.encode(data.getValue());
                subPackets.add(new DhtProtocolUtil.SubPacketPayload(
                        data.getHappenedDateNanoOffset(), payload
                ));
            }

            // 组装协议帧描述并编码为完整 DHT 二进制帧。
            DhtProtocolUtil.ProtocolFramePayload framePayload = new DhtProtocolUtil.ProtocolFramePayload(
                    key.channelId, key.timestamp, subPackets
            );
            frames[index++] = DhtProtocolUtil.encodeFrame(framePayload);
        }
        return frames;
    }

    private void validateAndCheckDuplicate(List<Data> datas) throws HandlerException {
        Set<DataUniqueKey> uniqueKeys = new HashSet<>();
        for (Data data : datas) {
            if (Objects.isNull(data)) {
                throw new IllegalDataFieldException("数据列表不能包含 null 元素");
            }
            validateDataFields(data);
            // 唯一键由 channelId、毫秒时间戳和纳秒偏移共同决定，三者完全相同视为重复数据。
            DataUniqueKey uniqueKey = new DataUniqueKey(
                    data.getChannelId(),
                    data.getHappenedDate().getTime(),
                    data.getHappenedDateNanoOffset()
            );
            if (!uniqueKeys.add(uniqueKey)) {
                throw new DuplicateDataException(
                        data.getChannelId(),
                        data.getHappenedDate().getTime(),
                        data.getHappenedDateNanoOffset()
                );
            }
        }
    }

    // 对部分标注为 @Nonnull 的方法进行空值检查，以避免使用者强行传入不合法的数据。
    @SuppressWarnings("ConstantValue")
    private void validateDataFields(Data data) throws HandlerException {
        int channelId = data.getChannelId();
        if (channelId < 0 || channelId > DhtProtocolConstants.MAX_CHANNEL_ID) {
            throw new IllegalDataFieldException(
                    "channelId 超出范围：[0, " + DhtProtocolConstants.MAX_CHANNEL_ID + "], 实际: " + channelId
            );
        }
        if (Objects.isNull(data.getHappenedDate())) {
            throw new IllegalDataFieldException("happenedDate 不能为 null");
        }
        long timestamp = data.getHappenedDate().getTime();
        // 毫秒时间戳必须落在协议帧头 41 位字段可表达范围内。
        if (timestamp < 0 || timestamp > DhtProtocolConstants.MAX_TIMESTAMP) {
            throw new IllegalDataFieldException(
                    "happenedDate 毫秒值超出协议范围：[0, " + DhtProtocolConstants.MAX_TIMESTAMP + "]"
            );
        }
        int nanoOffset = data.getHappenedDateNanoOffset();
        // 纳秒偏移使用自然毫秒内范围，与业务 Data 语义保持一致。
        if (nanoOffset < 0 || nanoOffset > DhtProtocolConstants.MAX_NATURAL_NANO_OFFSET) {
            throw new IllegalDataFieldException(
                    "happenedDateNanoOffset 超出范围：[0, " + DhtProtocolConstants.MAX_NATURAL_NANO_OFFSET + "]"
            );
        }
    }

    @Nonnull
    @BehaviorAnalyse
    @SkipRecord
    @Override
    public List<Data> decode(@Nonnull @SkipRecord byte[][] byteArrays) throws HandlerException {
        lock.lock();
        try {
            return doDecode(byteArrays);
        } catch (Exception e) {
            throw DhtExceptionHelper.parseDecode(e);
        } finally {
            lock.unlock();
        }
    }

    private List<Data> doDecode(byte[][] byteArrays) throws Exception {
        if (Objects.isNull(byteArrays)) {
            throw new IncompleteFrameException("帧数组不能为 null");
        }

        List<Data> result = new ArrayList<>();
        // 按输入帧数组顺序逐帧解析，帧内再按子包顺序还原 Data。
        for (byte[] bytes : byteArrays) {
            if (Objects.isNull(bytes)) {
                throw new IncompleteFrameException("帧数组不能包含 null 元素");
            }
            DhtProtocolUtil.ProtocolFramePayload frame = DhtProtocolUtil.decodeFrame(bytes);
            ValueCodec valueCodec = lookupValueCodec(frame.getChannelId());
            // 帧头毫秒时间戳作为该帧内所有子包共享的发生时间。
            Date happenedDate = new Date(frame.getTimestamp());

            for (DhtProtocolUtil.SubPacketPayload subPacket : frame.getSubPackets()) {
                Object value = valueCodec.decode(subPacket.getData());
                result.add(new GeneralData(
                        frame.getChannelId(),
                        happenedDate,
                        subPacket.getNanoOffset(),
                        value
                ));
            }
        }
        return result;
    }

    private ValueCodec lookupValueCodec(int channelId) throws HandlerException {
        Map<Integer, ValueCodec> valueCodecMap = config.getValueCodecMap();
        ValueCodec valueCodec = valueCodecMap.get(channelId);
        if (Objects.isNull(valueCodec)) {
            throw new ChannelCodecNotFoundException(channelId);
        }
        return valueCodec;
    }

    /**
     * 帧分组键。
     *
     * <p>
     * 编码时按 <code>channelId + 毫秒时间戳</code> 分组，同一键下的数据会被写入同一 DHT 帧。
     *
     * @author DwArFeng
     * @since 1.0.0
     */
    private static final class FrameGroupKey {

        private final int channelId;
        private final long timestamp;

        private FrameGroupKey(int channelId, long timestamp) {
            this.channelId = channelId;
            this.timestamp = timestamp;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            FrameGroupKey that = (FrameGroupKey) o;
            return channelId == that.channelId && timestamp == that.timestamp;
        }

        @Override
        public int hashCode() {
            int result = channelId;
            result = 31 * result + Long.hashCode(timestamp);
            return result;
        }

        @Override
        public String toString() {
            return "FrameGroupKey{" +
                    "channelId=" + channelId +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }

    /**
     * 数据唯一键。
     *
     * <p>
     * 编码前用于检测重复数据，键由通道 ID、毫秒时间戳和纳秒偏移共同组成。
     *
     * @author DwArFeng
     * @since 1.0.0
     */
    private static final class DataUniqueKey {

        private final int channelId;
        private final long timestamp;
        private final int nanoOffset;

        private DataUniqueKey(int channelId, long timestamp, int nanoOffset) {
            this.channelId = channelId;
            this.timestamp = timestamp;
            this.nanoOffset = nanoOffset;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            DataUniqueKey that = (DataUniqueKey) o;
            return channelId == that.channelId && timestamp == that.timestamp && nanoOffset == that.nanoOffset;
        }

        @Override
        public int hashCode() {
            int result = channelId;
            result = 31 * result + Long.hashCode(timestamp);
            result = 31 * result + nanoOffset;
            return result;
        }

        @Override
        public String toString() {
            return "DataUniqueKey{" +
                    "channelId=" + channelId +
                    ", timestamp=" + timestamp +
                    ", nanoOffset=" + nanoOffset +
                    '}';
        }
    }
}
