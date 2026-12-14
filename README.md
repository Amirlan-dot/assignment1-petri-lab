# Petri Lab: Grow Your First Colony

OOP (Java), Assignment 1. Author: Amirlan Kurmanali.

## 1. What the program does

The program simulates a small colony of microbes in a Petri dish. A `Microbe` eats, burns energy every tick, divides into two when it has enough energy and dies when its energy reaches 0. A `PetriDish` keeps the microbes in a plain array and moves time forward one tick at a time: every microbe lives, then every microbe tries to divide, and the daughters are added to the end of the array. Every class protects its own data, so invalid values are replaced by defaults or rejected and never crash the program.

## 2. How to compile and run

Java 17 or newer. From the project folder:

```
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

In IntelliJ IDEA: open the folder, mark `src` as Sources Root, then right-click `Main.java` or `PetriTests.java` and choose Run.

## 3. Screenshots

Output of `Main` (validation, 10 ticks with a report after each, divisions on ticks 1 and 3, the death of the yeast Bruno on tick 9, `removeDead()`, the final dish, the strongest microbe and the average energy):

![Main output](docs/screenshots/main_output.png)

Output of `PetriTests` (37 checks, 0 failed):

![Tests passing](docs/screenshots/tests_passing.png)

Class diagram:

![Class diagram](docs/classes.png)

## 4. Questions

**Why is there no setter for species, energy and generation?**
Species is `final`: a microbe is born as one species and never turns into another. Energy must change only by the microbe's own rules (`eat`, `live`, `divide`). A public `setEnergy` would let any code write `m.setEnergy(999)` and skip the limit of 100 and the rule that a microbe dies at 0. Generation is set once at birth by `divide()`. If anyone could change it, the family tree in the names (`Bob-g2`, `Bob-g2-g3`) would not match the data.

**Why does `tick()` save `before`, even though a daughter (energy 50 or less) could not divide in its first tick anyway?**
`before` fixes the list of microbes that take part in this tick. During the divide loop `count` grows, so a loop up to `count` would also visit the new daughters. Today that gives the same result only by luck, because a daughter's energy is too low to divide. The rule "daughters start living from the next tick" should not depend on that luck. If the divide threshold or the energy split ever changes, a loop up to `count` would let daughters divide in the same tick and the colony would grow too fast. With `before` the rule is written in the code itself.

**A bug I met and how I fixed it.**
My first `eat()` did `energy += food` and then cut the value to 100. The test `huge food does not overflow` failed: `eat(Integer.MAX_VALUE)` made `energy + food` overflow into a negative number, so the cap never happened. I fixed it by comparing the food with the free space first: if `food >= 100 - energy`, energy becomes 100, otherwise the food is added. The fix is a separate commit in the history.

## 5. AI use

The teacher allowed us to use AI for this assignment. I used Claude (Anthropic) to write the code of all four classes, the tests, the class diagram and this README, and to explain the rules of the assignment. I kept the conversation with the prompts and can show it.
