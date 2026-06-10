package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.ValueCodecDecodeException;
import com.dwarfeng.dht.stack.exception.ValueCodecEncodeException;
import com.dwarfeng.subgrade.stack.exception.HandlerException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class ValueCodecExceptionHelperTest {

    @Test
    public void testParseEncodeHandlerException() {
        ValueCodecEncodeException exception = new ValueCodecEncodeException(1);
        HandlerException parsed = ValueCodecExceptionHelper.parseEncode(exception, 1);
        Assert.assertSame(exception, parsed);
    }

    @Test
    public void testParseEncodePlainException() {
        RuntimeException cause = new RuntimeException("test");
        HandlerException parsed = ValueCodecExceptionHelper.parseEncode(cause, 1);
        Assert.assertTrue(parsed instanceof ValueCodecEncodeException);
        Assert.assertSame(cause, parsed.getCause());
    }

    @Test
    public void testParseDecodePlainException() {
        byte[] bytes = new byte[]{1};
        RuntimeException cause = new RuntimeException("test");
        HandlerException parsed = ValueCodecExceptionHelper.parseDecode(cause, bytes);
        Assert.assertTrue(parsed instanceof ValueCodecDecodeException);
        Assert.assertSame(cause, parsed.getCause());
    }
}
