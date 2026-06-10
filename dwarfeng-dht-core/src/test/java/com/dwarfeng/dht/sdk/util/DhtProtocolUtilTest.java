package com.dwarfeng.dht.sdk.util;

import com.dwarfeng.dht.stack.exception.IllegalProtocolFieldException;
import com.dwarfeng.dht.stack.exception.IncompleteFrameException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Collections;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtProtocolUtilTest {

    @Test
    public void testEncodeDecodeRoundTrip() throws Exception {
        DhtProtocolUtil.SubPacketPayload subPacket = new DhtProtocolUtil.SubPacketPayload(123456, new byte[]{1, 2, 3});
        DhtProtocolUtil.ProtocolFramePayload frame = new DhtProtocolUtil.ProtocolFramePayload(
                127, 1700000000000L, Collections.singletonList(subPacket)
        );
        byte[] encoded = DhtProtocolUtil.encodeFrame(frame);
        DhtProtocolUtil.ProtocolFramePayload decoded = DhtProtocolUtil.decodeFrame(encoded);
        Assert.assertEquals(127, decoded.getChannelId());
        Assert.assertEquals(1700000000000L, decoded.getTimestamp());
        Assert.assertEquals(1, decoded.getSubPackets().size());
        Assert.assertEquals(123456, decoded.getSubPackets().get(0).getNanoOffset());
        Assert.assertArrayEquals(new byte[]{1, 2, 3}, decoded.getSubPackets().get(0).getData());
    }

    @Test
    public void testBoundaryValues() throws Exception {
        DhtProtocolUtil.SubPacketPayload subPacket = new DhtProtocolUtil.SubPacketPayload(
                0, new byte[DhtProtocolConstants.MAX_DATA_LENGTH]
        );
        DhtProtocolUtil.ProtocolFramePayload frame = new DhtProtocolUtil.ProtocolFramePayload(
                0, 0L, Collections.singletonList(subPacket)
        );
        byte[] encoded = DhtProtocolUtil.encodeFrame(frame);
        Assert.assertEquals(
                DhtProtocolConstants.PROTOCOL_FRAME_HEADER_SIZE + DhtProtocolConstants.SUB_PACKET_HEADER_SIZE
                        + DhtProtocolConstants.MAX_DATA_LENGTH,
                encoded.length
        );
        DhtProtocolUtil.decodeFrame(encoded);
    }

    @Test(expected = IncompleteFrameException.class)
    public void testDecodeHeaderTooShort() throws Exception {
        DhtProtocolUtil.decodeFrame(new byte[8]);
    }

    @Test(expected = IllegalProtocolFieldException.class)
    public void testEncodePayloadTooLarge() throws Exception {
        DhtProtocolUtil.SubPacketPayload subPacket = new DhtProtocolUtil.SubPacketPayload(
                0, new byte[DhtProtocolConstants.MAX_DATA_LENGTH + 1]
        );
        DhtProtocolUtil.ProtocolFramePayload frame = new DhtProtocolUtil.ProtocolFramePayload(
                0, 0L, Collections.singletonList(subPacket)
        );
        DhtProtocolUtil.encodeFrame(frame);
    }

    @Test(expected = IncompleteFrameException.class)
    public void testDecodeTrailingBytes() throws Exception {
        DhtProtocolUtil.SubPacketPayload subPacket = new DhtProtocolUtil.SubPacketPayload(0, new byte[0]);
        DhtProtocolUtil.ProtocolFramePayload frame = new DhtProtocolUtil.ProtocolFramePayload(
                0, 0L, Collections.singletonList(subPacket)
        );
        byte[] encoded = DhtProtocolUtil.encodeFrame(frame);
        byte[] withTrailing = new byte[encoded.length + 1];
        System.arraycopy(encoded, 0, withTrailing, 0, encoded.length);
        withTrailing[withTrailing.length - 1] = 1;
        DhtProtocolUtil.decodeFrame(withTrailing);
    }
}
