/**
 * One microbe in a Petri dish. It eats, burns energy, divides and dies.
 * All fields are private: the microbe changes its own data only by its own rules.
 */
public class Microbe {
    private String name;
    private final String species;
    private int energy;
    private double size;
    private int generation;
    private boolean alive;

    public Microbe(String name, String species, int energy, double size) {
        if (name == null || name.isBlank()) {
            this.name = "microbe";
        } else {
            this.name = name;
        }

        if (species == null || species.isBlank()) {
            this.species = "unknown";
        } else {
            this.species = species;
        }

        if (energy >= 0 && energy <= 100) {
            this.energy = energy;
        } else {
            this.energy = 50;
        }

        // this form of the check also rejects Double.NaN
        if (size >= 0.5 && size <= 10.0) {
            this.size = size;
        } else {
            this.size = 1.0;
        }

        this.generation = 1;
        this.alive = true;
    }

    public Microbe(String name, String species) {
        this(name, species, 50, 1.0);
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getEnergy() {
        return energy;
    }

    public double getSize() {
        return size;
    }

    public int getGeneration() {
        return generation;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name;
        return true;
    }

    public boolean setSize(double size) {
        if (!(size >= 0.5 && size <= 10.0)) {
            return false;
        }
        this.size = size;
        return true;
    }

    public boolean eat(int food) {
        if (!alive || food <= 0) {
            return false;
        }
        // compare with the free space first: energy + food could overflow for a huge food
        if (food >= 100 - energy) {
            energy = 100;
        } else {
            energy += food;
        }
        return true;
    }

    public int metabolism() {
        return (int) Math.ceil(size * 3);
    }

    public void live() {
        if (!alive) {
            return;
        }
        energy -= metabolism();
        if (energy <= 0) {
            energy = 0;
            alive = false;
        }
    }

    public boolean canDivide() {
        return alive && energy >= 80;
    }

    public Microbe divide() {
        if (!canDivide()) {
            return null;
        }
        energy = energy / 2;
        Microbe daughter = new Microbe(name + "-g" + (generation + 1), species, energy, size);
        // code inside the class may use the private fields of another Microbe
        daughter.generation = generation + 1;
        return daughter;
    }

    @Override
    public String toString() {
        return String.format("%-14s %-12s gen %d | energy %3d | size %4.1f | %s",
                name, species, generation, energy, size, alive ? "alive" : "dead");
    }
}
