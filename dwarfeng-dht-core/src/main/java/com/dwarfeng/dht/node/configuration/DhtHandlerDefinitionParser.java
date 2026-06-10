package com.dwarfeng.dht.node.configuration;

import com.dwarfeng.dht.impl.handler.DhtHandlerImpl;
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
 * DHT Handler 元素的 BeanDefinitionParser。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtHandlerDefinitionParser implements BeanDefinitionParser {

    @Override
    public BeanDefinition parse(Element element, @Nonnull ParserContext parserContext) {
        String handlerName = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("handler-name")
        );
        String configRef = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("config-ref")
        );

        BeanDefinitionParserUtil.makeSureBeanNameNotDuplicated(parserContext, handlerName);

        BeanDefinitionBuilder dhtHandlerBuilder = BeanDefinitionBuilder.rootBeanDefinition(
                DhtHandlerImpl.class
        );
        dhtHandlerBuilder.getRawBeanDefinition().setAutowireMode(AbstractBeanDefinition.AUTOWIRE_CONSTRUCTOR);
        ConstructorArgumentValues dhtHandlerConstructorArgumentValues = new ConstructorArgumentValues();
        dhtHandlerConstructorArgumentValues.addIndexedArgumentValue(
                0, new RuntimeBeanReference(configRef)
        );
        dhtHandlerBuilder.getRawBeanDefinition().setConstructorArgumentValues(
                dhtHandlerConstructorArgumentValues
        );
        dhtHandlerBuilder.setScope(BeanDefinition.SCOPE_SINGLETON);
        dhtHandlerBuilder.setLazyInit(false);
        parserContext.getRegistry().registerBeanDefinition(handlerName, dhtHandlerBuilder.getBeanDefinition());

        return null;
    }
}
