package com.flowsync.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.bson.Document;
import org.springframework.stereotype.Component;

@Component
public class Redactor {
    private static final Pattern SENSITIVE_KEY = Pattern.compile(
            "(?i).*(password|token|secret|signature|authorization|cookie|credential|api.?key).*|(?i)sender|installation");
    private static final Pattern JWT = Pattern.compile("[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}");
    private static final Pattern BEARER = Pattern.compile("(?i)Bearer\\s+[^\\s,;]+(?:[=]*)");
    private static final Pattern ASSIGNMENT = Pattern.compile(
            "(?i)(password|token|secret|signature|authorization|cookie|api.?key)\\s*[:=]\\s*[^\\s,;]+");

    public Document document(Map<String, ?> source) {
        Document result = new Document();
        if (source == null) { return result; }
        int[] budget = {10_000};
        for (Map.Entry<String, ?> entry : source.entrySet()) {
            if (--budget[0] < 0) { break; }
            if (entry.getKey() != null && !SENSITIVE_KEY.matcher(entry.getKey()).matches()) {
                result.put(entry.getKey(), value(entry.getValue(), 1, budget));
            }
        }
        return result;
    }

    private Object value(Object input, int depth, int[] budget) {
        if (depth > 12 || --budget[0] < 0) { return "[truncated]"; }
        if (input instanceof Map<?, ?> map) {
            Document result = new Document();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (budget[0] <= 0) { break; }
                if (entry.getKey() instanceof String key && !SENSITIVE_KEY.matcher(key).matches()) {
                    result.put(key, value(entry.getValue(), depth + 1, budget));
                }
            }
            return result;
        }
        if (input instanceof Iterable<?> values) {
            List<Object> result = new ArrayList<>();
            for (Object item : values) {
                if (budget[0] <= 0) { break; }
                result.add(value(item, depth + 1, budget));
            }
            return result;
        }
        if (input == null || input instanceof Number || input instanceof Boolean) { return input; }
        if (input instanceof String text) { return text(text, 4096); }
        return "[unsupported]";
    }

    public String text(String input, int maximumLength) {
        if (input == null) { return null; }
        String scrubbed = ASSIGNMENT.matcher(BEARER.matcher(JWT.matcher(input)
                .replaceAll("[redacted]")).replaceAll("Bearer [redacted]")).replaceAll("[redacted]");
        scrubbed = scrubbed.replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "");
        return scrubbed.substring(0, Math.min(maximumLength, scrubbed.length()));
    }

    /** Preserve every stack frame but not exception messages, which can contain raw input. */
    public Throwable safeThrowable(Throwable source) {
        return safeThrowable(source, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    private Throwable safeThrowable(Throwable source, Set<Throwable> visited) {
        if (!visited.add(source)) { return new RuntimeException("Exception cycle suppressed"); }
        RuntimeException safe = new RuntimeException(source.getClass().getName() + " [message suppressed]");
        safe.setStackTrace(source.getStackTrace());
        if (source.getCause() != null) { safe.initCause(safeThrowable(source.getCause(), visited)); }
        for (Throwable suppressed : source.getSuppressed()) {
            safe.addSuppressed(safeThrowable(suppressed, visited));
        }
        return safe;
    }
}
