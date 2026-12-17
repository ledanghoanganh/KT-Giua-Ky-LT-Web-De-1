package vn.hcmute.finance24162006.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hcmute.finance24162006.dto.CategoryForm_24162006;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.repository.CategoryRepository_24162006;
import vn.hcmute.finance24162006.repository.TaskRepository_24162006;
import vn.hcmute.finance24162006.service.CategoryService_24162006;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl_24162006 implements CategoryService_24162006 {

    private final CategoryRepository_24162006 categoryRepository;
    private final TaskRepository_24162006 taskRepository;

    public CategoryServiceImpl_24162006(CategoryRepository_24162006 categoryRepository,
                                        TaskRepository_24162006 taskRepository) {
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public Page<Category_24162006> search(String keyword, FlowType_24162006 flowType, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("categoryId").ascending());
        return categoryRepository.searchCategories(safeKeyword, flowType, pageable);
    }

    @Override
    public List<Category_24162006> findAll() {
        return categoryRepository.findAllByOrderByCategoryNameAsc();
    }

    @Override
    public Category_24162006 findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với ID: " + id));
    }

    @Override
    @Transactional
    public Category_24162006 create(CategoryForm_24162006 form, User_24162006 user) {
        String code = form.getCategoryCode().trim().toUpperCase();
        if (categoryRepository.existsByCategoryCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Mã danh mục '" + code + "' đã tồn tại.");
        }
        Category_24162006 category = new Category_24162006();
        applyForm(category, form, code);
        category.setCreatedBy(user);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category_24162006 update(Long id, CategoryForm_24162006 form) {
        Category_24162006 category = findById(id);
        String code = form.getCategoryCode().trim().toUpperCase();
        categoryRepository.findByCategoryCodeIgnoreCase(code).ifPresent(existing -> {
            if (!existing.getCategoryId().equals(id)) {
                throw new IllegalArgumentException("Mã danh mục '" + code + "' đã được sử dụng.");
            }
        });
        applyForm(category, form, code);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category_24162006 category = findById(id);
        long usageCount = taskRepository.countByCategoryCategoryId(id);
        if (usageCount > 0) {
            throw new IllegalStateException("Không thể xóa danh mục '" + category.getCategoryName()
                    + "' vì đang có " + usageCount + " nhiệm vụ tài chính liên kết.");
        }
        categoryRepository.delete(category);
    }

    @Override
    public Map<Long, Long> countTasksMap(List<Category_24162006> categories) {
        Map<Long, Long> counts = new HashMap<>();
        for (Category_24162006 category : categories) {
            counts.put(category.getCategoryId(), taskRepository.countByCategoryCategoryId(category.getCategoryId()));
        }
        return counts;
    }

    private void applyForm(Category_24162006 category, CategoryForm_24162006 form, String normalizedCode) {
        category.setCategoryCode(normalizedCode);
        category.setCategoryName(form.getCategoryName().trim());
        category.setFlowType(form.getFlowType());
        category.setBudgetAllocation(form.getBudgetAllocation());
        category.setColorHex(form.getColorHex() == null || form.getColorHex().isBlank() ? "#0d9488" : form.getColorHex().trim());
        category.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
    }
}
