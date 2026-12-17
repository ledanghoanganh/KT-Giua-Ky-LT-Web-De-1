package vn.hcmute.finance24162006.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.hcmute.finance24162006.dto.TaskForm_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskPriority_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.service.CategoryService_24162006;
import vn.hcmute.finance24162006.service.TaskService_24162006;
import vn.hcmute.finance24162006.service.WalletService_24162006;

import java.time.LocalDate;

@Controller
@RequestMapping("/tasks")
public class TaskController_24162006 {

    private final TaskService_24162006 taskService;
    private final CategoryService_24162006 categoryService;
    private final WalletService_24162006 walletService;

    public TaskController_24162006(TaskService_24162006 taskService,
                                   CategoryService_24162006 categoryService,
                                   WalletService_24162006 walletService) {
        this.taskService = taskService;
        this.categoryService = categoryService;
        this.walletService = walletService;
    }

    @GetMapping
    public String listTasks(@RequestParam(name = "keyword", required = false) String keyword,
                            @RequestParam(name = "categoryId", required = false) Long categoryId,
                            @RequestParam(name = "status", required = false) TaskStatus_24162006 status,
                            @RequestParam(name = "flowType", required = false) FlowType_24162006 flowType,
                            @RequestParam(name = "startDate", required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                            @RequestParam(name = "endDate", required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                            @RequestParam(name = "page", defaultValue = "0") int page,
                            @RequestParam(name = "size", defaultValue = "6") int size,
                            HttpSession session,
                            Model model) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        Page<Task_24162006> taskPage = taskService.search(
                user.getUserId(), keyword, categoryId, status, flowType, startDate, endDate, page, size);

        model.addAttribute("taskPage", taskPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", TaskStatus_24162006.values());
        model.addAttribute("flowTypes", FlowType_24162006.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        model.addAttribute("flowType", flowType);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "tasks/list";
    }

    @GetMapping("/{id}")
    public String taskDetail(@PathVariable("id") Long id,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            Task_24162006 task = taskService.findByIdForUser(id, user.getUserId());
            model.addAttribute("task", task);
            model.addAttribute("statuses", TaskStatus_24162006.values());
            return "tasks/detail";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/tasks";
        }
    }

    @GetMapping("/new")
    public String newTaskForm(HttpSession session, Model model) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        TaskForm_24162006 form = new TaskForm_24162006();
        prepareFormModel(model, form, user, false);
        return "tasks/form";
    }

    @PostMapping
    public String createTask(@Valid @ModelAttribute("taskForm") TaskForm_24162006 taskForm,
                             BindingResult bindingResult,
                             @RequestParam(name = "proofFile", required = false) MultipartFile proofFile,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, taskForm, user, false);
            return "tasks/form";
        }
        try {
            Task_24162006 saved = taskService.create(taskForm, proofFile, user);
            redirectAttributes.addFlashAttribute("successMessage", "Tạo nhiệm vụ tài chính thành công.");
            return "redirect:/tasks/" + saved.getTaskId();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormModel(model, taskForm, user, false);
            return "tasks/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editTaskForm(@PathVariable("id") Long id,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            Task_24162006 task = taskService.findByIdForUser(id, user.getUserId());
            TaskForm_24162006 form = toForm(task);
            prepareFormModel(model, form, user, true);
            return "tasks/form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/tasks";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateTask(@PathVariable("id") Long id,
                             @Valid @ModelAttribute("taskForm") TaskForm_24162006 taskForm,
                             BindingResult bindingResult,
                             @RequestParam(name = "proofFile", required = false) MultipartFile proofFile,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        taskForm.setTaskId(id);
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, taskForm, user, true);
            return "tasks/form";
        }
        try {
            Task_24162006 updated = taskService.update(id, taskForm, proofFile, user);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật nhiệm vụ tài chính thành công.");
            return "redirect:/tasks/" + updated.getTaskId();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormModel(model, taskForm, user, true);
            return "tasks/form";
        }
    }

    @PostMapping("/{id}/proof")
    public String uploadProof(@PathVariable("id") Long id,
                              @RequestParam("proofFile") MultipartFile proofFile,
                              @RequestParam(name = "proofNote", required = false) String proofNote,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            taskService.updateProofImage(id, proofFile, proofNote, user);
            redirectAttributes.addFlashAttribute("successMessage", "Đã lưu hình minh chứng nhiệm vụ thành công.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable("id") Long id,
                               @RequestParam("status") TaskStatus_24162006 status,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            taskService.updateStatus(id, status, user);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái nhiệm vụ.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable("id") Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User_24162006 user = (User_24162006) session.getAttribute("currentUser");
        try {
            taskService.delete(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa nhiệm vụ tài chính.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/tasks";
    }

    private void prepareFormModel(Model model, TaskForm_24162006 form, User_24162006 user, boolean editMode) {
        model.addAttribute("taskForm", form);
        model.addAttribute("editMode", editMode);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("wallets", walletService.findByUserId(user.getUserId()));
        model.addAttribute("flowTypes", FlowType_24162006.values());
        model.addAttribute("statuses", TaskStatus_24162006.values());
        model.addAttribute("priorities", TaskPriority_24162006.values());
    }

    private TaskForm_24162006 toForm(Task_24162006 task) {
        TaskForm_24162006 form = new TaskForm_24162006();
        form.setTaskId(task.getTaskId());
        form.setTaskCode(task.getTaskCode());
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription());
        form.setAmount(task.getAmount());
        form.setTransactionType(task.getTransactionType());
        form.setStatus(task.getStatus());
        form.setPriority(task.getPriority());
        form.setDueDate(task.getDueDate());
        form.setCompletedDate(task.getCompletedDate());
        form.setPaymentMethod(task.getPaymentMethod());
        form.setProofNote(task.getProofNote());
        form.setProofImagePath(task.getProofImagePath());
        form.setCategoryId(task.getCategory().getCategoryId());
        form.setWalletId(task.getWallet() != null ? task.getWallet().getWalletId() : null);
        return form;
    }
}
