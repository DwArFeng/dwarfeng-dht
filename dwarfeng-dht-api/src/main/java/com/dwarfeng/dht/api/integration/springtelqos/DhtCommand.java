package com.dwarfeng.dht.api.integration.springtelqos;

import com.alibaba.fastjson.JSON;
import com.dwarfeng.dht.stack.bean.dto.GeneralData;
import com.dwarfeng.dht.stack.service.DhtQosService;
import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.springtelqos.sdk.command.CliCommand;
import com.dwarfeng.springtelqos.sdk.configuration.TelqosCommand;
import com.dwarfeng.springtelqos.sdk.util.CliCommandUtil;
import com.dwarfeng.springtelqos.stack.command.CommandDescriptor;
import com.dwarfeng.springtelqos.stack.command.CommandExecutor;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Option;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DHT Telqos 指令。
 *
 * <p>
 * 该指令提供 DHT QoS 服务的命令行入口，覆盖处理器枚举、数据编码和 DHT 二进制帧数组解码能力。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
@TelqosCommand
public class DhtCommand extends CliCommand {

    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String IDENTITY = "dht";

    // region 指令选项

    private static final String COMMAND_OPTION_LIST_HANDLERS = "lh";
    private static final String COMMAND_OPTION_LIST_HANDLERS_LONG_OPT = "list-handlers";
    private static final String COMMAND_OPTION_ENCODE = "en";
    private static final String COMMAND_OPTION_ENCODE_LONG_OPT = "encode";
    private static final String COMMAND_OPTION_DECODE = "de";
    private static final String COMMAND_OPTION_DECODE_LONG_OPT = "decode";

    private static final String[] COMMAND_OPTION_ARRAY = new String[]{
            COMMAND_OPTION_LIST_HANDLERS,
            COMMAND_OPTION_ENCODE,
            COMMAND_OPTION_DECODE
    };

    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_HANDLER_NAME = "hn";
    private static final String COMMAND_SUB_OPTION_HANDLER_NAME_LONG_OPT = "handler-name";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_JSON_FILE = "jf";
    private static final String COMMAND_SUB_OPTION_JSON_FILE_LONG_OPT = "json-file";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_CHANNEL_ID = "ci";
    private static final String COMMAND_SUB_OPTION_CHANNEL_ID_LONG_OPT = "channel-id";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_VALUE = "v";
    private static final String COMMAND_SUB_OPTION_VALUE_LONG_OPT = "value";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_VALUE_CLASS = "vc";
    private static final String COMMAND_SUB_OPTION_VALUE_CLASS_LONG_OPT = "value-class";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_HAPPENED_DATE = "hd";
    private static final String COMMAND_SUB_OPTION_HAPPENED_DATE_LONG_OPT = "happened-date";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET = "hdno";
    private static final String COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET_LONG_OPT = "happened-date-nano-offset";
    @SuppressWarnings({"SpellCheckingInspection", "GrazieInspectionRunner", "RedundantSuppression"})
    private static final String COMMAND_SUB_OPTION_STRING = "s";
    private static final String COMMAND_SUB_OPTION_STRING_LONG_OPT = "string";

    // endregion

    private static final char[] HEX_CHAR_ARRAY = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    private final DhtQosService dhtQosService;

    public DhtCommand(DhtQosService dhtQosService) {
        super(IDENTITY);
        this.dhtQosService = dhtQosService;
    }

    @Override
    protected DescriptionProvider provideDescriptionProvider() {
        return context -> "DHT QoS 服务";
    }

    @Override
    protected CliSyntaxProvider provideCliSyntaxProvider() {
        return this::cliSyntaxProvider;
    }

    private String cliSyntaxProvider(CommandDescriptor.Context context) throws Exception {
        String identity = context.getRuntimeIdentity();
        String[] patterns = new String[]{
                identity + " " + CliCommandUtil.concatOptionPrefix(COMMAND_OPTION_LIST_HANDLERS),
                identity + " " + CliCommandUtil.concatOptionPrefix(COMMAND_OPTION_ENCODE) +
                        " [" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_HANDLER_NAME) + " handler-name] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_JSON_FILE) + " json-file] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_CHANNEL_ID) + " channel-id] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_VALUE) + " value] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_VALUE_CLASS) + " value-class] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_HAPPENED_DATE) + " happened-date] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET) +
                        " happened-date-nano-offset]",
                identity + " " + CliCommandUtil.concatOptionPrefix(COMMAND_OPTION_DECODE) +
                        " [" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_HANDLER_NAME) + " handler-name] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_JSON_FILE) + " json-file] " +
                        "[" + CliCommandUtil.concatOptionPrefix(COMMAND_SUB_OPTION_STRING) + " string]"
        };
        return CliCommandUtil.cliSyntax(patterns);
    }

    @Override
    protected List<Option> provideOptions() {
        List<Option> list = new ArrayList<>();

        list.add(
                Option.builder(COMMAND_OPTION_LIST_HANDLERS).longOpt(COMMAND_OPTION_LIST_HANDLERS_LONG_OPT)
                        .optionalArg(true).hasArg(false).desc("列出所有可用的 DHT 处理器").build()
        );
        list.add(
                Option.builder(COMMAND_OPTION_ENCODE).longOpt(COMMAND_OPTION_ENCODE_LONG_OPT)
                        .optionalArg(true).hasArg(false).desc("将数据编码为 DHT 二进制帧数组").build()
        );
        list.add(
                Option.builder(COMMAND_OPTION_DECODE).longOpt(COMMAND_OPTION_DECODE_LONG_OPT)
                        .optionalArg(true).hasArg(false).desc("将 DHT 二进制帧数组解码为数据").build()
        );

        list.add(
                Option.builder(COMMAND_SUB_OPTION_HANDLER_NAME).longOpt(COMMAND_SUB_OPTION_HANDLER_NAME_LONG_OPT)
                        .hasArg(true).type(String.class).desc("DHT 处理器名称").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_JSON_FILE).longOpt(COMMAND_SUB_OPTION_JSON_FILE_LONG_OPT)
                        .hasArg(true).type(String.class).desc("JSON 文件路径").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_CHANNEL_ID).longOpt(COMMAND_SUB_OPTION_CHANNEL_ID_LONG_OPT)
                        .hasArg(true).type(String.class).desc("通道 ID").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_VALUE).longOpt(COMMAND_SUB_OPTION_VALUE_LONG_OPT).hasArg(true)
                        .type(String.class).desc("业务值文本").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_VALUE_CLASS).longOpt(COMMAND_SUB_OPTION_VALUE_CLASS_LONG_OPT)
                        .hasArg(true).type(String.class).desc("业务值类型全限定名").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_HAPPENED_DATE).longOpt(COMMAND_SUB_OPTION_HAPPENED_DATE_LONG_OPT)
                        .hasArg(true).type(String.class).desc("发生时间毫秒时间戳").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET)
                        .longOpt(COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET_LONG_OPT).hasArg(true).type(String.class)
                        .desc("发生时间对应毫秒中的纳秒偏移").build()
        );
        list.add(
                Option.builder(COMMAND_SUB_OPTION_STRING).longOpt(COMMAND_SUB_OPTION_STRING_LONG_OPT).hasArg(true)
                        .type(String.class).desc("DHT 二进制帧 hex 文本或 JSON 数组").build()
        );

        return list;
    }

    @Override
    protected void executeWithCmd(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        Pair<String, Integer> pair = CliCommandUtil.analyseCommand(cmd, COMMAND_OPTION_ARRAY);
        if (pair.getRight() != 1) {
            context.sendMessage(CliCommandUtil.optionMismatchMessage(COMMAND_OPTION_ARRAY));
            context.sendMessage(context.getCommandManual(context.getRuntimeIdentity()));
            return;
        }

        switch (pair.getLeft()) {
            case COMMAND_OPTION_LIST_HANDLERS:
                handleListHandlers(context);
                break;
            case COMMAND_OPTION_ENCODE:
                handleEncode(context, cmd);
                break;
            case COMMAND_OPTION_DECODE:
                handleDecode(context, cmd);
                break;
            default:
                throw new IllegalStateException("不应该执行到此处, 请联系开发人员");
        }
    }

    private void handleListHandlers(CommandExecutor.Context context) throws Exception {
        List<String> handlerNames = dhtQosService.listHandlerNames();
        context.sendMessage("可用的处理器名称:");
        if (handlerNames.isEmpty()) {
            context.sendMessage("  (Empty)");
            return;
        }
        for (int i = 0; i < handlerNames.size(); i++) {
            String handlerName = handlerNames.get(i);
            context.sendMessage(String.format("  %3d: %s", i + 1, handlerName));
        }
    }

    private void handleEncode(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        String handlerName = parseHandlerName(context, cmd);
        List<Data> datas = parseDatasForEncode(context, cmd);
        byte[][] frames = dhtQosService.encode(handlerName, datas);
        context.sendMessage("处理器名称: " + normalizeHandlerNameForOutput(handlerName));
        context.sendMessage("帧数量: " + frames.length);
        for (int i = 0; i < frames.length; i++) {
            context.sendMessage(String.format("  帧 %d 字节长度: %d", i + 1, frames[i].length));
        }
        context.sendMessage("编码结果 (hex JSON 数组):");
        context.sendMessage(formatFramesAsHexJson(frames));
    }

    private void handleDecode(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        String handlerName = parseHandlerName(context, cmd);
        byte[][] frames = parseFramesForDecode(context, cmd);
        List<Data> datas = dhtQosService.decode(handlerName, frames);
        context.sendMessage("处理器名称: " + normalizeHandlerNameForOutput(handlerName));
        context.sendMessage("解码结果数量: " + datas.size());
        for (int i = 0; i < datas.size(); i++) {
            Data data = datas.get(i);
            context.sendMessage(String.format("  [%d]", i + 1));
            context.sendMessage("    channelId: " + data.getChannelId());
            context.sendMessage("    happenedDate: " + data.getHappenedDate());
            context.sendMessage("    happenedDateNanoOffset: " + data.getHappenedDateNanoOffset());
            context.sendMessage("    valueType: " + formatValueType(data.getValue()));
            context.sendMessage("    value: " + formatValueText(data.getValue()));
        }
    }

    private List<Data> parseDatasForEncode(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_JSON_FILE)) {
            String pathText = requireJsonFilePath(cmd);
            String json = readTextFile(pathText, true);
            try {
                List<GeneralData> dataList = JSON.parseArray(json, GeneralData.class);
                if (dataList == null) {
                    throw new IllegalArgumentException("JSON 文件内容无法解析为数据数组: " + pathText);
                }
                return new ArrayList<>(dataList);
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalArgumentException("JSON 文件内容无法解析为数据数组: " + pathText, e);
            }
        }

        int channelId = parseChannelId(context, cmd);
        String valueClassName = parseValueClassName(context, cmd);
        String valueText = parseValue(context, cmd);
        Date happenedDate = parseHappenedDate(context, cmd);
        int nanoOffset = parseHappenedDateNanoOffset(context, cmd);
        Object value = parseValueByClass(valueClassName, valueText);
        List<Data> datas = new ArrayList<>();
        datas.add(new GeneralData(channelId, happenedDate, nanoOffset, value));
        return datas;
    }

    private byte[][] parseFramesForDecode(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_JSON_FILE)) {
            String pathText = requireJsonFilePath(cmd);
            String json = readTextFile(pathText, true);
            return parseHexFrameArrayText(json, "JSON 文件: " + pathText);
        }
        if (cmd.hasOption(COMMAND_SUB_OPTION_STRING)) {
            String value = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_STRING));
            if (StringUtils.isNotEmpty(value)) {
                return parseHexFrameArrayText(value, "string 参数");
            }
        }
        context.sendMessage("请输入 DHT 二进制帧 hex 文本或 JSON 数组:");
        String value = StringUtils.trimToNull(context.receiveMessage());
        if (StringUtils.isEmpty(value)) {
            throw new IllegalArgumentException("DHT 二进制帧输入不能为空");
        }
        return parseHexFrameArrayText(value, "交互输入");
    }

    private byte[][] parseHexFrameArrayText(String text, String sourceDescription) {
        String trimmed = StringUtils.trimToEmpty(text);
        List<String> hexList;
        try {
            hexList = JSON.parseArray(trimmed, String.class);
        } catch (Exception e) {
            throw new IllegalArgumentException(sourceDescription + " 无法解析为 hex 字符串数组: " + trimmed, e);
        }
        if (hexList == null) {
            throw new IllegalArgumentException(sourceDescription + " 未包含任何帧数据");
        }
        byte[][] frames = new byte[hexList.size()][];
        for (int i = 0; i < hexList.size(); i++) {
            String hex = StringUtils.trimToNull(hexList.get(i));
            if (StringUtils.isEmpty(hex)) {
                throw new IllegalArgumentException(sourceDescription + " 第 " + (i + 1) + " 个帧的 hex 文本不能为空");
            }
            try {
                frames[i] = hexStringToByteArray(hex);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        sourceDescription + " 第 " + (i + 1) + " 个帧的 hex 文本非法: " + hex, e
                );
            }
        }
        return frames;
    }

    private String requireJsonFilePath(CommandLine cmd) {
        String pathText = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_JSON_FILE));
        if (StringUtils.isEmpty(pathText)) {
            throw new IllegalArgumentException("json-file 路径不能为空");
        }
        return pathText;
    }

    // 为了代码的一致性和可扩展性，此处不做简化。
    @SuppressWarnings("SameParameterValue")
    private String readTextFile(String pathText, boolean trimContent) throws Exception {
        Path path = Paths.get(pathText);
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("文件不存在或不是普通文件: " + pathText);
        }
        if (!Files.isReadable(path)) {
            throw new IllegalArgumentException("文件不可读: " + pathText);
        }
        byte[] bytes = Files.readAllBytes(path);
        String text = new String(bytes, StandardCharsets.UTF_8);
        return trimContent ? text.trim() : text;
    }

    @Nullable
    private String parseHandlerName(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_HANDLER_NAME)) {
            return StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_HANDLER_NAME));
        }

        List<String> handlerNames = dhtQosService.listHandlerNames();
        if (handlerNames.size() <= 1) {
            return null;
        }

        context.sendMessage("可用的处理器名称:");
        for (int i = 0; i < handlerNames.size(); i++) {
            context.sendMessage(String.format("  %3d: %s", i + 1, handlerNames.get(i)));
        }
        context.sendMessage("请输入处理器名称:");
        return StringUtils.trimToNull(context.receiveMessage());
    }

    private int parseChannelId(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_CHANNEL_ID)) {
            String raw = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_CHANNEL_ID));
            if (StringUtils.isNotEmpty(raw)) {
                return parseIntParameter("channel-id", raw);
            }
        }
        context.sendMessage("请输入通道 ID:");
        String raw = StringUtils.trimToNull(context.receiveMessage());
        if (StringUtils.isEmpty(raw)) {
            throw new IllegalArgumentException("通道 ID 不能为空");
        }
        return parseIntParameter("channel-id", raw);
    }

    private String parseValueClassName(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_VALUE_CLASS)) {
            String valueClassName = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_VALUE_CLASS));
            if (StringUtils.isNotEmpty(valueClassName)) {
                return valueClassName;
            }
        }
        context.sendMessage("请输入业务值类型全限定名:");
        String valueClassName = StringUtils.trimToNull(context.receiveMessage());
        if (StringUtils.isEmpty(valueClassName)) {
            throw new IllegalArgumentException("业务值类型全限定名不能为空");
        }
        return valueClassName;
    }

    private String parseValue(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_VALUE)) {
            String value = cmd.getOptionValue(COMMAND_SUB_OPTION_VALUE);
            if (value != null && StringUtils.isNotEmpty(StringUtils.trimToNull(value))) {
                return value;
            }
        }
        context.sendMessage("请输入业务值:");
        String value = context.receiveMessage();
        if (StringUtils.isEmpty(StringUtils.trimToNull(value))) {
            throw new IllegalArgumentException("业务值不能为空");
        }
        return value;
    }

    private Date parseHappenedDate(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_HAPPENED_DATE)) {
            String raw = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_HAPPENED_DATE));
            if (StringUtils.isNotEmpty(raw)) {
                long ms = parseLongParameter("happened-date", raw);
                return new Date(ms);
            }
        }
        context.sendMessage("请输入发生时间毫秒时间戳:");
        String raw = StringUtils.trimToNull(context.receiveMessage());
        if (StringUtils.isEmpty(raw)) {
            throw new IllegalArgumentException("发生时间毫秒时间戳不能为空");
        }
        long ms = parseLongParameter("happened-date", raw);
        return new Date(ms);
    }

    private int parseHappenedDateNanoOffset(CommandExecutor.Context context, CommandLine cmd) throws Exception {
        if (cmd.hasOption(COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET)) {
            String raw = StringUtils.trimToNull(cmd.getOptionValue(COMMAND_SUB_OPTION_HAPPENED_DATE_NANO_OFFSET));
            if (StringUtils.isNotEmpty(raw)) {
                return parseIntParameter("happened-date-nano-offset", raw);
            }
        }
        context.sendMessage("请输入发生时间对应毫秒中的纳秒偏移:");
        String raw = StringUtils.trimToNull(context.receiveMessage());
        if (StringUtils.isEmpty(raw)) {
            throw new IllegalArgumentException("发生时间对应毫秒中的纳秒偏移不能为空");
        }
        return parseIntParameter("happened-date-nano-offset", raw);
    }

    private Object parseValueByClass(String valueClassName, String valueText) {
        String normalized = normalizeValueClassName(valueClassName);
        try {
            switch (normalized) {
                case "java.lang.Byte":
                case "byte":
                    return Byte.parseByte(valueText);
                case "java.lang.Short":
                case "short":
                    return Short.parseShort(valueText);
                case "java.lang.Integer":
                case "int":
                    return Integer.parseInt(valueText);
                case "java.lang.Long":
                case "long":
                    return Long.parseLong(valueText);
                case "java.lang.Float":
                case "float":
                    return Float.parseFloat(valueText);
                case "java.lang.Double":
                case "double":
                    return Double.parseDouble(valueText);
                case "java.lang.Boolean":
                case "boolean":
                    return Boolean.parseBoolean(valueText);
                case "java.lang.String":
                case "string":
                    return valueText;
                case "java.lang.Character":
                case "char":
                    if (valueText.length() != 1) {
                        throw new IllegalArgumentException(
                                "Character 类型的业务值必须为单个字符: " + valueText
                        );
                    }
                    return valueText.charAt(0);
                case "java.util.Date":
                case "date":
                    return new Date(parseLongParameter("value", valueText));
                case "byte[]":
                case "[B":
                case "bytes":
                    return hexStringToByteArray(valueText);
                default:
                    throw new IllegalArgumentException("不支持的业务值类型: " + valueClassName);
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "无法将业务值转换为类型 " + valueClassName + ": " + valueText, e
            );
        }
    }

    private String normalizeValueClassName(String valueClassName) {
        String trimmed = StringUtils.trimToEmpty(valueClassName);
        if ("bytes".equalsIgnoreCase(trimmed)) {
            return "bytes";
        }
        return trimmed;
    }

    private String formatFramesAsHexJson(byte[][] frames) {
        List<String> hexList = new ArrayList<>(frames.length);
        for (byte[] frame : frames) {
            hexList.add(byteArrayToHexString(frame));
        }
        return JSON.toJSONString(hexList);
    }

    private String byteArrayToHexString(byte[] bytes) {
        // hex string format like: 666c61670a。
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(HEX_CHAR_ARRAY[(b >> 4) & 0x0F]);
            sb.append(HEX_CHAR_ARRAY[b & 0x0F]);
        }
        return sb.toString();
    }

    private byte[] hexStringToByteArray(String hexString) {
        // hex string format like: 666c61670a。
        if (StringUtils.isBlank(hexString)) {
            return new byte[0];
        }
        String s = hexString.trim();
        if (!StringUtils.containsOnly(s, HEX_CHAR_ARRAY)) {
            throw new IllegalArgumentException("Invalid hex string: " + hexString);
        }
        int len = s.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex string length: " + hexString);
        }
        byte[] byteArray = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            byteArray[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return byteArray;
    }

    private String formatValueType(@Nullable Object value) {
        if (value == null) {
            return "null";
        }
        return value.getClass().getName();
    }

    private String formatValueText(@Nullable Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof byte[]) {
            byte[] bytes = (byte[]) value;
            return "length=" + bytes.length + ", hex=" + byteArrayToHexString(bytes);
        }
        return String.valueOf(value);
    }

    private long parseLongParameter(String name, String raw) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("参数 " + name + " 无法解析为整数: " + raw, e);
        }
    }

    private int parseIntParameter(String name, String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("参数 " + name + " 无法解析为整数: " + raw, e);
        }
    }

    private String normalizeHandlerNameForOutput(@Nullable String handlerName) {
        return StringUtils.defaultIfBlank(handlerName, "<default>");
    }
}
