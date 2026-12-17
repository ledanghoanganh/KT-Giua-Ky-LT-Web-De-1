package vn.hcmute.finance24162006.entity;

public enum TaskPriority_24162006 {
    LOW("Thấp", "bg-secondary-subtle text-secondary-emphasis"),
    MEDIUM("Trung bình", "bg-primary-subtle text-primary-emphasis"),
    HIGH("Cao", "bg-danger-subtle text-danger-emphasis");

    private final String label;
    private final String badgeClass;

    TaskPriority_24162006(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
