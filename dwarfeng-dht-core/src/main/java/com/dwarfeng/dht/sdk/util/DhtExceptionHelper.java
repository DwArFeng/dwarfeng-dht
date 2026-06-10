package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.DhtDecodeException;
import com.dwarfeng.dht.stack.exception.DhtEncodeException;
import com.dwarfeng.subgrade.stack.exception.HandlerException;

import javax.annotation.Nonnull;

/**
 * DHT 异常帮助类。
 *
 * <p>
 * 负责将 Handler 内部异常转换为 <code>HandlerException</code>，并区分编码入口与解码入口兜底。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtExceptionHelper {

    /**
     * 将指定的异常转化为编码入口处理器异常。
     *
     * @param e 指定的异常。
     * @return 解析后得到的处理器异常。
     */
    @Nonnull
    public static HandlerException parseEncode(@Nonnull Exception e) {
        if (e instanceof HandlerException) {
            return (HandlerException) e;
        }
        return new DhtEncodeException(e);
    }

    /**
     * 将指定的异常转化为解码入口处理器异常。
     *
     * @param e 指定的异常。
     * @return 解析后得到的处理器异常。
     */
    @Nonnull
    public static HandlerException parseDecode(@Nonnull Exception e) {
        if (e instanceof HandlerException) {
            return (HandlerException) e;
        }
        return new DhtDecodeException(e);
    }

    private DhtExceptionHelper() {
        throw new IllegalStateException("禁止实例化");
    }
}
