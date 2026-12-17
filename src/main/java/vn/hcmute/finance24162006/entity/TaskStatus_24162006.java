package vn.hcmute.finance24162006.entity;

public enum TaskStatus_24162006 {
    PENDING("Chưa thực hiện", "bg-warning-subtle text-warning-emphasis"),
    IN_PROGRESS("Đang xử lý", "bg-info-subtle text-info-emphasis"),
    COMPLETED("Đã hoàn thành", "bg-success-subtle text-success-emphasis"),
    OVERDUE("Quá hạn", "bg-danger-subtle text-danger-emphasis");

    private final String label;
    private final String badgeClass;

    TaskStatus_24162006(String label, String badgeClass) {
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
