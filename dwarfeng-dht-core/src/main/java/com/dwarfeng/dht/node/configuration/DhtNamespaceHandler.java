package com.dwarfeng.dht.node.configuration;

import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

/**
 * DHT 命名空间处理器。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtNamespaceHandler extends NamespaceHandlerSupport {

    @Override
    public void init() {
        registerBeanDefinitionParser("config", new DhtConfigDefinitionParser());
        registerBeanDefinitionParser("handler", new DhtHandlerDefinitionParser());
        registerBeanDefinitionParser("qos", new DhtQosDefinitionParser());
    }
}
