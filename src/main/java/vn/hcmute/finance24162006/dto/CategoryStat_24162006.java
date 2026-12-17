package vn.hcmute.finance24162006.dto;

import vn.hcmute.finance24162006.entity.FlowType_24162006;

import java.math.BigDecimal;

public class CategoryStat_24162006 {

    private Long categoryId;
    private String categoryName;
    private FlowType_24162006 flowType;
    private String colorHex;
    private long taskCount;
    private BigDecimal totalAmount;
    private BigDecimal budgetAllocation;
    private int usagePercent;

    public CategoryStat_24162006(Long categoryId, String categoryName, FlowType_24162006 flowType,
                                 String colorHex, long taskCount, BigDecimal totalAmount,
                                 BigDecimal budgetAllocation, int usagePercent) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.flowType = flowType;
        this.colorHex = colorHex;
        this.taskCount = taskCount;
        this.totalAmount = totalAmount;
        this.budgetAllocation = budgetAllocation;
        this.usagePercent = usagePercent;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public FlowType_24162006 getFlowType() {
        return flowType;
    }

    public String getColorHex() {
        return colorHex;
    }

    public long getTaskCount() {
        return taskCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getBudgetAllocation() {
        return budgetAllocation;
    }

    public int getUsagePercent() {
        return usagePercent;
    }
}
