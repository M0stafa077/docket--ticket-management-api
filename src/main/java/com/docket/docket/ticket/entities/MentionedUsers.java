package com.docket.docket.ticket.entities;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.docket.docket.user.dtos.UserSummaryDto;
import com.docket.docket.user.entities.User;

final class MentionedUsers {

    private static final Comparator<User> BY_EMAIL = Comparator.comparing(User::getEmail).thenComparing(User::getId);

    private MentionedUsers() {
    }

    static List<UserSummaryDto> byEmail(Collection<User> users) {
        return users.stream().sorted(BY_EMAIL).map(User::toSummaryDto).toList();
    }

    static void replace(Collection<User> current, Collection<User> replacement) {
        current.retainAll(replacement);
        current.addAll(replacement);
    }
}
