package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.DhtDecodeException;
import com.dwarfeng.dht.stack.exception.DhtEncodeException;
import com.dwarfeng.dht.stack.exception.IllegalDataFieldException;
import com.dwarfeng.subgrade.stack.exception.HandlerException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtExceptionHelperTest {

    @Test
    public void testParseEncodeHandlerException() {
        IllegalDataFieldException exception = new IllegalDataFieldException("test");
        HandlerException parsed = DhtExceptionHelper.parseEncode(exception);
        Assert.assertSame(exception, parsed);
    }

    @Test
    public void testParseEncodePlainException() {
        RuntimeException cause = new RuntimeException("test");
        HandlerException parsed = DhtExceptionHelper.parseEncode(cause);
        Assert.assertTrue(parsed instanceof DhtEncodeException);
        Assert.assertSame(cause, parsed.getCause());
    }

    @Test
    public void testParseDecodePlainException() {
        RuntimeException cause = new RuntimeException("test");
        HandlerException parsed = DhtExceptionHelper.parseDecode(cause);
        Assert.assertTrue(parsed instanceof DhtDecodeException);
        Assert.assertSame(cause, parsed.getCause());
    }
}
