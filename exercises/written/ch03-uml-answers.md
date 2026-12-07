# Chapter 3 — UML Class Diagrams: exercise answers

Exercises from [§3.8 Exercises](../../03-relationships-between-classes.md#exercises).

## Question 1 — from UML to Java

Reading the diagram:

- `Account` is in italics, so it is **abstract**. Its `withdraw` is italic too,
  so that method is abstract.
- `balance` is marked `#`, so it is `protected` and the subclasses can use it.
- `ChequingAccount` and `SavingsAccount` have solid lines with hollow triangles
  pointing at `Account`, so they **extend** it.
- `SavingsAccount` also has a dashed line with a hollow triangle pointing at
  `InterestBearing`, so it **implements** that interface.

```java
abstract class Account {
    protected double balance;

    public Account(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        // ...
    }

    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;

    public ChequingAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        // ...
    }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;

    public SavingsAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        // ...
    }

    @Override
    public void addInterest() {
        // ...
    }
}
```

The diagram does not show this detail: `Account` has no no-argument
constructor, so each subclass needs its own constructor that calls
`super(balance)`. Otherwise the code would not compile.

## Question 2 — from Java to UML

The diagram is in
[plantuml/exercises/vehicles-uml-starter.puml](../../plantuml/exercises/vehicles-uml-starter.puml).
Open it in IntelliJ with the PlantUML Integration plugin to see it rendered.

How the diagram follows from the code:

| Code | Diagram |
|---|---|
| `interface Chargeable` | a box marked «interface» |
| `abstract class Vehicle`, `public abstract int maxSpeed()` | `Vehicle` and `maxSpeed()` in italics |
| `protected String make` | `# make : String` |
| `private int batteryLevel` | `- batteryLevel : int` |
| `Car extends Vehicle`, `ElectricCar extends Car` | two generalization arrows (solid line, hollow triangle) |
| `ElectricCar implements Chargeable` | one realization arrow (dashed line, hollow triangle) |

`ElectricCar` lists `maxSpeed()` again because it overrides it to return
250, and it lists `charge()` because it is the class that implements
`Chargeable`.
