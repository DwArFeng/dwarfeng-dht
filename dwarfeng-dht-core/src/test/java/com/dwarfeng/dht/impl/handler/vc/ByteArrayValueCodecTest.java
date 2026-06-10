package com.dwarfeng.dht.impl.handler.vc;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class ByteArrayValueCodecTest {

    @Autowired
    private ByteArrayValueCodec byteArrayValueCodec;

    @Test
    public void testRoundTrip() throws Exception {
        byte[] source = new byte[]{1, 2, 3};
        byte[] decoded = (byte[]) byteArrayValueCodec.decode(byteArrayValueCodec.encode(source));
        Assert.assertArrayEquals(source, decoded);
    }
}
