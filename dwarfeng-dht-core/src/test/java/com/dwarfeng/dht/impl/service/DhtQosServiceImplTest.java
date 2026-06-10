package com.dwarfeng.dht.impl.service;

import com.dwarfeng.dht.impl.handler.DhtQosHandlerImpl;
import com.dwarfeng.dht.sdk.util.ServiceExceptionCodes;
import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.service.DhtQosService;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.stack.exception.ServiceException;
import com.dwarfeng.subgrade.stack.exception.ServiceExceptionMapper;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.*;

/**
 * DHT QoS 服务实现测试。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring/application-context*.xml")
public class DhtQosServiceImplTest {

    @SuppressWarnings({"SpringJavaInjectionPointsAutowiringInspection", "RedundantSuppression"})
    @Autowired
    private DhtQosService dhtQosService;

    @SuppressWarnings({"SpringJavaInjectionPointsAutowiringInspection", "RedundantSuppression"})
    @Autowired
    private DhtHandler dhtHandler;

    @SuppressWarnings({"SpringJavaInjectionPointsAutowiringInspection", "RedundantSuppression"})
    @Autowired
    private ServiceExceptionMapper sem;

    @Test
    public void testListHandlerNames() throws ServiceException {
        List<String> names = dhtQosService.listHandlerNames();
        Assert.assertEquals(1, names.size());
        Assert.assertEquals("dhtHandler", names.get(0));
    }

    @Test
    public void testQosServiceNullHandlerNameRoundTrip() throws ServiceException {
        List<Data> datas = Collections.singletonList(
                new GeneralData(0, new Date(1700000000000L), 10, 100)
        );
        byte[][] encoded = dhtQosService.encode(null, datas);
        List<Data> decoded = dhtQosService.decode(null, encoded);
        Assert.assertEquals(1, decoded.size());
        Assert.assertEquals(100, decoded.get(0).getValue());
    }

    @Test
    public void testNoHandlerPresentMapsToServiceException() {
        DhtQosService emptyDhtQosService = new DhtQosServiceImpl(
                new DhtQosHandlerImpl(Collections.emptyMap()), sem
        );

        try {
            emptyDhtQosService.encode(null, new ArrayList<>());
            Assert.fail();
        } catch (ServiceException e) {
            Assert.assertEquals(ServiceExceptionCodes.NO_DHT_HANDLER_PRESENT, e.getCode());
        }
    }

    @Test
    public void testAmbiguousHandlerMapsToServiceException() {
        DhtQosService ambiguousDhtQosService = new DhtQosServiceImpl(
                new DhtQosHandlerImpl(makeAmbiguousDhtHandlerMap()), sem
        );

        try {
            ambiguousDhtQosService.encode(null, Collections.singletonList(
                    new GeneralData(0, new Date(0L), 0, 1)
            ));
            Assert.fail();
        } catch (ServiceException e) {
            Assert.assertEquals(ServiceExceptionCodes.AMBIGUOUS_DHT_HANDLER, e.getCode());
        }
    }

    @Test
    public void testHandlerNotFoundMapsToServiceException() {
        try {
            dhtQosService.encode("missing", Collections.singletonList(
                    new GeneralData(0, new Date(0L), 0, 1)
            ));
            Assert.fail();
        } catch (ServiceException e) {
            Assert.assertEquals(ServiceExceptionCodes.DHT_QOS_HANDLER_NOT_FOUND, e.getCode());
        }
    }

    private Map<String, DhtHandler> makeAmbiguousDhtHandlerMap() {
        Map<String, DhtHandler> map = new HashMap<>();
        map.put("z", dhtHandler);
        map.put("a", dhtHandler);
        return map;
    }
}
