package com.dwarfeng.dht.node.configuration;

import com.dwarfeng.dht.sdk.util.BeanDefinitionParserUtil;
import com.dwarfeng.dht.stack.struct.DhtConfig;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanReference;
import org.springframework.beans.factory.config.RuntimeBeanReference;
import org.springframework.beans.factory.support.ManagedMap;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.beans.factory.xml.BeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.annotation.Nonnull;

/**
 * DHT Config 元素的 BeanDefinitionParser。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class DhtConfigDefinitionParser implements BeanDefinitionParser {

    private static final String DHT_NAMESPACE_URL = "http://dwarfeng.com/schema/dwarfeng-dht";

    @Override
    public BeanDefinition parse(Element element, @Nonnull ParserContext parserContext) {
        String configName = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, element.getAttribute("config-name")
        );

        BeanDefinitionParserUtil.makeSureBeanNameNotDuplicated(parserContext, configName);

        ManagedMap<Integer, BeanReference> valueCodecMap = new ManagedMap<>();
        NodeList channelValueCodecs = element.getElementsByTagNameNS(DHT_NAMESPACE_URL, "channel-value-codec");
        for (int i = 0; i < channelValueCodecs.getLength(); i++) {
            Element channelValueCodecElement = (Element) channelValueCodecs.item(i);
            String channelIdStr = (String) BeanDefinitionParserUtil.mayResolveSpel(
                    parserContext, channelValueCodecElement.getAttribute("channel-id")
            );
            Integer channelId = Integer.valueOf(channelIdStr.trim());
            valueCodecMap.put(channelId, parseChannelValueCodec(
                    parserContext, configName, channelId, channelValueCodecElement
            ));
        }

        RootBeanDefinition dhtConfigBuilderBeanDefinition = new RootBeanDefinition(DhtConfig.Builder.class);
        dhtConfigBuilderBeanDefinition.getPropertyValues().add("valueCodecMap", valueCodecMap);
        dhtConfigBuilderBeanDefinition.setScope(BeanDefinition.SCOPE_SINGLETON);
        dhtConfigBuilderBeanDefinition.setLazyInit(false);
        String dhtConfigBuilderBeanName = BeanDefinitionParserUtil.parseAvailableBeanName(
                parserContext, configName + "ConfigBuilder"
        );
        parserContext.getRegistry().registerBeanDefinition(
                dhtConfigBuilderBeanName, dhtConfigBuilderBeanDefinition
        );

        RootBeanDefinition dhtConfigBeanDefinition = new RootBeanDefinition(DhtConfig.class);
        dhtConfigBeanDefinition.setFactoryBeanName(dhtConfigBuilderBeanName);
        dhtConfigBeanDefinition.setFactoryMethodName("build");
        dhtConfigBeanDefinition.setScope(BeanDefinition.SCOPE_SINGLETON);
        dhtConfigBeanDefinition.setLazyInit(false);
        parserContext.getRegistry().registerBeanDefinition(configName, dhtConfigBeanDefinition);

        return null;
    }

    private BeanReference parseChannelValueCodec(
            ParserContext parserContext, String configName, Integer channelId, Element channelValueCodecElement
    ) {
        String valueCodecClass = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, channelValueCodecElement.getAttribute("value-codec-class")
        );
        String valueCodecRef = (String) BeanDefinitionParserUtil.mayResolveSpel(
                parserContext, channelValueCodecElement.getAttribute("value-codec-ref")
        );

        // 如果 valueCodecRef 不为空 - 最常见的情况。
        if (StringUtils.isNotEmpty(valueCodecRef)) {
            return new RuntimeBeanReference(valueCodecRef);
        }
        // 如果 valueCodecClass 不为空。
        else if (StringUtils.isNotEmpty(valueCodecClass)) {
            String valueCodecBeanName = BeanDefinitionParserUtil.parseAvailableBeanName(
                    parserContext, configName + "Channel" + channelId + "ValueCodec"
            );
            RootBeanDefinition valueCodecBeanDefinition = new RootBeanDefinition(valueCodecClass);
            valueCodecBeanDefinition.setScope(BeanDefinition.SCOPE_SINGLETON);
            valueCodecBeanDefinition.setLazyInit(false);
            parserContext.getRegistry().registerBeanDefinition(valueCodecBeanName, valueCodecBeanDefinition);
            return new RuntimeBeanReference(valueCodecBeanName);
        }
        // 剩余异常情况。
        else {
            throw new IllegalStateException("At least one of value-codec-class or value-codec-ref must be specified");
        }
    }
}
