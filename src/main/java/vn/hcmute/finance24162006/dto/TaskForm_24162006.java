package vn.hcmute.finance24162006.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskPriority_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaskForm_24162006 {

    private Long taskId;

    @Size(max = 40, message = "Mã nhiệm vụ tối đa 40 ký tự")
    private String taskCode;

    @NotBlank(message = "Tiêu đề nhiệm vụ không được để trống")
    @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
    private String title;

    private String description;

    @NotNull(message = "Vui lòng nhập số tiền")
    @DecimalMin(value = "0.0", message = "Số tiền phải lớn hơn hoặc bằng 0")
    private BigDecimal amount = BigDecimal.ZERO;

    @NotNull(message = "Vui lòng chọn loại giao dịch")
    private FlowType_24162006 transactionType = FlowType_24162006.EXPENSE;

    @NotNull(message = "Vui lòng chọn trạng thái")
    private TaskStatus_24162006 status = TaskStatus_24162006.PENDING;

    @NotNull(message = "Vui lòng chọn mức độ ưu tiên")
    private TaskPriority_24162006 priority = TaskPriority_24162006.MEDIUM;

    @NotNull(message = "Vui lòng chọn ngày hạn")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate = LocalDate.now();

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate completedDate;

    @Size(max = 60, message = "Phương thức thanh toán tối đa 60 ký tự")
    private String paymentMethod;

    @Size(max = 255, message = "Ghi chú minh chứng tối đa 255 ký tự")
    private String proofNote;

    private String proofImagePath;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Long categoryId;

    private Long walletId;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public FlowType_24162006 getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(FlowType_24162006 transactionType) {
        this.transactionType = transactionType;
    }

    public TaskStatus_24162006 getStatus() {
        return status;
    }

    public void setStatus(TaskStatus_24162006 status) {
        this.status = status;
    }

    public TaskPriority_24162006 getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority_24162006 priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getProofNote() {
        return proofNote;
    }

    public void setProofNote(String proofNote) {
        this.proofNote = proofNote;
    }

    public String getProofImagePath() {
        return proofImagePath;
    }

    public void setProofImagePath(String proofImagePath) {
        this.proofImagePath = proofImagePath;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getWalletId() {
        return walletId;
    }

    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }
}
