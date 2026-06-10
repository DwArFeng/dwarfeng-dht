package com.dwarfeng.dht.node.configuration;

import com.dwarfeng.dht.impl.handler.DhtQosHandlerImpl;
import com.dwarfeng.dht.impl.service.DhtQosServiceImpl;
import com.dwarfeng.dht.sdk.util.BeanDefinitionParserUtil;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConstructorArgumentValues;
import org.springframework.beans.factory.config.RuntimeBeanReference;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.BeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Element;

import javax.annotation.Nonnull;

/**
 * DHT Qos 元素的 BeanDefinitionParser。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtQosDefinitionParser implements BeanDefinitionParser {

    @Override
    public BeanDefinition parse(Element element, @Nonnull ParserContext parserContext) {
        String qosHandlerName = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("qos-handler-name")
        );
        String qosServiceName = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("qos-service-name")
        );
        String semRef = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("sem-ref")
        );

        BeanDefinitionParserUtil.makeSureBeanNameNotDuplicated(parserContext, qosHandlerName);
        BeanDefinitionParserUtil.makeSureBeanNameNotDuplicated(parserContext, qosServiceName);

        BeanDefinitionBuilder dhtQosHandlerBuilder = BeanDefinitionBuilder.rootBeanDefinition(DhtQosHandlerImpl.class);
        dhtQosHandlerBuilder.getRawBeanDefinition().setAutowireMode(AbstractBeanDefinition.AUTOWIRE_CONSTRUCTOR);
        dhtQosHandlerBuilder.setScope(BeanDefinition.SCOPE_SINGLETON);
        dhtQosHandlerBuilder.setLazyInit(false);
        parserContext.getRegistry().registerBeanDefinition(qosHandlerName, dhtQosHandlerBuilder.getBeanDefinition());

        BeanDefinitionBuilder dhtQosServiceBuilder = BeanDefinitionBuilder.rootBeanDefinition(DhtQosServiceImpl.class);
        dhtQosServiceBuilder.getRawBeanDefinition().setAutowireMode(AbstractBeanDefinition.AUTOWIRE_CONSTRUCTOR);
        ConstructorArgumentValues dhtQosServiceConstructorArgumentValues = new ConstructorArgumentValues();
        dhtQosServiceConstructorArgumentValues.addIndexedArgumentValue(0, new RuntimeBeanReference(qosHandlerName));
        dhtQosServiceConstructorArgumentValues.addIndexedArgumentValue(1, new RuntimeBeanReference(semRef));
        dhtQosServiceBuilder.getRawBeanDefinition().setConstructorArgumentValues(
                dhtQosServiceConstructorArgumentValues
        );
        dhtQosServiceBuilder.setScope(BeanDefinition.SCOPE_SINGLETON);
        dhtQosServiceBuilder.setLazyInit(false);
        parserContext.getRegistry().registerBeanDefinition(qosServiceName, dhtQosServiceBuilder.getBeanDefinition());

        return null;
    }
}
