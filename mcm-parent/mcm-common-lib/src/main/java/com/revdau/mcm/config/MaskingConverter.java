package com.revdau.mcm.config;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.pattern.ConverterKeys;
import org.apache.logging.log4j.core.pattern.LogEventPatternConverter;
import org.springframework.context.ApplicationContext;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
@Plugin(name = "LogMaskingConverter", category = "Converter")
@ConverterKeys({"maskedMsg"})
public class MaskingConverter extends LogEventPatternConverter {

    private static final String REGEX_PATTERN = "\\s*:\\s*[^,\\s]+";
    private static final String REPLACEMENT = " : ************";
    private String maskingFields;

    private final Map<String, Pattern> fieldPatternCache = new HashMap<>();

    public MaskingConverter(String name, String style) {
        super(name, style);
        initializeSensitiveFields();
    }

    public static MaskingConverter newInstance(final String[] options) {
        return new MaskingConverter("msgMask", null);
    }

    private void initializeSensitiveFields() {
        ApplicationContext context = CustomApplicationContextProvider.getApplicationContext();
        if (context != null) {
            maskingFields = context.getEnvironment().getProperty("masking.fields");
            if (maskingFields != null) {
                for (String field : maskingFields.split(",")) {
                    fieldPatternCache.put(field, Pattern.compile(field + REGEX_PATTERN, Pattern.CASE_INSENSITIVE));
                }
            }
        }
    }

    @Override
    public void format(LogEvent event, StringBuilder toAppendTo) {
        if (maskingFields == null) {
            initializeSensitiveFields();
        }

        String message = event.getMessage().getFormattedMessage();

        if (maskingFields != null) {
            for (Map.Entry<String, Pattern> entry : fieldPatternCache.entrySet()) {
                message = entry.getValue().matcher(message).replaceAll(entry.getKey() + REPLACEMENT);
            }
        }
        toAppendTo.append(message);
    }
}