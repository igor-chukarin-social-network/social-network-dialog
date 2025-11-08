package ru.skillbox.socialnetwork.dialog.utils;

import org.springframework.data.domain.Sort;

import java.util.List;

public class SortUtils {

    private SortUtils() {}

    public static Sort parseSort(List<String> sort) {
        if (sort == null || sort.isEmpty()) {
            return Sort.by("id").ascending();
        }

        List<Sort.Order> orders = sort.stream().map(s -> {
            String[] parts = s.split(",");
            String property = parts[0];
            Sort.Direction direction = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            return new Sort.Order(direction, property);
        }).toList();

        return Sort.by(orders);
    }
}
