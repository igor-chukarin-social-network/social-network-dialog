package ru.skillbox.socialnetwork.dialog.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;

import java.util.List;

@Slf4j
public class SortUtils {

    private SortUtils() {}

    public static Sort parseSort(List<String> sort) {
        if (sort == null || sort.isEmpty()) {
            return Sort.by("id").ascending();
        }

        Sort result;
        if (sort.size() == 2 && !sort.get(0).contains(",") && !sort.get(1).contains(",")) {
            String property = sort.get(0);
            Sort.Direction direction = sort.get(1).equalsIgnoreCase("desc")
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            result = Sort.by(new Sort.Order(direction, property));
        } else {
            List<Sort.Order> orders = sort.stream().map(s -> {
                String[] parts = s.split(",");
                String property = parts[0];
                Sort.Direction direction = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;
                return new Sort.Order(direction, property);
            }).toList();
            result = Sort.by(orders);
        }

        log.debug("Parsed sort = {}", result);
        return result;
    }
}
