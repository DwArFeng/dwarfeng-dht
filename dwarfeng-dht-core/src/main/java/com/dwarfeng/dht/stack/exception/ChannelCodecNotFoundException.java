package com.dwarfeng.dht.stack.exception;

/**
 * 通道值编解码器未找到异常。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class ChannelCodecNotFoundException extends DhtException {

    private static final long serialVersionUID = -5033897318374039972L;
    
    private final int channelId;

    public ChannelCodecNotFoundException(int channelId) {
        this.channelId = channelId;
    }

    public int getChannelId() {
        return channelId;
    }

    @Override
    public String getMessage() {
        return "未找到通道 " + channelId + " 的值编解码器";
    }
}
