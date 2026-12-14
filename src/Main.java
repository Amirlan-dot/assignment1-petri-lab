/**
 * Grows a small colony: shows validation, feeding, division, death and cleanup.
 */
public class Main {
    public static void main(String[] args) {
        // a microbe with invalid values: every bad value is replaced by its default
        Microbe broken = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + broken);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);
        dish.add(new Microbe("Amirlan", "E.coli", 70, 1.0));
        dish.add(new Microbe("Bob", "E.coli", 90, 1.0));
        dish.add(new Microbe("Tiny", "E.coli", 40, 0.5));
        dish.add(new Microbe("Bruno", "Yeast", 60, 4.0));
        dish.add(new Microbe("Sporus", "Yeast", 85, 2.0));
        dish.add(broken); // it may go into the dish, but it is not one of the 5

        dish.printReport();

        for (int t = 1; t <= 10; t++) {
            String food = "no food";
            if (t <= 3) {
                dish.feedAll(15);
                food = "fed 15";
            }
            int daughters = dish.tick();
            System.out.println();
            System.out.println("Tick " + dish.getTickNumber() + ": " + food + ", daughters added: " + daughters);
            dish.printReport();

            if (t % 3 == 0) {
                int removed = dish.removeDead();
                System.out.println("removeDead(): " + removed + " removed");
            }
        }

        int removed = dish.removeDead();
        System.out.println();
        System.out.println("Final removeDead(): " + removed + " removed");
        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
