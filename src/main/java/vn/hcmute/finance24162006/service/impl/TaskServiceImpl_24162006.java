package vn.hcmute.finance24162006.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.hcmute.finance24162006.dto.TaskForm_24162006;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.entity.Wallet_24162006;
import vn.hcmute.finance24162006.repository.CategoryRepository_24162006;
import vn.hcmute.finance24162006.repository.TaskRepository_24162006;
import vn.hcmute.finance24162006.repository.WalletRepository_24162006;
import vn.hcmute.finance24162006.service.FileStorageService_24162006;
import vn.hcmute.finance24162006.service.TaskService_24162006;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TaskServiceImpl_24162006 implements TaskService_24162006 {

    private final TaskRepository_24162006 taskRepository;
    private final CategoryRepository_24162006 categoryRepository;
    private final WalletRepository_24162006 walletRepository;
    private final FileStorageService_24162006 fileStorageService;

    public TaskServiceImpl_24162006(TaskRepository_24162006 taskRepository,
                                    CategoryRepository_24162006 categoryRepository,
                                    WalletRepository_24162006 walletRepository,
                                    FileStorageService_24162006 fileStorageService) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.walletRepository = walletRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public Page<Task_24162006> search(Long userId, String keyword, Long categoryId,
                                      TaskStatus_24162006 status, FlowType_24162006 flowType,
                                      LocalDate startDate, LocalDate endDate, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Order.desc("dueDate"), Sort.Order.desc("taskId"))
        );
        return taskRepository.searchTasks(userId, safeKeyword, categoryId, status, flowType, startDate, endDate, pageable);
    }

    @Override
    public Task_24162006 findByIdForUser(Long taskId, Long userId) {
        return taskRepository.findByTaskIdAndUserUserId(taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhiệm vụ tài chính #" + taskId));
    }

    @Override
    public List<Task_24162006> findByCategoryForUser(Long userId, Long categoryId) {
        return taskRepository.findByUserUserIdAndCategoryCategoryIdOrderByDueDateDesc(userId, categoryId);
    }

    @Override
    @Transactional
    public Task_24162006 create(TaskForm_24162006 form, MultipartFile proofFile, User_24162006 user) {
        Task_24162006 task = new Task_24162006();
        String code = form.getTaskCode() == null || form.getTaskCode().isBlank()
                ? generateTaskCode()
                : form.getTaskCode().trim().toUpperCase();
        if (taskRepository.existsByTaskCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Mã nhiệm vụ '" + code + "' đã tồn tại.");
        }
        task.setTaskCode(code);
        task.setUser(user);
        applyForm(task, form, user);
        if (proofFile != null && !proofFile.isEmpty()) {
            task.setProofImagePath(fileStorageService.storeProofImage(proofFile));
        }
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public Task_24162006 update(Long taskId, TaskForm_24162006 form, MultipartFile proofFile, User_24162006 user) {
        Task_24162006 task = findByIdForUser(taskId, user.getUserId());
        if (form.getTaskCode() != null && !form.getTaskCode().isBlank()) {
            String newCode = form.getTaskCode().trim().toUpperCase();
            if (!newCode.equalsIgnoreCase(task.getTaskCode()) && taskRepository.existsByTaskCodeIgnoreCase(newCode)) {
                throw new IllegalArgumentException("Mã nhiệm vụ '" + newCode + "' đã tồn tại.");
            }
            task.setTaskCode(newCode);
        }
        applyForm(task, form, user);
        if (proofFile != null && !proofFile.isEmpty()) {
            String oldPath = task.getProofImagePath();
            task.setProofImagePath(fileStorageService.storeProofImage(proofFile));
            fileStorageService.deleteProofImageIfCustom(oldPath);
        }
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public Task_24162006 updateProofImage(Long taskId, MultipartFile proofFile, String proofNote, User_24162006 user) {
        Task_24162006 task = findByIdForUser(taskId, user.getUserId());
        if (proofFile != null && !proofFile.isEmpty()) {
            String oldPath = task.getProofImagePath();
            task.setProofImagePath(fileStorageService.storeProofImage(proofFile));
            fileStorageService.deleteProofImageIfCustom(oldPath);
        } else if (task.getProofImagePath() == null) {
            throw new IllegalArgumentException("Vui lòng chọn tệp ảnh minh chứng để tải lên.");
        }
        if (proofNote != null) {
            task.setProofNote(proofNote.trim());
        }
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public Task_24162006 updateStatus(Long taskId, TaskStatus_24162006 status, User_24162006 user) {
        Task_24162006 task = findByIdForUser(taskId, user.getUserId());
        task.setStatus(status);
        if (status == TaskStatus_24162006.COMPLETED && task.getCompletedDate() == null) {
            task.setCompletedDate(LocalDate.now());
        } else if (status != TaskStatus_24162006.COMPLETED) {
            task.setCompletedDate(null);
        }
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public void delete(Long taskId, User_24162006 user) {
        Task_24162006 task = findByIdForUser(taskId, user.getUserId());
        String proofPath = task.getProofImagePath();
        taskRepository.delete(task);
        fileStorageService.deleteProofImageIfCustom(proofPath);
    }

    private void applyForm(Task_24162006 task, TaskForm_24162006 form, User_24162006 user) {
        Category_24162006 category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Danh mục được chọn không tồn tại."));

        Wallet_24162006 wallet = null;
        if (form.getWalletId() != null) {
            wallet = walletRepository.findById(form.getWalletId())
                    .filter(w -> w.getUser().getUserId().equals(user.getUserId()))
                    .orElse(null);
        }

        task.setTitle(form.getTitle().trim());
        task.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
        task.setAmount(form.getAmount());
        task.setTransactionType(form.getTransactionType());
        task.setStatus(form.getStatus());
        task.setPriority(form.getPriority());
        task.setDueDate(form.getDueDate());
        if (form.getStatus() == TaskStatus_24162006.COMPLETED) {
            task.setCompletedDate(form.getCompletedDate() != null ? form.getCompletedDate() : LocalDate.now());
        } else {
            task.setCompletedDate(form.getCompletedDate());
        }
        task.setPaymentMethod(form.getPaymentMethod() == null ? null : form.getPaymentMethod().trim());
        task.setProofNote(form.getProofNote() == null ? null : form.getProofNote().trim());
        task.setCategory(category);
        task.setWallet(wallet);
    }

    private String generateTaskCode() {
        String code;
        do {
            code = "FIN-2026-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        } while (taskRepository.existsByTaskCodeIgnoreCase(code));
        return code;
    }
}
