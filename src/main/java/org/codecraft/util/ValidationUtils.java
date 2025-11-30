package org.codecraft.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Utilidades de validación por reflexión para detectar campos nulos o "vacíos" en un DTO.
 *
 * Reglas:
 * - null -> considerado vacío
 * - CharSequence (String) -> vacío si blank (trim())
 * - Optional -> vacío si !isPresent()
 * - Collection/Map -> vacío si isEmpty()
 * - Array -> vacío si length == 0
 * - Otros tipos -> solo null cuenta como vacío
 */
public final class ValidationUtils {
    private ValidationUtils() {}

    public static boolean isNullOrEmpty(Object value) {
        if (value == null) return true;
        if (value instanceof CharSequence) {
            return ((CharSequence) value).toString().trim().isEmpty();
        }
        if (value instanceof Optional) {
            return !((Optional<?>) value).isPresent();
        }
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        if (value.getClass().isArray()) {
            return Array.getLength(value) == 0;
        }
        // Para otros tipos (BigDecimal, Number, Boolean, etc.) solo null cuenta como vacío.
        return false;
    }

    /**
     * Devuelve true si el objeto contiene al menos un campo no nulo/no vacío.
     * Puedes indicar campos a ignorar (p. ej. ids, timestamps).
     */
    public static boolean hasAnyNonNullOrNonEmpty(Object obj, Set<String> ignoreFields) {
        if (obj == null) return false;
        Class<?> cls = obj.getClass();
        for (Field f : getAllFields(cls)) {
            if (ignoreFields != null && ignoreFields.contains(f.getName())) continue;
            f.setAccessible(true);
            Object val;
            try {
                val = f.get(obj);
            } catch (IllegalAccessException e) {
                continue;
            }
            if (!isNullOrEmpty(val)) return true;
        }
        return false;
    }

    /**
     * Devuelve la lista de nombres de campos que son null o "vacíos" según las reglas.
     */
    public static List<String> getNullOrEmptyFieldNames(Object obj, Set<String> ignoreFields) {
        List<String> result = new ArrayList<>();
        if (obj == null) return result;
        for (Field f : getAllFields(obj.getClass())) {
            if (ignoreFields != null && ignoreFields.contains(f.getName())) continue;
            f.setAccessible(true);
            try {
                Object val = f.get(obj);
                if (isNullOrEmpty(val)) result.add(f.getName());
            } catch (IllegalAccessException e) {
                // ignorar
            }
        }
        return result;
    }

    private static List<Field> getAllFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        return fields;
    }
}

