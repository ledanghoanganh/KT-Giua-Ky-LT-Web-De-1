package vn.hcmute.finance24162006.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.hcmute.finance24162006.dto.CategoryForm_24162006;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.service.CategoryService_24162006;
import vn.hcmute.finance24162006.service.TaskService_24162006;

@Controller
@RequestMapping("/categories")
public class CategoryController_24162006 {

    private final CategoryService_24162006 categoryService;
    private final TaskService_24162006 taskService;

    public CategoryController_24162006(CategoryService_24162006 categoryService,
                                       TaskService_24162006 taskService) {
        this.categoryService = categoryService;
        this.taskService = taskService;
    }

    @GetMapping
    public String listCategories(@RequestParam(name = "keyword", required = false) String keyword,
                                 @RequestParam(name = "flowType", required = false) FlowType_24162006 flowType,
                                 @RequestParam(name = "page", defaultValue = "0") int page,
                                 @RequestParam(name = "size", defaultValue = "6") int size,
                                 Model model) {
        Page<Category_24162006> categoryPage = categoryService.search(keyword, flowType, page, size);
        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("taskCounts", categoryService.countTasksMap(categoryPage.getContent()));
        model.addAttribute("flowTypes", FlowType_24162006.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("flowType", flowType);
        return "categories/list";
    }

    @GetMapping("/{id}")
    public String categoryDetail(@PathVariable("id") Long id,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            Category_24162006 category = categoryService.findById(id);
            model.addAttribute("category", category);
            model.addAttribute("tasks", taskService.findByCategoryForUser(user.getUserId(), id));
            return "categories/detail";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/categories";
        }
    }

    @GetMapping("/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("categoryForm", new CategoryForm_24162006());
        model.addAttribute("flowTypes", FlowType_24162006.values());
        model.addAttribute("editMode", false);
        return "categories/form";
    }

    @PostMapping
    public String createCategory(@Valid @ModelAttribute("categoryForm") CategoryForm_24162006 categoryForm,
                                 BindingResult bindingResult,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("flowTypes", FlowType_24162006.values());
            model.addAttribute("editMode", false);
            return "categories/form";
        }
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            categoryService.create(categoryForm, user);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm danh mục tài chính thành công.");
            return "redirect:/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("flowTypes", FlowType_24162006.values());
            model.addAttribute("editMode", false);
            return "categories/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editCategoryForm(@PathVariable("id") Long id,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            Category_24162006 category = categoryService.findById(id);
            CategoryForm_24162006 form = new CategoryForm_24162006();
            form.setCategoryId(category.getCategoryId());
            form.setCategoryCode(category.getCategoryCode());
            form.setCategoryName(category.getCategoryName());
            form.setFlowType(category.getFlowType());
            form.setBudgetAllocation(category.getBudgetAllocation());
            form.setColorHex(category.getColorHex());
            form.setDescription(category.getDescription());

            model.addAttribute("categoryForm", form);
            model.addAttribute("flowTypes", FlowType_24162006.values());
            model.addAttribute("editMode", true);
            return "categories/form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/categories";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateCategory(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("categoryForm") CategoryForm_24162006 categoryForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        categoryForm.setCategoryId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("flowTypes", FlowType_24162006.values());
            model.addAttribute("editMode", true);
            return "categories/form";
        }
        try {
            categoryService.update(id, categoryForm);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật danh mục thành công.");
            return "redirect:/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("flowTypes", FlowType_24162006.values());
            model.addAttribute("editMode", true);
            return "categories/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa danh mục thành công.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
