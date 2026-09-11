package com.flowsync.common;

import java.time.Instant;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class QueryOptions {
    private QueryOptions() { }

    public static Pageable page(int page, int size, String sort, Set<String> allowedFields,
                                String defaultField) {
        if (page < 0 || size < 1 || size > 100) {
            throw new FlowSyncException(ErrorCode.INVALID_PAGINATION);
        }
        String field = defaultField;
        Sort.Direction direction = Sort.Direction.DESC;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",", -1);
            if (parts.length != 2 || !allowedFields.contains(parts[0])
                    || !("asc".equalsIgnoreCase(parts[1]) || "desc".equalsIgnoreCase(parts[1]))) {
                throw new FlowSyncException(ErrorCode.INVALID_FILTER);
            }
            field = parts[0];
            direction = Sort.Direction.fromString(parts[1]);
        }
        if (!allowedFields.contains(field)) {
            throw new IllegalArgumentException("Default sort must be in the server allowlist");
        }
        Sort order = Sort.by(direction, field);
        if (!"id".equals(field)) {
            order = order.and(Sort.by(direction, "id"));
        }
        return PageRequest.of(page, size, order);
    }

    public static String search(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String trimmed = value.strip();
        if (trimmed.length() > 100 || trimmed.chars().anyMatch(Character::isISOControl)) {
            throw new FlowSyncException(ErrorCode.INVALID_FILTER);
        }
        return trimmed;
    }

    public static Pattern literalSearch(String value) {
        return Pattern.compile(Pattern.quote(search(value)), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    public static void dateRange(Instant from, Instant to) {
        if (from != null && to != null && !from.isBefore(to)) {
            throw new FlowSyncException(ErrorCode.INVALID_FILTER);
        }
    }
}
