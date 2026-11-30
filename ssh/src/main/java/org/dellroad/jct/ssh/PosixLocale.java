
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.ssh;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a POSIX locale string.
 */
public record PosixLocale(
    String language,
    String territory,
    String codeset,
    String modifier) {

    private static final String C_OR_POSIX_PATTERN = "(?i)C|POSIX";
    private static final String LANGUAGE_PATTERN = "\\p{Alpha}{2,3}|" + C_OR_POSIX_PATTERN;
    private static final String TERRITORY_PATTERN = "\\p{Alpha}{2}|\\p{Digit}{3}";

    // Matches: language (_territory) (.codeset) (@modifier)
    private static final Pattern POSIX_PATTERN = Pattern.compile(
        "^(" + LANGUAGE_PATTERN + ")(?:_(" + TERRITORY_PATTERN + "))?(?:\\.([^@]+))?(?:@(.+))?$");

// Constructor

    /**
     * Create instance from the specified components.
     *
     * @throws IllegalArgumentException if {@code language} is null or invalid
     * @throws IllegalArgumentException if {@code territory} is non-null but invalid
     */
    public PosixLocale {
        if (language == null)
            throw new IllegalArgumentException("null language");
        if (!language.matches(LANGUAGE_PATTERN))
            throw new IllegalArgumentException("invalid language \"" + language + "\"");
        if (territory != null && !territory.matches(TERRITORY_PATTERN))
            throw new IllegalArgumentException("invalid territory \"" + territory + "\"");
    }

// Instance Methods

    /**
     * Get the Java {@link Locale} corresponding to this instance.
     *
     * @return corresponding Java {@link Locale}
     */
    public Locale toJavaLocale() {
        if (this.language.matches(C_OR_POSIX_PATTERN))
            return Locale.ROOT;
        final Locale.Builder builder = new Locale.Builder().setLanguage(this.language);
        if (this.territory != null)
            builder.setRegion(this.territory);
        if (this.modifier != null) {
            switch (modifier.toLowerCase(Locale.ROOT)) {

            // Common POSIX script modifiers map to BCP 47 scripts
            case "latin" -> builder.setScript("Latn");
            case "cyrillic" -> builder.setScript("Cyrl");

            // Fallback for other variants (e.g., euro)
            default -> builder.setVariant(modifier);
            }
        }
        return builder.build();
    }

// Static Methods

    /**
     * Create instance from a non-special POSIX locale string.
     *
     * @param locale non-special POSIX locale string, or null for system default
     * @throws IllegalArgumentException if {@code locale} is null, special, or invalid
     */
    public static PosixLocale fromString(String locale) {

        // Sanity check
        if (locale == null)
            throw new IllegalArgumentException("null locale");
        final Matcher matcher = POSIX_PATTERN.matcher(locale);
        if (!matcher.matches())
            throw new IllegalArgumentException("invalid locale \"" + locale + "\"");

        // Create PosixLocale instance
        return new PosixLocale(matcher.group(1), matcher.group(2), matcher.group(3), matcher.group(4));
    }

    /**
     * Get the Java {@link Locale} corresponding to the given POSIX locale string.
     *
     * @param locale POSIX locale string, or null for system default
     * @return corresponding Java {@link Locale}
     * @throws IllegalArgumentException if {@code locale} is null or invalid
     */
    public static Locale toJavaLocale(String locale) {

        // Handle null/empty
        if (locale == null || locale.isBlank())
            return Locale.getDefault();

        // Parse value
        return PosixLocale.fromString(locale).toJavaLocale();
    }
}
