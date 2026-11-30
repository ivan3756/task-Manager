
package ru.taskmanager.model;

public enum Priority {
    LOW("Низкий", 1),
    MEDIUM("Средний", 2),
    HIGH("Высокий", 3),
    CRITICAL("Критический", 4);

    private final String displayName;
    private final int weight;

    Priority(String displayName, int weight) {
        this.displayName = displayName;
        this.weight = weight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isUrgent() {
        return this == HIGH || this == CRITICAL;
    }

    public static Priority fromWeight(int weight) {
        for (Priority priority : values()) {
            if (priority.weight == weight) {
                return priority;
            }
        }
        throw new IllegalArgumentException(
            "Неизвестный вес приоритета: " + weight
        );
    }

    @Override
    public String toString() {
        return displayName;
    }
}
