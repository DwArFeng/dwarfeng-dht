package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.ValueCodecDecodeException;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;
import com.dwarfeng.subgrade.stack.exception.HandlerException;

import javax.annotation.Nonnull;

/**
 * 值编解码器异常帮助类。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class ValueCodecExceptionHelper {

    /**
     * 将指定的异常转化为值编解码器编码异常。
     *
     * @param e      指定的异常。
     * @param target 编码目标对象。
     * @return 解析后得到的处理器异常。
     */
    @Nonnull
    public static HandlerException parseEncode(@Nonnull Exception e, Object target) {
        if (e instanceof HandlerException) {
            return (HandlerException) e;
        }
        return new ValueCodecEncodeException(e, target);
    }

    /**
     * 将指定的异常转化为值编解码器解码异常。
     *
     * @param e     指定的异常。
     * @param bytes 解码 payload。
     * @return 解析后得到的处理器异常。
     */
    @Nonnull
    public static HandlerException parseDecode(@Nonnull Exception e, byte[] bytes) {
        if (e instanceof HandlerException) {
            return (HandlerException) e;
        }
        return new ValueCodecDecodeException(e, bytes);
    }

    private ValueCodecExceptionHelper() {
        throw new IllegalStateException("禁止实例化");
    }
}
