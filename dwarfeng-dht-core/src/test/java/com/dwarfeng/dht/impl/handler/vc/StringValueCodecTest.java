package com.dwarfeng.dht.impl.handler.vc;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class StringValueCodecTest {

    @Autowired
    private StringValueCodec stringValueCodec;

    @Test
    public void testUtf8RoundTrip() throws Exception {
        Assert.assertEquals("中文测试", stringValueCodec.decode(stringValueCodec.encode("中文测试")));
    }
}
