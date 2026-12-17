package vn.hcmute.finance24162006.service;

import vn.hcmute.finance24162006.dto.DashboardSummary_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;

import java.time.LocalDate;

public interface DashboardService_24162006 {

    DashboardSummary_24162006 buildDashboard(User_24162006 user, LocalDate startDate, LocalDate endDate);
}
