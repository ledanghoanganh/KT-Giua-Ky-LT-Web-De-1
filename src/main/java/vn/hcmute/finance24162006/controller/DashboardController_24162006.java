package vn.hcmute.finance24162006.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.hcmute.finance24162006.dto.CategoryStat_24162006;
import vn.hcmute.finance24162006.dto.DashboardSummary_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.service.DashboardService_24162006;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController_24162006 {

    private final DashboardService_24162006 dashboardService;

    public DashboardController_24162006(DashboardService_24162006 dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(name = "startDate", required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                            @RequestParam(name = "endDate", required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                            HttpSession session,
                            Model model) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            model.addAttribute("filterError", "Ngày bắt đầu không thể lớn hơn ngày kết thúc. Đã hiển thị toàn bộ dữ liệu.");
            startDate = null;
            endDate = null;
        }

        DashboardSummary_24162006 summary = dashboardService.buildDashboard(user, startDate, endDate);

        List<String> expenseLabels = summary.getExpenseCategoryStats().stream()
                .map(CategoryStat_24162006::getCategoryName)
                .toList();
        List<BigDecimal> expenseValues = summary.getExpenseCategoryStats().stream()
                .map(CategoryStat_24162006::getTotalAmount)
                .toList();
        List<String> expenseColors = summary.getExpenseCategoryStats().stream()
                .map(CategoryStat_24162006::getColorHex)
                .toList();

        List<String> allCatLabels = summary.getCategoryStats().stream()
                .map(CategoryStat_24162006::getCategoryName)
                .toList();
        List<BigDecimal> allCatValues = summary.getCategoryStats().stream()
                .map(CategoryStat_24162006::getTotalAmount)
                .toList();
        List<String> allCatColors = summary.getCategoryStats().stream()
                .map(CategoryStat_24162006::getColorHex)
                .toList();

        model.addAttribute("summary", summary);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("expenseLabels", expenseLabels);
        model.addAttribute("expenseValues", expenseValues);
        model.addAttribute("expenseColors", expenseColors);
        model.addAttribute("allCatLabels", allCatLabels);
        model.addAttribute("allCatValues", allCatValues);
        model.addAttribute("allCatColors", allCatColors);
        return "dashboard/index";
    }
}
