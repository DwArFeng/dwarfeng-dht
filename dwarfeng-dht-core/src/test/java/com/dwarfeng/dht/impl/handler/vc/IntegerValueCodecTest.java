package com.dwarfeng.dht.impl.handler.vc;

import com.dwarfeng.dht.stack.exception.ValueCodecDecodeException;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class IntegerValueCodecTest {

    @Autowired
    private IntegerValueCodec integerValueCodec;

    @Test
    public void testRoundTrip() throws Exception {
        Assert.assertEquals(987654, integerValueCodec.decode(integerValueCodec.encode(987654)));
    }

    @Test(expected = ValueCodecEncodeException.class)
    public void testEncodeWrongType() throws Exception {
        integerValueCodec.encode("not-int");
    }

    @Test
    public void testDecodeWrongPayload() {
        try {
            integerValueCodec.decode(new byte[]{1});
            Assert.fail("应当抛出 ValueCodecDecodeException");
        } catch (Exception e) {
            Assert.assertTrue(e instanceof ValueCodecDecodeException);
        }
    }
}
