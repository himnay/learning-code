package com.org.learning.core.stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ProblemStreamFindNonRepeat {

    @Test
    @DisplayName("find the first character that occurs only once")
    void firstNonRepeatingCharacter() {
        assertThat(firstNonRepeating("abcabcdaee")).contains('d');
        assertThat(firstNonRepeating("aabb")).isEmpty();
    }

    private static Optional<Character> firstNonRepeating(String text) {
        return text.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(                      // count occurrences
                        Function.identity(),
                        LinkedHashMap::new,                          // keep the order of first appearance
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
