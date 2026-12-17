package vn.hcmute.finance24162006.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository_24162006 extends JpaRepository<Category_24162006, Long> {

    boolean existsByCategoryCodeIgnoreCase(String categoryCode);

    Optional<Category_24162006> findByCategoryCodeIgnoreCase(String categoryCode);

    List<Category_24162006> findAllByOrderByCategoryNameAsc();

    @Query("""
            SELECT c FROM Category_24162006 c
            WHERE (:keyword = '' OR LOWER(c.categoryName) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(c.categoryCode) LIKE CONCAT('%', LOWER(:keyword), '%')
                   OR LOWER(COALESCE(c.description, '')) LIKE CONCAT('%', LOWER(:keyword), '%'))
              AND (:flowType IS NULL OR c.flowType = :flowType)
            """)
    Page<Category_24162006> searchCategories(
            @Param("keyword") String keyword,
            @Param("flowType") FlowType_24162006 flowType,
            Pageable pageable);
}
