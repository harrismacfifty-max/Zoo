package zoo.animal;

public sealed interface Animal permits Mammal, Fish, Reptile, Bird, Sponge, Coral {

  String name();
}
