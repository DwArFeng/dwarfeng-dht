package com.dwarfeng.dht.impl.handler;

import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.exception.AmbiguousDhtHandlerException;
import com.dwarfeng.dht.stack.exception.DhtHandlerNotFoundException;
import com.dwarfeng.dht.stack.exception.NoDhtHandlerPresentException;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.handler.DhtQosHandler;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.stack.exception.HandlerException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.*;

/**
 * DHT QoS 处理器实现测试。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtQosHandlerImplTest {

    @SuppressWarnings({"SpringJavaInjectionPointsAutowiringInspection", "RedundantSuppression"})
    @Autowired
    private DhtQosHandler dhtQosHandler;

    @SuppressWarnings({"SpringJavaInjectionPointsAutowiringInspection", "RedundantSuppression"})
    @Autowired
    private DhtHandler dhtHandler;

    @Test
    public void testEmptyMapListHandlerNames() throws HandlerException {
        DhtQosHandler emptyDhtQosHandler = new DhtQosHandlerImpl(Collections.emptyMap());

        List<String> names = emptyDhtQosHandler.listHandlerNames();
        Assert.assertTrue(names.isEmpty());
    }

    @Test
    public void testEmptyMapThrowsNoHandlerPresent() throws HandlerException {
        DhtQosHandler emptyDhtQosHandler = new DhtQosHandlerImpl(Collections.emptyMap());

        try {
            emptyDhtQosHandler.encode(null, new ArrayList<>());
            Assert.fail();
        } catch (NoDhtHandlerPresentException ignored) {
        }
    }

    @Test
    public void testNullHandlerNameWithSingleHandler() throws HandlerException {
        Date date = new Date(1700000000000L);
        List<Data> datas = Collections.singletonList(new GeneralData(0, date, 10, 42));

        byte[][] encoded = dhtQosHandler.encode(null, datas);
        List<Data> decoded = dhtQosHandler.decode(null, encoded);

        Assert.assertEquals(1, decoded.size());
        Assert.assertEquals(42, decoded.get(0).getValue());
    }

    @Test(expected = AmbiguousDhtHandlerException.class)
    public void testNullHandlerNameWithMultipleHandlers() throws HandlerException {
        DhtQosHandler ambiguousDhtQosHandler = new DhtQosHandlerImpl(makeAmbiguousDhtHandlerMap());

        ambiguousDhtQosHandler.encode(null, Collections.singletonList(
                new GeneralData(0, new Date(0L), 0, 1)
        ));
    }

    @Test(expected = DhtHandlerNotFoundException.class)
    public void testHandlerNotFound() throws HandlerException {
        dhtQosHandler.encode("missing", Collections.singletonList(
                new GeneralData(0, new Date(0L), 0, 1)
        ));
    }

    @Test
    public void testListHandlerNamesSortedAndUnmodifiable() throws HandlerException {
        DhtQosHandler ambiguousDhtQosHandler = new DhtQosHandlerImpl(makeAmbiguousDhtHandlerMap());

        List<String> names = ambiguousDhtQosHandler.listHandlerNames();
        Assert.assertEquals(2, names.size());
        Assert.assertEquals("a", names.get(0));
        Assert.assertEquals("z", names.get(1));
        try {
            names.add("x");
            Assert.fail();
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testNamedHandlerDelegation() throws HandlerException {
        Date date = new Date(1700000000000L);
        List<Data> datas = Collections.singletonList(new GeneralData(1, date, 0, "payload"));

        byte[][] encoded = dhtQosHandler.encode("dhtHandler", datas);
        List<Data> decoded = dhtQosHandler.decode("dhtHandler", encoded);

        Assert.assertEquals("payload", decoded.get(0).getValue());
    }

    private Map<String, DhtHandler> makeAmbiguousDhtHandlerMap() {
        Map<String, DhtHandler> map = new HashMap<>();
        map.put("z", dhtHandler);
        map.put("a", dhtHandler);
        return map;
    }
}
