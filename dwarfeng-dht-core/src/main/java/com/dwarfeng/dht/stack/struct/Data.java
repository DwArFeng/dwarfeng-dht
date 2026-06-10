package com.dwarfeng.dht.stack.struct;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Date;

/**
 * 数据。
 *
 * <p>
 * 数据是 dwarfeng-dht 的核心概念。每条数据包含通道 ID、发生时间、毫秒内纳秒偏移和业务值。
 *
 * <p>
 * 通道 ID 用于标识数据来源通道，发生时间用于生成 DHT 帧头毫秒时间戳，
 * 毫秒内纳秒偏移用于生成子包纳秒偏移字段，业务值由通道绑定的 <code>ValueCodec</code> 负责转换。
 *
 * <p>
 * 该接口的实现类应保证所有方法能够迅速返回，不得阻塞。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public interface Data {

    /**
     * 获取通道 ID。
     *
     * @return 通道 ID，范围 <code>0 - 127</code>。
     */
    int getChannelId();

    /**
     * 获取数据的发生时间。
     *
     * @return 数据的发生时间，不能为 <code>null</code>。
     */
    @Nonnull
    Date getHappenedDate();

    /**
     * 获取数据发生时间在毫秒内的纳秒偏移。
     *
     * @return 纳秒偏移，范围 <code>0 - 999999</code>。
     */
    int getHappenedDateNanoOffset();

    /**
     * 获取数据的业务值。
     *
     * @return 数据的业务值。
     */
    @Nullable
    Object getValue();
}
