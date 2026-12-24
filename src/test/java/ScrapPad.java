import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class ScrapPad {

    void main() {
        avg();
        caseChange();
        firstTenOddNumbers();
        removeDup();
        listStartsWith();
        sortStrings();
    }

    private static void avg() {
        double average = IntStream.rangeClosed(1, 10).average().getAsDouble();
        System.out.println(average);
    }

    private static void caseChange() {
        var strings = List.of("apple", "orange", "mango");
        List<String> upperCase = strings.stream().map(String::toUpperCase).toList();
        System.out.println(upperCase);
    }

    private static void firstTenOddNumbers() {
        IntStream.iterate(1, n -> n + 2)
                .limit(10)
                .forEach(System.out::println);
    }

    private static void removeDup() {
        IntStream.generate(() -> (int) (Math.random() * 100)) // random range should be within 100
                .limit(5)
                .distinct()
                .forEach(System.out::println);
    }

    private static void listStartsWith() {
        var list = List.of("Red", "Rose", "Mat", "Ring");

        list.stream().filter(i -> i.startsWith("R")).forEach(System.out::println);
    }

    private static void sortStrings() {
        var list = List.of("Test", "Mat", "Apple", "Zebra");

        list.stream().sorted().forEach(System.out::println);
        list.stream().sorted(String::compareTo).forEach(System.out::println);
        list.stream().sorted(Comparator.reverseOrder()).forEach(System.out::println);
    }
}
