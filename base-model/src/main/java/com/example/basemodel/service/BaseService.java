package com.example.basemodel.service;

import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

public abstract class BaseService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 200;

    protected Pageable buildPageable(Integer page, Integer size, String sortJson, Sort defaultSort) {
        int pageIndex = page != null && page >= 0 ? page : 0;
        int pageSize = size != null && size > 0 ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;
        Sort sort = defaultSort != null ? defaultSort : Sort.unsorted();
        List<Sort.Order> orders = parseSort(sortJson);
        if (!orders.isEmpty()) {
            sort = Sort.by(orders);
        }
        return PageRequest.of(pageIndex, pageSize, sort);
    }

    private List<Sort.Order> parseSort(String sortJson) {
        if (!StringUtils.hasText(sortJson)) {
            return List.of();
        }
        try {
            List<SortRequest> requests = OBJECT_MAPPER.readValue(sortJson, new TypeReference<List<SortRequest>>() {});
            List<Sort.Order> orders = new ArrayList<>();
            for (SortRequest sortRequest : requests) {
                if (!StringUtils.hasText(sortRequest.property())) {
                    continue;
                }
                Sort.Direction direction = sortRequest.direction() != null ? sortRequest.direction() : Sort.Direction.ASC;
                orders.add(new Sort.Order(direction, sortRequest.property()));
            }
            return orders;
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Invalid sort format. Expecting JSON array like [{\"property\":\"id\",\"direction\":\"DESC\"}]");
        }
    }

    private record SortRequest(String property, Sort.Direction direction) {
    }
}

