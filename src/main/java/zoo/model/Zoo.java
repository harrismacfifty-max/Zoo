package zoo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import zoo.animal.Animal;
import zoo.animal.Bird;
import zoo.animal.Fish;
import zoo.animal.Mammal;
import zoo.animal.Reptile;

public class Zoo {

  private final List<Enclosure<? extends Animal>> enclosures = new ArrayList<>();

  public boolean addEnclosure(Enclosure<? extends Animal> enclosure) {
    Objects.requireNonNull(enclosure, "enclosure must not be null");

    if (findEnclosureByName(enclosure.getName()) != null) {
      return false;
    }

    return enclosures.add(enclosure);
  }

  public List<Enclosure<? extends Animal>> getEnclosures() {
    return List.copyOf(enclosures);
  }

  public Enclosure<? extends Animal> findEnclosureByName(String name) {
    Objects.requireNonNull(name, "name must not be null");

    return enclosures.stream()
        .filter(enclosure -> enclosure.getName().equals(name))
        .findFirst()
        .orElse(null);
  }

  public List<Animal> getAllAnimals() {
    return animals().toList();
  }

  public List<Mammal> getAllMammals() {
    return animals().filter(Mammal.class::isInstance).map(Mammal.class::cast).toList();
  }

  public List<Animal> getAnimalsByPredicate(Predicate<Animal> predicate) {
    Objects.requireNonNull(predicate, "predicate must not be null");

    return animals().filter(predicate).toList();
  }

  public Map<Class<? extends Animal>, Long> countAnimalsByType() {
    return animals().collect(Collectors.groupingBy(Zoo::animalType, Collectors.counting()));
  }

  public List<Enclosure<? extends Animal>> getOvercrowdedEnclosures(int maxAnimals) {
    if (maxAnimals < 0) {
      throw new IllegalArgumentException("maxAnimals must not be negative");
    }

    return enclosures.stream()
        .filter(enclosure -> enclosure.getInhabitants().size() > maxAnimals)
        .toList();
  }

  public String summary() {
    List<Animal> allAnimals = getAllAnimals();

    return "Zoo mit "
        + enclosures.size()
        + " Gehegen und "
        + allAnimals.size()
        + " Tieren: "
        + categorySummary(allAnimals);
  }

  private Stream<Animal> animals() {
    return enclosures.stream()
        .flatMap(enclosure -> enclosure.getInhabitants().stream().map(Animal.class::cast));
  }

  private static Class<? extends Animal> animalType(Animal animal) {
    return animal.getClass().asSubclass(Animal.class);
  }

  private static String categorySummary(List<Animal> animals) {
    Map<String, Long> counts =
        animals.stream().collect(Collectors.groupingBy(Zoo::categoryName, Collectors.counting()));

    String summary =
        List.of("Mammals", "Birds", "Fish", "Reptiles", "Other Animals").stream()
            .filter(category -> counts.getOrDefault(category, 0L) > 0)
            .map(category -> counts.get(category) + " " + category)
            .collect(Collectors.joining(", "));

    if (summary.isBlank()) {
      return "keine Tiere";
    }

    return summary;
  }

  private static String categoryName(Animal animal) {
    if (animal instanceof Mammal) {
      return "Mammals";
    }

    if (animal instanceof Bird) {
      return "Birds";
    }

    if (animal instanceof Fish) {
      return "Fish";
    }

    if (animal instanceof Reptile) {
      return "Reptiles";
    }

    return "Other Animals";
  }
}