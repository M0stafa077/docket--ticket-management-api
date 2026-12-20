package com.docket.docket.ticket.repositories;

public final class LikePattern {

    public static final String ESCAPE_CLAUSE = " escape '!'";

    private LikePattern() {
    }

    public static String containing(String text) {
        String escaped = text
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");
        return "%" + escaped + "%";
    }
}
