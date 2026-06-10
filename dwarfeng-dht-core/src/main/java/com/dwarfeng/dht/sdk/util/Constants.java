package com.dwarfeng.dht.sdk.util;

/**
 * 常量类。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class Constants {

    // region XSD 配置

    /**
     * XSD 默认的 DHT 配置 Bean 名称。
     */
    public static final String XSD_DEFAULT_DHT_CONFIG_NAME = "dhtConfig";

    /**
     * XSD 默认的 DHT 处理器 Bean 名称。
     */
    public static final String XSD_DEFAULT_DHT_HANDLER_NAME = "dhtHandler";

    /**
     * XSD 默认的 DHT QoS 处理器 Bean 名称。
     */
    public static final String XSD_DEFAULT_DHT_QOS_HANDLER_NAME = "dhtQosHandler";

    /**
     * XSD 默认的 DHT QoS 服务 Bean 名称。
     */
    public static final String XSD_DEFAULT_DHT_QOS_SERVICE_NAME = "dhtQosService";

    /**
     * XSD 默认的服务异常映射器 Bean 名称。
     */
    public static final String XSD_DEFAULT_SERVICE_EXCEPTION_MAPPER_NAME = "mapServiceExceptionMapper";

    // endregion

    private Constants() {
        throw new IllegalStateException("禁止外部实例化");
    }
}
