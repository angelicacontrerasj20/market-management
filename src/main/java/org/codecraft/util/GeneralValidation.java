package org.codecraft.util;

public class GeneralValidation {

    /**
     * Returns true if the given string is null or its trimmed length is <= max.
     */
    public static boolean isValidLength(String value, int max) {
        if (value == null) return true;
        String t = value.trim();
        return t.length() <= max;
    }

}

