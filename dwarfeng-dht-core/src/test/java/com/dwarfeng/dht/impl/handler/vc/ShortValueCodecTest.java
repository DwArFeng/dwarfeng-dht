package com.dwarfeng.dht.impl.handler.vc;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class ShortValueCodecTest {

    @Autowired
    private ShortValueCodec shortValueCodec;

    @Test
    public void testRoundTrip() throws Exception {
        Assert.assertEquals((short) 1234, shortValueCodec.decode(shortValueCodec.encode((short) 1234)));
    }
}
