package com.hostel.hostel.management.service.mapper;

import java.util.List;

final class MapperUtils {

    private MapperUtils() {}

    /** Collections of a freshly created entity are null until it is reloaded. */
    static <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }
}
