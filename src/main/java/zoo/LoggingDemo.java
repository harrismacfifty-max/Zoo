package zoo;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import zoo.animal.Lion;
import zoo.animal.Salmon;
import zoo.animal.Snake;
import zoo.model.Aquarium;
import zoo.model.CatHouse;
import zoo.model.Terrarium;
import zoo.model.Zoo;

public class LoggingDemo {

  public static void main(String[] args) {
    setZooLogLevel(Level.INFO);

    Zoo zoo = createZoo();

    System.out.println("=== Log-Level INFO ===");
    zoo.summary();
    zoo.findEnclosureByName("Aquarium");
    zoo.findEnclosureByName("Nicht vorhanden");

    System.out.println();
    System.out.println("=== Log-Level FINE ===");
    setZooLogLevel(Level.FINE);

    zoo.getAllAnimals();
    zoo.getAllMammals();
    zoo.countAnimalsByType();
    zoo.getOvercrowdedEnclosures(1);
    zoo.summary();
  }

  private static Zoo createZoo() {
    Zoo zoo = new Zoo();

    Aquarium<Salmon> aquarium = new Aquarium<>("Aquarium");
    aquarium.add(new Salmon("Nemo"));
    aquarium.add(new Salmon("Marlin"));

    Terrarium<Snake> terrarium = new Terrarium<>("Terrarium");
    terrarium.add(new Snake("Kaa"));

    CatHouse<Lion> lionHouse = new CatHouse<>("Loewenhaus");
    lionHouse.add(new Lion("Simba"));
    lionHouse.add(new Lion("Nala"));

    zoo.addEnclosure(aquarium);
    zoo.addEnclosure(terrarium);
    zoo.addEnclosure(lionHouse);

    return zoo;
  }

  private static void setZooLogLevel(Level level) {
    Logger logger = Logger.getLogger(Zoo.LOGGER_NAME);

    logger.setUseParentHandlers(false);
    logger.setLevel(level);

    for (var handler : logger.getHandlers()) {
      logger.removeHandler(handler);
    }

    ConsoleHandler handler = new ConsoleHandler();
    handler.setLevel(level);

    logger.addHandler(handler);
  }
}