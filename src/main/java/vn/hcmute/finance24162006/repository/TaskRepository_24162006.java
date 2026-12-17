package vn.hcmute.finance24162006.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository_24162006 extends JpaRepository<Task_24162006, Long> {

    Optional<Task_24162006> findByTaskIdAndUserUserId(Long taskId, Long userId);

    boolean existsByTaskCodeIgnoreCase(String taskCode);

    long countByCategoryCategoryId(Long categoryId);

    List<Task_24162006> findByUserUserIdAndCategoryCategoryIdOrderByDueDateDesc(Long userId, Long categoryId);

    @Query("""
            SELECT t FROM Task_24162006 t
            WHERE t.user.userId = :userId
              AND (:startDate IS NULL OR t.dueDate >= :startDate)
              AND (:endDate IS NULL OR t.dueDate <= :endDate)
            ORDER BY t.dueDate DESC, t.taskId DESC
            """)
    List<Task_24162006> findForDashboard(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM Task_24162006 t WHERE t.user.userId = :userId")
    List<Task_24162006> findAllByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT t FROM Task_24162006 t
            WHERE t.user.userId = :userId
              AND (:keyword = '' OR LOWER(t.title) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(t.taskCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(COALESCE(t.description, '')) LIKE CONCAT('%', LOWER(:keyword), '%'))
              AND (:categoryId IS NULL OR t.category.categoryId = :categoryId)
              AND (:status IS NULL OR t.status = :status)
              AND (:flowType IS NULL OR t.transactionType = :flowType)
              AND (:startDate IS NULL OR t.dueDate >= :startDate)
              AND (:endDate IS NULL OR t.dueDate <= :endDate)
            """)
    Page<Task_24162006> searchTasks(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("status") TaskStatus_24162006 status,
            @Param("flowType") FlowType_24162006 flowType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
}
