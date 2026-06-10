package com.dwarfeng.dht.stack.exception;

/**
 * 重复数据异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DuplicateDataException extends DhtDataException {

    private static final long serialVersionUID = -7917992416842926215L;
    
    private final int channelId;
    private final long timestamp;
    private final int nanoOffset;

    public DuplicateDataException(int channelId, long timestamp, int nanoOffset) {
        this.channelId = channelId;
        this.timestamp = timestamp;
        this.nanoOffset = nanoOffset;
    }

    public int getChannelId() {
        return channelId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getNanoOffset() {
        return nanoOffset;
    }

    @Override
    public String getMessage() {
        return "重复数据: channelId=" + channelId + ", timestamp=" + timestamp + ", nanoOffset=" + nanoOffset;
    }
}
