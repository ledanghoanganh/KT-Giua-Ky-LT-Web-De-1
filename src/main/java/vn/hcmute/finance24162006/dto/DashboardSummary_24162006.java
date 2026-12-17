package vn.hcmute.finance24162006.dto;

import vn.hcmute.finance24162006.entity.Task_24162006;

import java.math.BigDecimal;
import java.util.List;

public class DashboardSummary_24162006 {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private BigDecimal totalWalletBalance;
    private BigDecimal monthlyBudgetLimit;
    private int budgetUsagePercent;
    private long totalTasks;
    private long completedTasks;
    private long pendingTasks;
    private long inProgressTasks;
    private long overdueTasks;
    private long tasksWithProofCount;
    private List<CategoryStat_24162006> categoryStats;
    private List<CategoryStat_24162006> expenseCategoryStats;
    private List<WalletSummary_24162006> walletSummaries;
    private List<Task_24162006> filteredTasks;

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public BigDecimal getNetBalance() {
        return netBalance;
    }

    public void setNetBalance(BigDecimal netBalance) {
        this.netBalance = netBalance;
    }

    public BigDecimal getTotalWalletBalance() {
        return totalWalletBalance;
    }

    public void setTotalWalletBalance(BigDecimal totalWalletBalance) {
        this.totalWalletBalance = totalWalletBalance;
    }

    public BigDecimal getMonthlyBudgetLimit() {
        return monthlyBudgetLimit;
    }

    public void setMonthlyBudgetLimit(BigDecimal monthlyBudgetLimit) {
        this.monthlyBudgetLimit = monthlyBudgetLimit;
    }

    public int getBudgetUsagePercent() {
        return budgetUsagePercent;
    }

    public void setBudgetUsagePercent(int budgetUsagePercent) {
        this.budgetUsagePercent = budgetUsagePercent;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(long completedTasks) {
        this.completedTasks = completedTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(long pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public long getInProgressTasks() {
        return inProgressTasks;
    }

    public void setInProgressTasks(long inProgressTasks) {
        this.inProgressTasks = inProgressTasks;
    }

    public long getOverdueTasks() {
        return overdueTasks;
    }

    public void setOverdueTasks(long overdueTasks) {
        this.overdueTasks = overdueTasks;
    }

    public long getTasksWithProofCount() {
        return tasksWithProofCount;
    }

    public void setTasksWithProofCount(long tasksWithProofCount) {
        this.tasksWithProofCount = tasksWithProofCount;
    }

    public List<CategoryStat_24162006> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(List<CategoryStat_24162006> categoryStats) {
        this.categoryStats = categoryStats;
    }

    public List<CategoryStat_24162006> getExpenseCategoryStats() {
        return expenseCategoryStats;
    }

    public void setExpenseCategoryStats(List<CategoryStat_24162006> expenseCategoryStats) {
        this.expenseCategoryStats = expenseCategoryStats;
    }

    public List<WalletSummary_24162006> getWalletSummaries() {
        return walletSummaries;
    }

    public void setWalletSummaries(List<WalletSummary_24162006> walletSummaries) {
        this.walletSummaries = walletSummaries;
    }

    public List<Task_24162006> getFilteredTasks() {
        return filteredTasks;
    }

    public void setFilteredTasks(List<Task_24162006> filteredTasks) {
        this.filteredTasks = filteredTasks;
    }
}
