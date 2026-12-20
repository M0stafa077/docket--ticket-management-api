package com.docket.docket.ticket.dtos;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MentionTokens {

    public static final int MAX_USERS = 50;

    private static final Pattern TOKEN = Pattern.compile(
        "<@([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})>");

    private MentionTokens() {
    }

    public static Set<UUID> parse(String text) {
        Set<UUID> userIds = new LinkedHashSet<>();
        if (text == null) return userIds;

        Matcher matcher = TOKEN.matcher(text);
        while (matcher.find()) {
            userIds.add(UUID.fromString(matcher.group(1)));
        }
        return userIds;
    }

    static boolean isWithinLimit(String text) {
        return parse(text).size() <= MAX_USERS;
    }
}
