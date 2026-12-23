package com.docket.docket.ticket.dtos;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MentionTokens {

    public static final int MAX_USERS = 50;
    public static final int MAX_TICKETS = 50;

    private static final String UUID_GROUP =
        "([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})";
    private static final Pattern USER_TOKEN = Pattern.compile("<@" + UUID_GROUP + ">");
    private static final Pattern TICKET_TOKEN = Pattern.compile("<#" + UUID_GROUP + ">");

    private MentionTokens() {
    }

    public static Set<UUID> parseUsers(String text) {
        return parse(USER_TOKEN, text);
    }

    public static Set<UUID> parseTickets(String text) {
        return parse(TICKET_TOKEN, text);
    }

    static boolean isWithinUserLimit(String text) {
        return parseUsers(text).size() <= MAX_USERS;
    }

    static boolean isWithinTicketLimit(String text) {
        return parseTickets(text).size() <= MAX_TICKETS;
    }

    private static Set<UUID> parse(Pattern token, String text) {
        Set<UUID> ids = new LinkedHashSet<>();
        if (text == null) return ids;

        Matcher matcher = token.matcher(text);
        while (matcher.find()) {
            ids.add(UUID.fromString(matcher.group(1)));
        }
        return ids;
    }
}
