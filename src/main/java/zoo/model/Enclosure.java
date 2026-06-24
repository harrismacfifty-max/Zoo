package zoo.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import zoo.animal.Animal;

public class Enclosure<T extends Animal> {

  private final String name;
  private final Set<T> inhabitants = new LinkedHashSet<>();

  public Enclosure(String name) {
    this.name = Objects.requireNonNull(name, "name must not be null");
  }

  public String getName() {
    return name;
  }

  public boolean add(T animal) {
    Objects.requireNonNull(animal, "animal must not be null");

    return inhabitants.add(animal);
  }

  public boolean remove(T animal) {
    Objects.requireNonNull(animal, "animal must not be null");

    return inhabitants.remove(animal);
  }

  public List<T> getInhabitants() {
    return List.copyOf(inhabitants);
  }

  public int size() {
    return inhabitants.size();
  }

  public boolean contains(T animal) {
    Objects.requireNonNull(animal, "animal must not be null");

    return inhabitants.contains(animal);
  }
}