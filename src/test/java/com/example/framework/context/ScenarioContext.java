package com.example.framework.context;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Per-test storage. Do not use it as a cross-test shared data store. */
public final class ScenarioContext {
    private static final ThreadLocal<Map<String, Object>> STORE =
            ThreadLocal.withInitial(ConcurrentHashMap::new);

    private ScenarioContext() {}

    public static void put(String key, Object value) {
        STORE.get().put(key, value);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key, Class<T> type) {
        Object value = STORE.get().get(key);
        return value == null ? null : (T) type.cast(value);
    }

    public static void clear() {
        STORE.remove();
    }
}
