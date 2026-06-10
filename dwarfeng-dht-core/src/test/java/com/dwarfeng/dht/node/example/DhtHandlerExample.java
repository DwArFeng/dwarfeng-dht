package com.dwarfeng.dht.node.example;

import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.handler.DhtHandler;
import com.dwarfeng.dht.stack.struct.Data;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.*;

/**
 * DHT 协议处理器的使用示例。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public final class DhtHandlerExample {

    private static final char[] HEX_CHAR_ARRAY = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    public static void main(String[] args) throws Exception {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
                "classpath:spring/application-context*.xml"
        );
        ctx.registerShutdownHook();
        ctx.start();

        DhtHandler dhtHandler = ctx.getBean("dhtHandler", DhtHandler.class);

        Scanner scanner = new Scanner(System.in);

        // 显示欢迎信息。
        System.out.println("开发者您好!");
        System.out.println("这是一个示例, 用于演示 dwarfeng-dht DHT 协议处理器的使用");
        System.out.println("该示例将会演示如何使用 DHT 协议处理器进行编码与解码");
        System.out.print("按回车键继续...");
        scanner.nextLine();

        // 构造示例数据：覆盖通道 0/1/2，并在同一毫秒内使用不同的纳秒偏移。
        Date exampleDate = new Date(724608000000L);
        List<Data> datas = new ArrayList<>();
        datas.add(new GeneralData(0, exampleDate, 100000, 12345));
        datas.add(new GeneralData(0, exampleDate, 200000, 67890));
        datas.add(new GeneralData(1, exampleDate, 300000, "hello-dht"));
        datas.add(new GeneralData(2, exampleDate, 400000, new byte[]{1, 2, 3, 4, 5}));

        // 1. 演示数据编码过程。
        System.out.println();
        System.out.println("1. 演示数据编码过程...");
        System.out.println("接下来程序将会生成几个业务数据对象，并将其编码成 DHT 二进制帧");
        System.out.println();
        for (Data data : datas) {
            System.out.println(formatData(data));
        }
        System.out.println();
        byte[][] frames = dhtHandler.encode(datas);
        System.out.println("编码结果共 " + frames.length + " 帧:");
        for (int i = 0; i < frames.length; i++) {
            System.out.println("帧 " + (i + 1) + ": " + byteArrayToHexString(frames[i]));
        }
        System.out.println();
        System.out.print("按回车键继续...");
        scanner.nextLine();

        // 2. 演示数据解码过程。
        System.out.println();
        System.out.println("2. 演示数据解码过程...");
        System.out.println("接下来程序将会把上一阶段生成的二进制帧解码成业务数据");
        System.out.println();
        List<Data> decodedDatas = dhtHandler.decode(frames);
        for (Data data : decodedDatas) {
            System.out.println(formatData(data));
        }
        System.out.println();
        System.out.print("按回车键继续...");
        scanner.nextLine();

        // 3. 演示空列表编码过程。
        System.out.println();
        System.out.println("3. 演示空列表编码过程...");
        System.out.println("空输入列表不会产生任何 DHT 二进制帧");
        System.out.println();
        byte[][] emptyFrames = dhtHandler.encode(Collections.emptyList());
        System.out.println("空列表编码结果帧数: " + emptyFrames.length);
        System.out.println();
        System.out.print("按回车键继续...");
        scanner.nextLine();

        // 4. 演示空数组解码过程。
        System.out.println();
        System.out.println("4. 演示空数组解码过程...");
        System.out.println("空输入数组不会产生任何数据");
        System.out.println();
        List<Data> emptyDatas = dhtHandler.decode(new byte[0][]);
        System.out.println("空数据编码结果帧数: " + emptyDatas.size());
        System.out.println();
        System.out.print("按回车键继续...");
        scanner.nextLine();

        // 感谢使用。
        System.out.println("示例演示完毕, 感谢您测试与使用!");

        ctx.stop();
        ctx.close();
        System.exit(0);
    }

    /**
     * 将数据对象格式化为可读文本。
     *
     * @param data 指定的数据对象。
     * @return 可读文本。
     */
    private static String formatData(Data data) {
        return "GeneralData{"
                + "channelId=" + data.getChannelId()
                + ", happenedDate=" + data.getHappenedDate()
                + ", happenedDateNanoOffset=" + data.getHappenedDateNanoOffset()
                + ", value=" + formatValue(data.getValue())
                + '}';
    }

    /**
     * 将业务值格式化为可读文本。
     *
     * @param value 指定的业务值。
     * @return 可读文本。
     */
    private static String formatValue(Object value) {
        if (value instanceof byte[]) {
            byte[] bytes = (byte[]) value;
            return "length=" + bytes.length + ", hex=" + byteArrayToHexString(bytes);
        }
        return String.valueOf(value);
    }

    /**
     * 将字节数组转换为 hex 字符串。
     *
     * <p>
     * hex 字符串格式如 <code>666c61670a</code>，使用小写字母且字节之间无分隔符。
     *
     * @param bytes 指定的字节数组。
     * @return hex 字符串。
     */
    private static String byteArrayToHexString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(HEX_CHAR_ARRAY[(b >> 4) & 0x0F]);
            builder.append(HEX_CHAR_ARRAY[b & 0x0F]);
        }
        return builder.toString();
    }
}
