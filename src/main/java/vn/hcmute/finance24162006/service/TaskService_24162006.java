package vn.hcmute.finance24162006.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.hcmute.finance24162006.dto.TaskForm_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;

import java.time.LocalDate;
import java.util.List;

public interface TaskService_24162006 {

    Page<Task_24162006> search(
            Long userId,
            String keyword,
            Long categoryId,
            TaskStatus_24162006 status,
            FlowType_24162006 flowType,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size);

    Task_24162006 findByIdForUser(Long taskId, Long userId);

    List<Task_24162006> findByCategoryForUser(Long userId, Long categoryId);

    Task_24162006 create(TaskForm_24162006 form, MultipartFile proofFile, User_24162006 user);

    Task_24162006 update(Long taskId, TaskForm_24162006 form, MultipartFile proofFile, User_24162006 user);

    Task_24162006 updateProofImage(Long taskId, MultipartFile proofFile, String proofNote, User_24162006 user);

    Task_24162006 updateStatus(Long taskId, TaskStatus_24162006 status, User_24162006 user);

    void delete(Long taskId, User_24162006 user);
}
