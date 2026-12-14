/**
 * Simple tests without a framework: normal, boundary and invalid cases.
 */
public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else           { failed++; System.out.println("FAIL  " + name); }
    }

    public static void main(String[] args) {
        normalCases();
        boundaryCases();
        invalidCases();
        System.out.println();
        System.out.println("passed " + passed + ", failed " + failed);
    }

    private static void normalCases() {
        System.out.println("== normal ==");

        Microbe m = new Microbe("Bob", "E.coli", 60, 2.0);
        check("constructor keeps valid values",
                m.getName().equals("Bob") && m.getSpecies().equals("E.coli")
                        && m.getEnergy() == 60 && m.getSize() == 2.0
                        && m.getGeneration() == 1 && m.isAlive());

        Microbe s = new Microbe("Short", "Yeast");
        check("short constructor gives energy 50 and size 1.0",
                s.getEnergy() == 50 && s.getSize() == 1.0);

        check("eat adds food", m.eat(10) && m.getEnergy() == 70);

        check("metabolism of size 1.5 is 5", new Microbe("a", "b", 50, 1.5).metabolism() == 5);

        Microbe l = new Microbe("Liver", "E.coli", 50, 2.0);
        l.live();
        check("live burns metabolism (50 - 6 = 44)", l.getEnergy() == 44 && l.isAlive());

        Microbe parent = new Microbe("Bob", "E.coli", 90, 1.0);
        Microbe daughter = parent.divide();
        check("divide: Bob keeps 45, daughter Bob-g2 has 45 and generation 2",
                parent.getEnergy() == 45 && daughter != null
                        && daughter.getName().equals("Bob-g2") && daughter.getEnergy() == 45
                        && daughter.getGeneration() == 2 && daughter.getSpecies().equals("E.coli")
                        && daughter.getSize() == 1.0);

        check("setName changes the name", m.setName("Robert") && m.getName().equals("Robert"));

        PetriDish dish = new PetriDish("Dish A", 5);
        Microbe a = new Microbe("A", "E.coli", 90, 1.0);
        Microbe b = new Microbe("B", "Yeast", 30, 1.0);
        check("add puts microbes in order", dish.add(a) && dish.add(b)
                && dish.getCount() == 2 && dish.get(0) == a && dish.get(1) == b);

        int added = dish.tick();
        check("tick: tickNumber 1, one daughter added at the end",
                dish.getTickNumber() == 1 && added == 1 && dish.getCount() == 3
                        && dish.get(2).getName().equals("A-g2"));
        check("tick: daughter did not live in its first tick (energy 43)",
                dish.get(2).getEnergy() == 43 && a.getEnergy() == 43);

        check("strongest and averageEnergy", dish.strongest() == a
                && Math.abs(dish.averageEnergy() - (43 + 27 + 43) / 3.0) < 1e-9);

        check("toString of the dish", dish.toString().equals(
                String.format("Dish A: 3/5 microbes, 3 alive, avg energy %.1f", (43 + 27 + 43) / 3.0)));
    }

    private static void boundaryCases() {
        System.out.println("== boundary ==");

        Microbe full = new Microbe("Full", "E.coli", 95, 1.0);
        check("energy is capped at 100", full.eat(20) && full.getEnergy() == 100);

        Microbe huge = new Microbe("Huge", "E.coli", 50, 1.0);
        check("huge food does not overflow", huge.eat(Integer.MAX_VALUE) && huge.getEnergy() == 100);

        Microbe zero = new Microbe("Zero", "E.coli", 0, 1.0);
        check("energy 0 is valid and alive until first live()", zero.getEnergy() == 0 && zero.isAlive());
        zero.live();
        check("after live() energy stays 0 and the microbe is dead", zero.getEnergy() == 0 && !zero.isAlive());

        check("energy 100 and size 0.5 / 10.0 are accepted",
                new Microbe("a", "b", 100, 0.5).getSize() == 0.5
                        && new Microbe("a", "b", 100, 10.0).getSize() == 10.0
                        && new Microbe("a", "b", 100, 10.0).getEnergy() == 100);

        check("canDivide at exactly 80, not at 79",
                new Microbe("a", "b", 80, 1.0).canDivide() && !new Microbe("a", "b", 79, 1.0).canDivide());

        Microbe odd = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddChild = odd.divide();
        check("divide 81: both get 40", odd.getEnergy() == 40 && oddChild.getEnergy() == 40);

        check("metabolism of size 10.0 is 30", new Microbe("a", "b", 50, 10.0).metabolism() == 30);

        PetriDish one = new PetriDish("One", 1);
        check("capacity 1: second add is refused", one.add(new Microbe("x", "y"))
                && !one.add(new Microbe("z", "y")) && one.getCount() == 1);

        PetriDish fullDish = new PetriDish("Full", 1);
        Microbe big = new Microbe("Big", "E.coli", 99, 1.0);
        fullDish.add(big);
        check("full dish: daughter is lost but parent gave half its energy",
                fullDish.tick() == 0 && fullDish.getCount() == 1 && big.getEnergy() == 48);

        PetriDish order = new PetriDish("Order", 5);
        Microbe p = new Microbe("P", "E.coli", 50, 1.0);
        Microbe q = new Microbe("Q", "E.coli", 0, 1.0);
        Microbe r = new Microbe("R", "E.coli", 50, 1.0);
        Microbe w = new Microbe("W", "E.coli", 1, 1.0);
        order.add(p); order.add(q); order.add(r); order.add(w);
        order.tick(); // q and w die
        check("removeDead keeps order and leaves no gaps",
                order.removeDead() == 2 && order.getCount() == 2
                        && order.get(0) == p && order.get(1) == r && order.get(2) == null);

        PetriDish tie = new PetriDish("Tie", 3);
        Microbe first = new Microbe("First", "E.coli", 70, 1.0);
        tie.add(first);
        tie.add(new Microbe("Second", "E.coli", 70, 1.0));
        check("strongest: first one wins on a tie", tie.strongest() == first);
    }

    private static void invalidCases() {
        System.out.println("== invalid ==");

        Microbe bad = new Microbe("", "  ", 500, -3);
        check("blank name and species get defaults",
                bad.getName().equals("microbe") && bad.getSpecies().equals("unknown"));
        check("energy 500 -> 50 and size -3 -> 1.0", bad.getEnergy() == 50 && bad.getSize() == 1.0);

        Microbe nulls = new Microbe(null, null, -1, Double.NaN);
        check("null name/species, energy -1 and NaN size get defaults",
                nulls.getName().equals("microbe") && nulls.getSpecies().equals("unknown")
                        && nulls.getEnergy() == 50 && nulls.getSize() == 1.0);

        Microbe m = new Microbe("Bob", "E.coli", 60, 2.0);
        check("setName(null) and setName(\"   \") are refused",
                !m.setName(null) && !m.setName("   ") && m.getName().equals("Bob"));
        check("setSize outside 0.5-10.0 or NaN is refused",
                !m.setSize(0.4) && !m.setSize(10.1) && !m.setSize(Double.NaN) && m.getSize() == 2.0);

        check("eat(0) and eat(-5) are refused", !m.eat(0) && !m.eat(-5) && m.getEnergy() == 60);

        Microbe dead = new Microbe("Dead", "E.coli", 1, 1.0);
        dead.live();
        check("a dead microbe cannot eat or divide", !dead.isAlive() && !dead.eat(50)
                && dead.getEnergy() == 0 && dead.divide() == null);

        check("divide below 80 returns null", new Microbe("a", "b", 79, 1.0).divide() == null);

        PetriDish d = new PetriDish(null, 0);
        check("null label -> dish and capacity 0 -> 10",
                d.getLabel().equals("dish") && d.getCapacity() == 10);
        check("capacity 101 -> 10", new PetriDish("x", 101).getCapacity() == 10);

        check("add(null) is refused", !d.add(null) && d.getCount() == 0);
        check("get out of range returns null", d.get(-1) == null && d.get(0) == null);
        check("empty dish: strongest null, average 0.0",
                d.strongest() == null && d.averageEnergy() == 0.0);
    }
}
