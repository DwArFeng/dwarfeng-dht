package com.dwarfeng.dht.impl.handler;

import com.dwarfeng.dht.impl.handler.vc.ByteArrayValueCodec;
import com.dwarfeng.dht.impl.handler.vc.IntegerValueCodec;
import com.dwarfeng.dht.impl.handler.vc.StringValueCodec;
import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.exception.*;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.handler.ValueCodec;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.dht.stack.struct.DhtConfig;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtHandlerImplImplTest {

    @Autowired
    private DhtHandler dhtHandler;

    @Test
    public void testEncodeSingleChannelSingleMillisecondMultipleData() throws Exception {
        Date date = new Date(1700000000000L);
        List<Data> datas = Arrays.asList(
                new GeneralData(0, date, 100, 1),
                new GeneralData(0, date, 200, 2)
        );
        byte[][] frames = dhtHandler.encode(datas);
        Assert.assertEquals(1, frames.length);
        List<Data> decoded = dhtHandler.decode(frames);
        Assert.assertEquals(2, decoded.size());
        Assert.assertEquals(100, decoded.get(0).getHappenedDateNanoOffset());
        Assert.assertEquals(200, decoded.get(1).getHappenedDateNanoOffset());
    }

    @Test
    public void testEncodeMultipleChannels() throws Exception {
        Date date = new Date(1700000000000L);
        List<Data> datas = Arrays.asList(
                new GeneralData(0, date, 0, 1),
                new GeneralData(1, date, 0, "abc")
        );
        byte[][] frames = dhtHandler.encode(datas);
        Assert.assertEquals(2, frames.length);
    }

    @Test
    public void testEncodeSameChannelDifferentMilliseconds() throws Exception {
        List<Data> datas = Arrays.asList(
                new GeneralData(0, new Date(1700000000000L), 0, 1),
                new GeneralData(0, new Date(1700000000001L), 0, 2)
        );
        byte[][] frames = dhtHandler.encode(datas);
        Assert.assertEquals(2, frames.length);
    }

    @Test
    public void testEncodeEmptyList() throws Exception {
        byte[][] frames = dhtHandler.encode(new ArrayList<>());
        Assert.assertEquals(0, frames.length);
    }

    @Test
    public void testRoundTripMultipleFrames() throws Exception {
        List<Data> datas = Arrays.asList(
                new GeneralData(0, new Date(1700000000000L), 10, 1),
                new GeneralData(1, new Date(1700000000000L), 20, "hello"),
                new GeneralData(0, new Date(1700000000001L), 30, 2)
        );
        List<Data> decoded = dhtHandler.decode(dhtHandler.encode(datas));
        Assert.assertEquals(3, decoded.size());
        Assert.assertEquals(1, decoded.get(0).getValue());
        Assert.assertEquals("hello", decoded.get(1).getValue());
        Assert.assertEquals(2, decoded.get(2).getValue());
    }

    // 本测试方法用于测试异常是否正确抛出，因此抑制相关警告。
    @SuppressWarnings("DataFlowIssue")
    @Test(expected = IllegalDataFieldException.class)
    public void testEncodeNullList() throws Exception {
        dhtHandler.encode(null);
    }

    @Test(expected = IllegalDataFieldException.class)
    public void testEncodeNullElement() throws Exception {
        List<Data> datas = new ArrayList<>();
        datas.add(null);
        dhtHandler.encode(datas);
    }

    @Test(expected = IllegalDataFieldException.class)
    public void testEncodeChannelIdOutOfRange() throws Exception {
        dhtHandler.encode(Collections.singletonList(
                new GeneralData(128, new Date(), 0, 1)
        ));
    }

    @Test(expected = IllegalDataFieldException.class)
    public void testEncodeHappenedDateNull() throws Exception {
        dhtHandler.encode(Collections.singletonList(
                new GeneralData(0, null, 0, 1)
        ));
    }

    @Test(expected = IllegalDataFieldException.class)
    public void testEncodeNanoOffsetOutOfRange() throws Exception {
        dhtHandler.encode(Collections.singletonList(
                new GeneralData(0, new Date(), 1_000_000, 1)
        ));
    }

    @Test(expected = DuplicateDataException.class)
    public void testEncodeDuplicateData() throws Exception {
        Date date = new Date(1700000000000L);
        dhtHandler.encode(Arrays.asList(
                new GeneralData(0, date, 100, 1),
                new GeneralData(0, date, 100, 2)
        ));
    }

    @Test(expected = ChannelCodecNotFoundException.class)
    public void testEncodeChannelCodecNotFound() throws Exception {
        dhtHandler.encode(Collections.singletonList(
                new GeneralData(99, new Date(), 0, 1)
        ));
    }

    @Test(expected = IllegalProtocolFieldException.class)
    public void testEncodePayloadTooLarge() throws Exception {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(0, new ByteArrayValueCodec());
        DhtHandlerImpl largePayloadHandler = new DhtHandlerImpl(
                new DhtConfig.Builder().setValueCodecMap(codecMap).build()
        );
        byte[] large = new byte[1024];
        largePayloadHandler.encode(Collections.singletonList(
                new GeneralData(0, new Date(), 0, large)
        ));
    }

    // 本测试方法用于测试异常是否正确抛出，因此抑制相关警告。
    @SuppressWarnings("DataFlowIssue")
    @Test(expected = IncompleteFrameException.class)
    public void testDecodeNullArray() throws Exception {
        dhtHandler.decode(null);
    }

    @Test(expected = IncompleteFrameException.class)
    public void testDecodeNullElement() throws Exception {
        dhtHandler.decode(new byte[][]{null});
    }

    @Test(expected = IncompleteFrameException.class)
    public void testDecodeIncompleteFrame() throws Exception {
        dhtHandler.decode(new byte[][]{new byte[]{1, 2, 3}});
    }

    @Test(expected = IllegalProtocolFieldException.class)
    public void testDecodeReservedHeaderBits() throws Exception {
        Date date = new Date(1700000000000L);
        byte[][] frames = dhtHandler.encode(Collections.singletonList(
                new GeneralData(0, date, 0, 1)
        ));
        frames[0][0] = (byte) (frames[0][0] | 0x10);
        dhtHandler.decode(frames);
    }

    @Test(expected = ChannelCodecNotFoundException.class)
    public void testDecodeChannelCodecNotFound() throws Exception {
        Map<Integer, ValueCodec> codecMap = new HashMap<>();
        codecMap.put(0, new IntegerValueCodec());
        DhtHandlerImpl intHandler = new DhtHandlerImpl(
                new DhtConfig.Builder().setValueCodecMap(codecMap).build()
        );
        Map<Integer, ValueCodec> stringMap = new HashMap<>();
        stringMap.put(1, new StringValueCodec());
        DhtHandlerImpl stringHandler = new DhtHandlerImpl(
                new DhtConfig.Builder().setValueCodecMap(stringMap).build()
        );
        byte[][] frames = intHandler.encode(Collections.singletonList(
                new GeneralData(0, new Date(), 0, 1)
        ));
        stringHandler.decode(frames);
    }

    // 本测试方法用于测试异常是否正确抛出，因此抑制相关警告。
    @SuppressWarnings("DataFlowIssue")
    @Test(expected = IllegalDataFieldException.class)
    public void testHandlerExceptionIsHandlerException() throws Exception {
        dhtHandler.encode(null);
    }
}
