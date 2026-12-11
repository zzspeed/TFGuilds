package me.totalfreedom.tfguilds.util;

import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;

/** Small JDK-only replacements for the old Commons Lang 2 helpers. */
public final class Strings
{
    private Strings() { }

    public static String join(Object[] values, String separator, int start, int end)
    {
        return join(Arrays.asList(values).subList(start, end), separator);
    }

    public static String join(Object[] values, String separator)
    {
        return join(Arrays.asList(values), separator);
    }

    public static String join(Iterable<?> values, String separator)
    {
        StringJoiner joiner = new StringJoiner(separator);
        for (Object value : values)
        {
            joiner.add(Objects.toString(value, ""));
        }
        return joiner.toString();
    }

    public static boolean isAlphanumericSpace(String value)
    {
        return value != null && value.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == ' ');
    }
}
