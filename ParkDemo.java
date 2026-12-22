package study.park;
import study.park.species.*;
import java.util.*;
public class ParkDemo {
    public static void main(String[] args) {
        Map<String, Creature> enclosures = new LinkedHashMap<>();
        enclosures.put("Вольер 1", new Elephant("Топа")); enclosures.put("Вольер 2", new Turtle("Тортилла"));
        enclosures.forEach((place, animal) -> System.out.println(place + ": " + animal.tag() + "; " + animal.habitat() + "; " + animal.act()));
    }
}
