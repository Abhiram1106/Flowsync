package com.flowsync.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

@Schema(description = "Zero-based pagination, wrapped in ApiResponse.data")
public record PagedResponse<T>(List<T> content, int page, int size, long totalElements,
                               int totalPages, boolean hasNext) {
    public PagedResponse {
        content = List.copyOf(content);
    }

    public static <T> PagedResponse<T> from(Page<T> source) {
        return new PagedResponse<>(source.getContent(), source.getNumber(), source.getSize(),
                source.getTotalElements(), source.getTotalPages(), source.hasNext());
    }

    public static <S,T> PagedResponse<T> query(org.springframework.data.mongodb.core.MongoTemplate mongo,
            org.springframework.data.mongodb.core.query.Query query, org.springframework.data.domain.Pageable page,
            Class<S> type, Function<S,T> mapper) {
        long total=mongo.count(query,type);
        List<T> content=mongo.find(query.with(page),type).stream().map(mapper).toList();
        long pages=(total+page.getPageSize()-1)/page.getPageSize();
        return new PagedResponse<>(content,page.getPageNumber(),page.getPageSize(),total,
                (int)Math.min(Integer.MAX_VALUE,pages),page.getOffset()+content.size()<total);
    }

    public static <S, T> PagedResponse<T> from(Page<S> source, Function<S, T> mapper) {
        return from(source.map(mapper));
    }
}
