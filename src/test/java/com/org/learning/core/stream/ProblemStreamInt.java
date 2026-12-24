package com.org.learning.core.stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemStreamInt {

    @Test
    @DisplayName("filter even number and double it")
    void evenNumber() {
        var evenNumber = IntStream.rangeClosed(1, 10)
                .filter(i -> i % 2 == 0)
                .boxed()
                .map(i -> i * 2)
                .toList();
        System.out.println(evenNumber);
        assertThat(evenNumber).containsExactly(4, 8, 12, 16, 20);
    }

    @Test
    @DisplayName("find min and max number in a list")
    void minMaxNumber() {
        var minNumber = IntStream.rangeClosed(1, 10)
                .boxed()
                .min(Integer::compareTo)
                .get();
        System.out.println(minNumber);

        var maxNumber = IntStream.rangeClosed(1, 10)
                .boxed()
                .max((i, j) -> i.compareTo(j))
                .get();
        System.out.println(maxNumber);
        assertThat(minNumber).isEqualTo(1);
        assertThat(maxNumber).isEqualTo(10);
    }

    @Test
    @DisplayName("find min and max number in a list using reduce")
    void minMaxNumberUsingReduce() {
        var numbers = List.of(3, 2, 1);

        var maxNumber = numbers.stream()
                .reduce(Integer::max)
                .get();

        var minNumber = numbers.stream()
                .reduce(Integer::min)
                .get();

        System.out.println(maxNumber);
        System.out.println(minNumber);
        assertThat(maxNumber).isEqualTo(3);
        assertThat(minNumber).isEqualTo(1);
    }

    @Test
    @DisplayName("find sum of number in a list")
    void sumNumber() {
        // option 1
        int sum = IntStream.rangeClosed(1, 5)
                .sum();
        System.out.println(sum);

        // option 2
        OptionalInt reduce = IntStream.rangeClosed(1, 5)
                .reduce((a, b) -> a + b);
        System.out.println(reduce.getAsInt());

        // option 3
        var numbers = List.of(1, 2, 3, 4, 5);
        Optional<Integer> collectReduce = numbers.stream()
                .collect(Collectors.reducing((x, y) -> x + y));
        System.out.println(collectReduce.get());

        // option 4: works, but don't do this. A lambda that changes something outside the stream is easy to
        // get wrong, and map() may even be skipped when the result doesn't need it.
        AtomicInteger atomicInteger = new AtomicInteger();
        IntStream.rangeClosed(1, 5)
                .map(i -> atomicInteger.addAndGet(i))
                .boxed()
                .collect(Collectors.toList());
        System.out.println(atomicInteger.get());
        assertThat(sum).isEqualTo(15);
        assertThat(reduce.getAsInt()).isEqualTo(15);
        assertThat(collectReduce).contains(15);
        assertThat(atomicInteger.get()).isEqualTo(15);
    }

    @Test
    @DisplayName("find duplicate numbers in a list")
    void findDuplicateNumbers() {
        var numbers = List.of(1, 2, 2, 3, 4, 4, 5);
        var dupNumbers = new HashSet<>();

        var duplicateNumbers = numbers.stream()
                .filter(i -> !dupNumbers.add(i))
                .toList();
        System.out.println(duplicateNumbers);
        assertThat(duplicateNumbers).containsExactly(2, 4);
    }

    @Test
    @DisplayName("find missing number in a list")
    void findMissingNoInAList() {
        var numbers = List.of(2, 5, 8, 10);
        System.out.println("List of numbers : " + numbers);

        // find min and max
        Integer min = numbers.stream().min(Integer::compareTo).get();
        Integer max = numbers.stream().max(Integer::compareTo).get();

        // a set answers contains() in O(1), a list in O(N)
        var present = Set.copyOf(numbers);
        var missingNumbers = IntStream.rangeClosed(min, max)
                .filter(i -> !present.contains(i))
                .boxed()
                .collect(Collectors.toList());
        System.out.println("Missing numbers : " + missingNumbers);
        assertThat(missingNumbers).containsExactly(3, 4, 6, 7, 9);
    }

    @Test
    @DisplayName("find even and odd numbers in a list")
    void generateEvenOddNumbers() {
        var evenNumbers = IntStream.iterate(2, i -> i + 2)
                .limit(5)
                .boxed()
                .toList();


        var oddNumber = IntStream.iterate(1, i -> i + 2)
                .limit(5)
                .boxed()
                .toList();
        System.out.println("Even numbers : " + evenNumbers);
        System.out.println("Odd numbers : " + oddNumber);
        assertThat(evenNumbers).containsExactly(2, 4, 6, 8, 10);
        assertThat(oddNumber).containsExactly(1, 3, 5, 7, 9);
    }

    @Test
    @DisplayName("find second smallest and second largest number in a list")
    void secondSmallestLargest() {
        var numbers = List.of(4, 9, 1, 9, 7, 1);

        // without distinct() the second largest of 9, 9, 7 would be 9
        Optional<Integer> smallest = numbers.stream()
                .distinct()
                .sorted()
                .skip(1)
                .findFirst();

        Optional<Integer> largest = numbers.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .findFirst();
        assertThat(smallest).contains(4);
        assertThat(largest).contains(7);
    }

    @Test
    @DisplayName("reverse a list of int, and sort it")
    void reverseArrayOfInt() {
        var numbers = List.of(5, 1, 4);

        var reversed = numbers.reversed();
        var sorted = numbers.stream()
                .sorted()
                .toList();
        System.out.println(reversed);
        System.out.println(sorted);
        assertThat(reversed).containsExactly(4, 1, 5);
        assertThat(sorted).containsExactly(1, 4, 5);
    }

    @Test
    @DisplayName("find longest and shortest word in a list of string")
    void longAndShortWord() {
        var strings = List.of("Hi", "Hello", "HelloWorld", "Test", "Spring");

        Optional<String> longestWord = strings.stream()
                .reduce((a, b) -> a.length() > b.length() ? a : b);
        System.out.println(longestWord);
        assertThat(longestWord).contains("HelloWorld");
        
        Optional<String> shortestWord = strings.stream()
                .min(Comparator.comparingInt(String::length));
        System.out.println(shortestWord);
        assertThat(shortestWord).contains("Hi");
    }

    @Test
    @DisplayName("count even and odd numbers in a list")
    void countEvenOddNumbers() {
        var numbers = List.of(1, 2, 3, 4, 5, 6);
        // option 1: only the even numbers
        Long evenCount = numbers.stream()
                .reduce(0L, (count, a) -> a % 2 == 0 ? count + 1 : count, Long::sum);

        // option 2: both at once
        Map<Boolean, Long> result = numbers.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0, Collectors.counting()));

        System.out.println("Even Count : " + result.get(true));
        System.out.println("Odd Count : " + result.get(false));
        assertThat(evenCount).isEqualTo(3L);
        assertThat(result).containsEntry(true, 3L).containsEntry(false, 3L);
    }

    @Test
    @DisplayName("Flatten a List<List<Integer>> and find the top 3 distinct numbers in descending order")
    void flattenAndDistinctDescending() {
        List<List<Integer>> nestedNumbers = List.of(
                List.of(1, 2, 3, 4, 5),
                List.of(5, 4, 3, 2, 1),
                List.of(6, 7, 8, 9, 10),
                List.of(10, 9, 8, 7, 6)
        );

        List<Integer> sortedNumbers = nestedNumbers.stream()
                .flatMap(i -> i.stream())
                .distinct()
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .toList();

        System.out.println(sortedNumbers);
        assertThat(sortedNumbers).containsExactly(10, 9, 8);
    }

}