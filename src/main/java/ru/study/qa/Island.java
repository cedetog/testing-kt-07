package ru.study.qa;

public final class Island {
    private final int plantCapacity;
    private int plants;
    private int rabbits;
    private int foxes;
    private int day;

    public Island(int plantCapacity, int plants, int rabbits, int foxes) {
        if (plantCapacity < 1 || plants < 0 || plants > plantCapacity || rabbits < 0 || foxes < 0) {
            throw new IllegalArgumentException("Invalid initial population");
        }
        this.plantCapacity = plantCapacity;
        this.plants = plants;
        this.rabbits = rabbits;
        this.foxes = foxes;
    }

    public Snapshot advance(int growth) {
        if (growth < 0) {
            throw new IllegalArgumentException("Growth must be non-negative");
        }
        int availablePlants = plants + Math.min(growth, plantCapacity - plants);
        int fedRabbits = Math.min(rabbits, availablePlants);
        int fedFoxes = Math.min(foxes, fedRabbits);
        plants = availablePlants - fedRabbits;
        rabbits = fedRabbits - fedFoxes;
        foxes = fedFoxes;
        day++;
        return snapshot();
    }

    public Snapshot snapshot() {
        return new Snapshot(day, plants, rabbits, foxes);
    }

    public record Snapshot(int day, int plants, int rabbits, int foxes) {}
}
