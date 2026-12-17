package vn.hcmute.finance24162006.service;

import org.springframework.data.domain.Page;
import vn.hcmute.finance24162006.dto.CategoryForm_24162006;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;

import java.util.List;
import java.util.Map;

public interface CategoryService_24162006 {

    Page<Category_24162006> search(String keyword, FlowType_24162006 flowType, int page, int size);

    List<Category_24162006> findAll();

    Category_24162006 findById(Long id);

    Category_24162006 create(CategoryForm_24162006 form, User_24162006 user);

    Category_24162006 update(Long id, CategoryForm_24162006 form);

    void delete(Long id);

    Map<Long, Long> countTasksMap(List<Category_24162006> categories);
}
