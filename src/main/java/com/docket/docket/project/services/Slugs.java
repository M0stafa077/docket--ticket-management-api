package com.docket.docket.project.services;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugs {

    public static final int MAX_LENGTH = 64;
    public static final String FORMAT = "[a-z0-9]+(-[a-z0-9]+)*";

    private Slugs() {
    }

    public static String fromName(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFKD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-+|-+$", "");
        if (slug.length() > MAX_LENGTH) {
            slug = slug.substring(0, MAX_LENGTH).replaceAll("-+$", "");
        }
        return slug;
    }
}
