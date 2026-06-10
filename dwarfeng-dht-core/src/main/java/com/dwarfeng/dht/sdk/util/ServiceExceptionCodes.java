package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.subgrade.stack.exception.ServiceException;

/**
 * 服务异常代码。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class ServiceExceptionCodes {

    private static int EXCEPTION_CODE_OFFSET = 40000;

    // region DHT 编解码异常

    public static final ServiceException.Code DHT_FAILED =
            new ServiceException.Code(offset(0), "dht failed");
    public static final ServiceException.Code DHT_ENCODE_FAILED =
            new ServiceException.Code(offset(1), "dht encode failed");
    public static final ServiceException.Code DHT_DECODE_FAILED =
            new ServiceException.Code(offset(2), "dht decode failed");
    public static final ServiceException.Code DHT_CONFIG_FAILED =
            new ServiceException.Code(offset(3), "dht config failed");
    public static final ServiceException.Code CHANNEL_CODEC_NOT_FOUND =
            new ServiceException.Code(offset(4), "channel codec not found");

    // endregion

    // region DHT 数据异常

    public static final ServiceException.Code DHT_DATA_FAILED =
            new ServiceException.Code(offset(10), "dht data failed");
    public static final ServiceException.Code DUPLICATE_DATA =
            new ServiceException.Code(offset(11), "duplicate data");
    public static final ServiceException.Code ILLEGAL_DATA_FIELD =
            new ServiceException.Code(offset(12), "illegal data field");

    // endregion

    // region DHT 协议异常

    public static final ServiceException.Code DHT_PROTOCOL_FAILED =
            new ServiceException.Code(offset(20), "dht protocol failed");
    public static final ServiceException.Code ILLEGAL_PROTOCOL_FIELD =
            new ServiceException.Code(offset(21), "illegal protocol field");
    public static final ServiceException.Code INCOMPLETE_FRAME =
            new ServiceException.Code(offset(22), "incomplete frame");

    // endregion

    // region 值编解码器异常

    public static final ServiceException.Code VALUE_CODEC_FAILED =
            new ServiceException.Code(offset(30), "value codec failed");
    public static final ServiceException.Code VALUE_CODEC_ENCODE_FAILED =
            new ServiceException.Code(offset(31), "value codec encode failed");
    public static final ServiceException.Code VALUE_CODEC_DECODE_FAILED =
            new ServiceException.Code(offset(32), "value codec decode failed");

    // endregion

    // region DHT QoS 异常

    public static final ServiceException.Code DHT_QOS_FAILED =
            new ServiceException.Code(offset(40), "dht qos failed");
    public static final ServiceException.Code AMBIGUOUS_DHT_HANDLER =
            new ServiceException.Code(offset(41), "ambiguous dht handler");
    public static final ServiceException.Code NO_DHT_HANDLER_PRESENT =
            new ServiceException.Code(offset(42), "no dht handler present");
    public static final ServiceException.Code DHT_QOS_HANDLER_NOT_FOUND =
            new ServiceException.Code(offset(43), "dht qos handler not found");

    // endregion

    private static int offset(int i) {
        return EXCEPTION_CODE_OFFSET + i;
    }

    /**
     * 获取异常代号的偏移量。
     *
     * @return 异常代号的偏移量。
     */
    public static int getExceptionCodeOffset() {
        return EXCEPTION_CODE_OFFSET;
    }

    /**
     * 设置异常代号的偏移量。
     *
     * @param exceptionCodeOffset 指定的异常代号的偏移量。
     */
    public static void setExceptionCodeOffset(int exceptionCodeOffset) {
        EXCEPTION_CODE_OFFSET = exceptionCodeOffset;

        DHT_FAILED.setCode(offset(0));
        DHT_ENCODE_FAILED.setCode(offset(1));
        DHT_DECODE_FAILED.setCode(offset(2));
        DHT_CONFIG_FAILED.setCode(offset(3));
        CHANNEL_CODEC_NOT_FOUND.setCode(offset(4));
        DHT_DATA_FAILED.setCode(offset(10));
        DUPLICATE_DATA.setCode(offset(11));
        ILLEGAL_DATA_FIELD.setCode(offset(12));
        DHT_PROTOCOL_FAILED.setCode(offset(20));
        ILLEGAL_PROTOCOL_FIELD.setCode(offset(21));
        INCOMPLETE_FRAME.setCode(offset(22));
        VALUE_CODEC_FAILED.setCode(offset(30));
        VALUE_CODEC_ENCODE_FAILED.setCode(offset(31));
        VALUE_CODEC_DECODE_FAILED.setCode(offset(32));
        DHT_QOS_FAILED.setCode(offset(40));
        AMBIGUOUS_DHT_HANDLER.setCode(offset(41));
        NO_DHT_HANDLER_PRESENT.setCode(offset(42));
        DHT_QOS_HANDLER_NOT_FOUND.setCode(offset(43));
    }

    private ServiceExceptionCodes() {
        throw new IllegalStateException("禁止实例化");
    }
}
