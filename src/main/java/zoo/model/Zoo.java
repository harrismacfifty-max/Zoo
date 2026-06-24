package zoo.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import zoo.animal.Animal;
import zoo.animal.Bird;
import zoo.animal.Fish;
import zoo.animal.Mammal;
import zoo.animal.Reptile;

public class Zoo {

  public static final String LOGGER_NAME = "zoo.model.Zoo";

  private static final Logger LOGGER = Logger.getLogger(LOGGER_NAME);

  private final List<Enclosure<? extends Animal>> enclosures = new ArrayList<>();

  public boolean addEnclosure(Enclosure<? extends Animal> enclosure) {
    Objects.requireNonNull(enclosure, "enclosure must not be null");

    LOGGER.info(() -> "addEnclosure called with enclosure=" + enclosure.getName());

    if (findEnclosureByName(enclosure.getName()) != null) {
      LOGGER.warning(() -> "Enclosure with name '" + enclosure.getName() + "' already exists");
      return false;
    }

    boolean added = enclosures.add(enclosure);

    logSevereIfInconsistent();
    LOGGER.fine(this::stateSummary);

    return added;
  }

  public List<Enclosure<? extends Animal>> getEnclosures() {
    LOGGER.info("getEnclosures called");

    List<Enclosure<? extends Animal>> result = List.copyOf(enclosures);

    logSevereIfInconsistent();
    LOGGER.fine(this::stateSummary);

    return result;
  }

  public Enclosure<? extends Animal> findEnclosureByName(String name) {
    Objects.requireNonNull(name, "name must not be null");

    LOGGER.info(() -> "findEnclosureByName called with name=" + name);

    Enclosure<? extends Animal> result =
        enclosures.stream()
            .filter(enclosure -> enclosure.getName().equals(name))
            .findFirst()
            .orElse(null);

    if (result == null) {
      LOGGER.warning(() -> "No enclosure found with name='" + name + "'");
    }

    logSevereIfInconsistent();
    LOGGER.fine(this::stateSummary);

    return result;
  }

  public List<Animal> getAllAnimals() {
    LOGGER.info("getAllAnimals called");

    List<Animal> result = animals().toList();

    logSevereIfInconsistent();
    LOGGER.fine(this::stateSummary);

    return result;
  }

  public List<Mammal> getAllMammals() {
    LOGGER.info("getAllMammals called");

    List<Mammal> result =
        animals().filter(Mammal.class::isInstance).map(Mammal.class::cast).toList();

    logSevereIfInconsistent();
    LOGGER.fine(this::stateSummary);

    return result;
  }

  public List<Animal> getAnimalsByPredicate(Predicate<Animal> predicate) {
    Objects.requireNonNull(predicate, "predicate must not be null");

    LOGGER.info(() -> "getAnimalsByPredicate called with predicate=" + predicate);

    List<Animal> result = animals().filter(predicate).toList();

    logSevereIfInconsistent();
    LOGGER.fine(() -> stateSummary() + ", matching animals=" + result.size());

    return result;
  }

  public Map<Class<? extends Animal>, Long> countAnimalsByType() {
    LOGGER.info("countAnimalsByType called");

    Map<Class<? extends Animal>, Long> result =
        animals().collect(Collectors.groupingBy(Zoo::animalType, Collectors.counting()));

    logSevereIfInconsistent();
    LOGGER.fine(() -> stateSummary() + ", counted types=" + result.size());

    return result;
  }

  public List<Enclosure<? extends Animal>> getOvercrowdedEnclosures(int maxAnimals) {
    LOGGER.info(() -> "getOvercrowdedEnclosures called with maxAnimals=" + maxAnimals);

    if (maxAnimals < 0) {
      LOGGER.severe(() -> "Invalid maxAnimals value: " + maxAnimals);
      throw new IllegalArgumentException("maxAnimals must not be negative");
    }

    List<Enclosure<? extends Animal>> result =
        enclosures.stream()
            .filter(enclosure -> enclosure.getInhabitants().size() > maxAnimals)
            .toList();

    logSevereIfInconsistent();
    LOGGER.fine(() -> stateSummary() + ", overcrowded enclosures=" + result.size());

    return result;
  }

  public String summary() {
    LOGGER.info("summary called");

    List<Animal> allAnimals = animals().toList();

    String result =
        "Zoo mit "
            + enclosures.size()
            + " Gehegen und "
            + allAnimals.size()
            + " Tieren: "
            + categorySummary(allAnimals);

    logSevereIfInconsistent();
    LOGGER.fine(() -> "summary result: " + result);

    return result;
  }

  private Stream<Animal> animals() {
    return enclosures.stream()
        .flatMap(enclosure -> enclosure.getInhabitants().stream().map(Animal.class::cast));
  }

  private long animalCount() {
    return enclosures.stream().mapToLong(enclosure -> enclosure.getInhabitants().size()).sum();
  }

  private String stateSummary() {
    return "Zoo state: enclosures=" + enclosures.size() + ", animals=" + animalCount();
  }

  private void logSevereIfInconsistent() {
    Set<String> names = new HashSet<>();

    boolean hasDuplicateNames =
        enclosures.stream().map(Enclosure::getName).anyMatch(name -> !names.add(name));

    if (hasDuplicateNames) {
      LOGGER.severe("Zoo state is inconsistent: duplicate enclosure names detected");
    }

    boolean hasNullEnclosure = enclosures.stream().anyMatch(Objects::isNull);

    if (hasNullEnclosure) {
      LOGGER.severe("Zoo state is inconsistent: null enclosure detected");
    }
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