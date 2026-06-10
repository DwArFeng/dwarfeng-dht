package com.dwarfeng.dht.stack.struct;

import com.dwarfeng.dht.impl.handler.vc.IntegerValueCodec;
import com.dwarfeng.dht.stack.handler.ValueCodec;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtConfigTest {

    @Test
    public void testPublicConstructorValid() {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(0, new IntegerValueCodec());
        new DhtConfig(codecMap);
    }

    @Test(expected = NullPointerException.class)
    public void testPublicConstructorMapNull() {
        new DhtConfig(null);
    }

    @Test(expected = NullPointerException.class)
    public void testPublicConstructorMapEmpty() {
        new DhtConfig(Collections.emptyMap());
    }

    @Test(expected = NullPointerException.class)
    public void testPublicConstructorKeyNull() {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(null, new IntegerValueCodec());
        new DhtConfig(codecMap);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPublicConstructorChannelIdOutOfRange() {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(128, new IntegerValueCodec());
        new DhtConfig(codecMap);
    }

    @Test(expected = NullPointerException.class)
    public void testPublicConstructorCodecNull() {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(0, null);
        new DhtConfig(codecMap);
    }

    @Test
    public void testBuilderValid() {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(127, new IntegerValueCodec());
        DhtConfig config = new DhtConfig.Builder().setValueCodecMap(codecMap).build();
        Assert.assertEquals(1, config.getValueCodecMap().size());
        Assert.assertTrue(config.getValueCodecMap().containsKey(127));
    }

    @SuppressWarnings("WriteOnlyObject")
    @Test
    public void testBuilderSetNullDoesNotThrowImmediately() {
        new DhtConfig.Builder().setValueCodecMap(null);
    }

    @Test(expected = NullPointerException.class)
    public void testBuilderBuildMapNull() {
        new DhtConfig.Builder().setValueCodecMap(null).build();
    }
}
