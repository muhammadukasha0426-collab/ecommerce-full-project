package com.mehraab.ecommerce.util;

import com.mehraab.ecommerce.exception.ApiException;
import com.mehraab.ecommerce.enums.ErrorCode;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtil {

    public static final int MAX_PAGE_SIZE = 100;

    private PageUtil() {
    }

    /**
     * Caps the page size and rejects sort properties that are not whitelisted, so clients cannot
     * sort by arbitrary (e.g. sensitive or unindexed) columns.
     */
    public static Pageable sanitize(Pageable pageable, Set<String> allowedSortProperties, Sort defaultSort) {
        int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            sort = defaultSort;
        } else {
            for (Sort.Order order : sort) {
                if (!allowedSortProperties.contains(order.getProperty())) {
                    throw new ApiException(ErrorCode.BAD_REQUEST,
                            "Unsupported sort property '" + order.getProperty() + "'. Allowed: "
                                    + String.join(", ", allowedSortProperties.stream().sorted().toList()));
                }
            }
        }
        return PageRequest.of(Math.max(pageable.getPageNumber(), 0), size, sort);
    }
}
