/**
 * A Petri dish holds microbes in an array and moves time forward one tick at a time.
 * The first count cells of slots hold microbes, the rest are null.
 */
public class PetriDish {
    private final String label;
    private final Microbe[] slots;
    private int count;
    private int tickNumber;

    public PetriDish(String label, int capacity) {
        if (label == null || label.isBlank()) {
            this.label = "dish";
        } else {
            this.label = label;
        }

        if (capacity >= 1 && capacity <= 100) {
            this.slots = new Microbe[capacity];
        } else {
            this.slots = new Microbe[10];
        }

        this.count = 0;
        this.tickNumber = 0;
    }

    public String getLabel() {
        return label;
    }

    public int getCount() {
        return count;
    }

    public int getTickNumber() {
        return tickNumber;
    }

    public int getCapacity() {
        return slots.length;
    }

    public boolean add(Microbe m) {
        if (m == null || count == slots.length) {
            return false;
        }
        slots[count] = m;
        count++;
        return true;
    }

    public Microbe get(int index) {
        if (index >= 0 && index < count) {
            return slots[index];
        }
        return null;
    }

    public void feedAll(int portion) {
        for (int i = 0; i < count; i++) {
            slots[i].eat(portion);
        }
    }

    public int tick() {
        // 1. time moves forward
        tickNumber++;

        // 2. only the microbes that were here before this tick live
        int before = count;
        for (int i = 0; i < before; i++) {
            slots[i].live();
        }

        // 3. the same microbes try to divide; daughters go to the end of the array
        int added = 0;
        for (int i = 0; i < before; i++) {
            Microbe daughter = slots[i].divide();
            if (daughter != null && add(daughter)) {
                added++;
            }
            // if the dish is full the daughter is lost, the parent has already given half its energy
        }

        // 4. how many daughters were added
        return added;
    }

    public int countAlive() {
        int alive = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                alive++;
            }
        }
        return alive;
    }

    public Microbe strongest() {
        Microbe best = null;
        for (int i = 0; i < count; i++) {
            Microbe m = slots[i];
            // strictly greater, so the first one wins on a tie
            if (m.isAlive() && (best == null || m.getEnergy() > best.getEnergy())) {
                best = m;
            }
        }
        return best;
    }

    public double averageEnergy() {
        int alive = 0;
        int sum = 0;
        for (int i = 0; i < count; i++) {
            if (slots[i].isAlive()) {
                sum += slots[i].getEnergy();
                alive++;
            }
        }
        if (alive == 0) {
            return 0.0;
        }
        return (double) sum / alive;
    }

    public int removeDead() {
        int write = 0;
        for (int read = 0; read < count; read++) {
            if (slots[read].isAlive()) {
                slots[write] = slots[read];
                write++;
            }
        }
        int removed = count - write;
        for (int i = write; i < count; i++) {
            slots[i] = null;
        }
        count = write;
        return removed;
    }

    public void printReport() {
        System.out.println("--- " + label + " | tick " + tickNumber + " | " + countAlive() + " alive / "
                + count + " in dish (capacity " + slots.length + ") ---");
        for (int i = 0; i < count; i++) {
            System.out.println("  " + slots[i]);
        }
    }

    @Override
    public String toString() {
        return String.format("%s: %d/%d microbes, %d alive, avg energy %.1f",
                label, count, slots.length, countAlive(), averageEnergy());
    }
}
