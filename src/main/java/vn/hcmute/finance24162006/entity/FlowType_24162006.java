package vn.hcmute.finance24162006.entity;

public enum FlowType_24162006 {
    INCOME("Thu nhập", "bg-success-subtle text-success-emphasis"),
    EXPENSE("Chi tiêu", "bg-danger-subtle text-danger-emphasis");

    private final String label;
    private final String badgeClass;

    FlowType_24162006(String label, String badgeClass) {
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
