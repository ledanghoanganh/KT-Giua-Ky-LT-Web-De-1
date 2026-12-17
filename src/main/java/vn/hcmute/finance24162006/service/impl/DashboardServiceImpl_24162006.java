package vn.hcmute.finance24162006.service.impl;

import org.springframework.stereotype.Service;
import vn.hcmute.finance24162006.dto.CategoryStat_24162006;
import vn.hcmute.finance24162006.dto.DashboardSummary_24162006;
import vn.hcmute.finance24162006.dto.WalletSummary_24162006;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.entity.Wallet_24162006;
import vn.hcmute.finance24162006.repository.TaskRepository_24162006;
import vn.hcmute.finance24162006.repository.WalletRepository_24162006;
import vn.hcmute.finance24162006.service.DashboardService_24162006;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl_24162006 implements DashboardService_24162006 {

    private final TaskRepository_24162006 taskRepository;
    private final WalletRepository_24162006 walletRepository;

    public DashboardServiceImpl_24162006(TaskRepository_24162006 taskRepository,
                                         WalletRepository_24162006 walletRepository) {
        this.taskRepository = taskRepository;
        this.walletRepository = walletRepository;
    }

    @Override
    public DashboardSummary_24162006 buildDashboard(User_24162006 user, LocalDate startDate, LocalDate endDate) {
        List<Task_24162006> filteredTasks = taskRepository.findForDashboard(user.getUserId(), startDate, endDate);
        List<Task_24162006> allUserTasks = taskRepository.findAllByUserId(user.getUserId());
        List<Wallet_24162006> wallets = walletRepository.findByUserUserIdOrderByWalletIdAsc(user.getUserId());

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        long completed = 0;
        long pending = 0;
        long inProgress = 0;
        long overdue = 0;
        long withProof = 0;

        Map<Long, List<Task_24162006>> tasksByCategory = new LinkedHashMap<>();

        for (Task_24162006 task : filteredTasks) {
            if (task.getTransactionType() == FlowType_24162006.INCOME) {
                totalIncome = totalIncome.add(task.getAmount());
            } else {
                totalExpense = totalExpense.add(task.getAmount());
            }

            switch (task.getStatus()) {
                case COMPLETED -> completed++;
                case PENDING -> pending++;
                case IN_PROGRESS -> inProgress++;
                case OVERDUE -> overdue++;
            }

            if (task.getProofImagePath() != null && !task.getProofImagePath().isBlank()) {
                withProof++;
            }

            tasksByCategory
                    .computeIfAbsent(task.getCategory().getCategoryId(), k -> new ArrayList<>())
                    .add(task);
        }

        List<CategoryStat_24162006> categoryStats = new ArrayList<>();
        for (List<Task_24162006> group : tasksByCategory.values()) {
            Category_24162006 cat = group.get(0).getCategory();
            BigDecimal sum = group.stream()
                    .map(Task_24162006::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            int percent = calculatePercent(sum, cat.getBudgetAllocation());
            categoryStats.add(new CategoryStat_24162006(
                    cat.getCategoryId(),
                    cat.getCategoryName(),
                    cat.getFlowType(),
                    cat.getColorHex(),
                    group.size(),
                    sum,
                    cat.getBudgetAllocation(),
                    percent
            ));
        }
        categoryStats.sort(Comparator.comparing(CategoryStat_24162006::getTotalAmount).reversed());

        List<CategoryStat_24162006> expenseCategoryStats = categoryStats.stream()
                .filter(s -> s.getFlowType() == FlowType_24162006.EXPENSE)
                .toList();

        List<WalletSummary_24162006> walletSummaries = new ArrayList<>();
        BigDecimal totalWalletBalance = BigDecimal.ZERO;
        for (Wallet_24162006 wallet : wallets) {
            BigDecimal current = wallet.getInitialBalance();
            for (Task_24162006 task : allUserTasks) {
                if (task.getWallet() != null
                        && task.getWallet().getWalletId().equals(wallet.getWalletId())
                        && task.getStatus() == TaskStatus_24162006.COMPLETED) {
                    if (task.getTransactionType() == FlowType_24162006.INCOME) {
                        current = current.add(task.getAmount());
                    } else {
                        current = current.subtract(task.getAmount());
                    }
                }
            }
            totalWalletBalance = totalWalletBalance.add(current);
            walletSummaries.add(new WalletSummary_24162006(
                    wallet.getWalletId(),
                    wallet.getWalletName(),
                    wallet.getWalletType(),
                    wallet.getInitialBalance(),
                    current
            ));
        }

        DashboardSummary_24162006 summary = new DashboardSummary_24162006();
        summary.setTotalIncome(totalIncome);
        summary.setTotalExpense(totalExpense);
        summary.setNetBalance(totalIncome.subtract(totalExpense));
        summary.setTotalWalletBalance(totalWalletBalance);
        summary.setMonthlyBudgetLimit(user.getMonthlyBudgetLimit());
        summary.setBudgetUsagePercent(calculatePercent(totalExpense, user.getMonthlyBudgetLimit()));
        summary.setTotalTasks(filteredTasks.size());
        summary.setCompletedTasks(completed);
        summary.setPendingTasks(pending);
        summary.setInProgressTasks(inProgress);
        summary.setOverdueTasks(overdue);
        summary.setTasksWithProofCount(withProof);
        summary.setCategoryStats(categoryStats);
        summary.setExpenseCategoryStats(expenseCategoryStats);
        summary.setWalletSummaries(walletSummaries);
        summary.setFilteredTasks(filteredTasks);
        return summary;
    }

    private int calculatePercent(BigDecimal used, BigDecimal limit) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0 || used == null) {
            return 0;
        }
        return used.multiply(BigDecimal.valueOf(100))
                .divide(limit, 0, RoundingMode.HALF_UP)
                .intValue();
    }
}
