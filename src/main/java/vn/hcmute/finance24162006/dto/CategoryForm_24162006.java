package vn.hcmute.finance24162006.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.hcmute.finance24162006.entity.FlowType_24162006;

import java.math.BigDecimal;

public class CategoryForm_24162006 {

    private Long categoryId;

    @NotBlank(message = "Mã danh mục không được để trống")
    @Size(max = 30, message = "Mã danh mục tối đa 30 ký tự")
    private String categoryCode;

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự")
    private String categoryName;

    @NotNull(message = "Vui lòng chọn loại dòng tiền")
    private FlowType_24162006 flowType = FlowType_24162006.EXPENSE;

    @NotNull(message = "Vui lòng nhập định mức ngân sách")
    @DecimalMin(value = "0.0", message = "Định mức phải lớn hơn hoặc bằng 0")
    private BigDecimal budgetAllocation = BigDecimal.ZERO;

    @Size(max = 20, message = "Mã màu tối đa 20 ký tự")
    private String colorHex = "#0d9488";

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String description;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public FlowType_24162006 getFlowType() {
        return flowType;
    }

    public void setFlowType(FlowType_24162006 flowType) {
        this.flowType = flowType;
    }

    public BigDecimal getBudgetAllocation() {
        return budgetAllocation;
    }

    public void setBudgetAllocation(BigDecimal budgetAllocation) {
        this.budgetAllocation = budgetAllocation;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
