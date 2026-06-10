package com.dwarfeng.dht.impl.handler.vc;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class ByteValueCodecTest {

    @Autowired
    private ByteValueCodec byteValueCodec;

    @Test
    public void testRoundTrip() throws Exception {
        Assert.assertEquals((byte) 12, byteValueCodec.decode(byteValueCodec.encode((byte) 12)));
    }
}
