package com.airtribe.meditrack.interfaces;

/**
 * Anything that can be matched against a free-text keyword.
 */
public interface Searchable {

    /** Text that searches are run against. */
    String getSearchableText();

    /** Default case-insensitive keyword match. */
    default boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        return getSearchableText().toLowerCase().contains(keyword.trim().toLowerCase());
    }
}
