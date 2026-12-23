package com.docket.docket.ticket.repositories;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record TicketReference(String projectKey, int number) {

    private static final Pattern FORMAT = Pattern.compile("(?:([A-Za-z][A-Za-z0-9]{1,9})-)?([1-9][0-9]{0,8})");

    public static Optional<TicketReference> parse(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches()) return Optional.empty();

        String projectKey = matcher.group(1);
        return Optional.of(new TicketReference(
            projectKey == null ? null : projectKey.toUpperCase(Locale.ROOT),
            Integer.parseInt(matcher.group(2))
        ));
    }

    public boolean hasProjectKey() {
        return projectKey != null;
    }
}
