package com.docket.docket.project.services;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class ProjectKeys {

    public static final int MAX_LENGTH = 10;
    public static final String FORMAT = "[A-Z][A-Z0-9]{1,9}";
    public static final String INPUT_FORMAT = "[A-Za-z][A-Za-z0-9]{1,9}";

    private static final Set<String> FILLER_WORDS = Set.of("a", "an", "and", "the", "of", "for", "to", "in", "on");
    private static final String VOWELS = "aeiouAEIOU";
    private static final int SINGLE_WORD_LENGTH = 3;

    private ProjectKeys() {
    }

    public static String fromName(String name) {
        String plain = Normalizer.normalize(name, Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
        List<String> words = Arrays.stream(plain.split("[^A-Za-z0-9]+")).filter(word -> !word.isEmpty()).toList();
        List<String> meaningful = words.stream()
            .filter(word -> !FILLER_WORDS.contains(word.toLowerCase(Locale.ROOT)))
            .toList();
        if (!meaningful.isEmpty()) {
            words = meaningful;
        }
        words = fromFirstLetterWord(words);
        String key = switch (words.size()) {
            case 0 -> "";
            case 1 -> fromWord(words.get(0));
            default -> words.stream()
                .limit(MAX_LENGTH)
                .map(word -> word.substring(0, 1))
                .collect(Collectors.joining());
        };
        key = key.toUpperCase(Locale.ROOT);
        return key.matches(FORMAT) ? key : "";
    }

    public static String firstFree(String base, Predicate<String> taken) {
        String key = base;
        for (int suffix = 2; taken.test(key); suffix++) {
            String digits = String.valueOf(suffix);
            key = base.substring(0, Math.min(base.length(), MAX_LENGTH - digits.length())) + digits;
        }
        return key;
    }

    private static List<String> fromFirstLetterWord(List<String> words) {
        int start = 0;
        while (start < words.size() && !Character.isLetter(words.get(start).charAt(0))) {
            start++;
        }
        return words.subList(start, words.size());
    }

    private static String fromWord(String word) {
        if (word.length() <= SINGLE_WORD_LENGTH) return word;

        Set<Integer> positions = new TreeSet<>();
        positions.add(0);
        List<Integer> consonants = new ArrayList<>();
        for (int i = 1; i < word.length(); i++) {
            if (isConsonant(word.charAt(i))) {
                consonants.add(i);
            }
        }
        if (!consonants.isEmpty()) {
            positions.add(consonants.get(0));
            positions.add(consonants.get(consonants.size() - 1));
        }
        for (int i = 1; i < word.length() && positions.size() < SINGLE_WORD_LENGTH; i++) {
            positions.add(i);
        }
        StringBuilder key = new StringBuilder();
        positions.forEach(position -> key.append(word.charAt(position)));
        return key.toString();
    }

    private static boolean isConsonant(char c) {
        return Character.isLetter(c) && VOWELS.indexOf(c) < 0;
    }
}
