package vn.hcmute.finance24162006;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.repository.CategoryRepository_24162006;
import vn.hcmute.finance24162006.repository.TaskRepository_24162006;
import vn.hcmute.finance24162006.repository.UserRepository_24162006;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FinanceAppTests_24162006 {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository_24162006 userRepository;

    @Autowired
    private CategoryRepository_24162006 categoryRepository;

    @Autowired
    private TaskRepository_24162006 taskRepository;

    private MockHttpSession loginAsDemoUser() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .param("username", "hoanganh")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void unauthenticatedRoutesShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?authRequired=true"));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?authRequired=true"));

        mockMvc.perform(get("/categories"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?authRequired=true"));
    }

    @Test
    void registerLoginAndLogoutSessionFlowShouldWork() throws Exception {
        mockMvc.perform(post("/register")
                        .param("fullName", "Sinh Viên Test")
                        .param("username", "testuser24162006")
                        .param("email", "test24162006@student.hcmute.edu.vn")
                        .param("phone", "0988777666")
                        .param("monthlyBudgetLimit", "12000000")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        // Duplicate username should stay on register page
        mockMvc.perform(post("/register")
                        .param("fullName", "Sinh Viên Trùng")
                        .param("username", "testuser24162006")
                        .param("email", "another24162006@student.hcmute.edu.vn")
                        .param("monthlyBudgetLimit", "10000000")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tên đăng nhập đã tồn tại")));

        // Wrong password stays on login
        mockMvc.perform(post("/login")
                        .param("username", "testuser24162006")
                        .param("password", "wrongpass"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tên đăng nhập hoặc mật khẩu không chính xác")));

        // Valid login creates session and redirects to /dashboard
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("username", "testuser24162006")
                        .param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);
        assertNotNull(session.getAttribute("currentUser"));

        // Logout invalidates session
        mockMvc.perform(get("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
        assertTrue(session.isInvalid());
    }

    @Test
    void dashboardShouldRenderAndFilterByDateRange() throws Exception {
        MockHttpSession session = loginAsDemoUser();

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(content().string(containsString("Lê Đặng Hoàng Anh")))
                .andExpect(content().string(containsString("24162006")))
                .andExpect(content().string(containsString("Đóng học phí học kỳ 1 năm học 2026-2027")));

        mockMvc.perform(get("/dashboard")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-31")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FIN-2026-001")));
    }

    @Test
    void categoryCrudSearchPaginationAndSafeDeleteShouldWork() throws Exception {
        MockHttpSession session = loginAsDemoUser();

        // Pagination & search
        mockMvc.perform(get("/categories").param("page", "0").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HOCPHI")));

        mockMvc.perform(get("/categories").param("keyword", "Học phí").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Học phí &amp; Đào tạo")));

        // Create new category
        mockMvc.perform(post("/categories").session(session)
                        .param("categoryCode", "TESTCAT")
                        .param("categoryName", "Danh mục kiểm thử")
                        .param("flowType", "EXPENSE")
                        .param("budgetAllocation", "2000000")
                        .param("colorHex", "#2563eb")
                        .param("description", "Mô tả kiểm thử"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));

        Category_24162006 created = categoryRepository.findByCategoryCodeIgnoreCase("TESTCAT").orElseThrow();

        // Update category
        mockMvc.perform(post("/categories/{id}/edit", created.getCategoryId()).session(session)
                        .param("categoryCode", "TESTCAT")
                        .param("categoryName", "Danh mục đã cập nhật")
                        .param("flowType", "EXPENSE")
                        .param("budgetAllocation", "2500000")
                        .param("colorHex", "#16a34a")
                        .param("description", "Đã cập nhật"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));

        Category_24162006 updated = categoryRepository.findById(created.getCategoryId()).orElseThrow();
        assertEquals("Danh mục đã cập nhật", updated.getCategoryName());

        // Safe delete on in-use category (HOCPHI) should not delete it
        Category_24162006 hocPhi = categoryRepository.findByCategoryCodeIgnoreCase("HOCPHI").orElseThrow();
        mockMvc.perform(post("/categories/{id}/delete", hocPhi.getCategoryId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));
        assertTrue(categoryRepository.existsById(hocPhi.getCategoryId()));

        // Delete unused category succeeds
        mockMvc.perform(post("/categories/{id}/delete", created.getCategoryId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));
        assertNull(categoryRepository.findByCategoryCodeIgnoreCase("TESTCAT").orElse(null));
    }

    @Test
    void taskCrudSearchPaginationAndProofUploadShouldWork() throws Exception {
        MockHttpSession session = loginAsDemoUser();
        User_24162006 demoUser = userRepository.findByUsernameIgnoreCase("hoanganh").orElseThrow();
        Category_24162006 hocPhi = categoryRepository.findByCategoryCodeIgnoreCase("HOCPHI").orElseThrow();

        // Search & pagination
        mockMvc.perform(get("/tasks").param("keyword", "học phí").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FIN-2026-001")));

        // Create task with proof image
        MockMultipartFile proofFile = new MockMultipartFile(
                "proofFile",
                "bien-lai-test.png",
                "image/png",
                "fake-png-content".getBytes()
        );

        MvcResult createResult = mockMvc.perform(multipart("/tasks")
                        .file(proofFile)
                        .session(session)
                        .param("taskCode", "FIN-TEST-999")
                        .param("title", "Đóng lệ phí bảo hiểm y tế")
                        .param("description", "Thanh toán BHYT sinh viên")
                        .param("amount", "680000")
                        .param("transactionType", "EXPENSE")
                        .param("status", "COMPLETED")
                        .param("priority", "HIGH")
                        .param("dueDate", "2026-12-15")
                        .param("paymentMethod", "Chuyển khoản")
                        .param("proofNote", "Biên lai BHYT")
                        .param("categoryId", hocPhi.getCategoryId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirected = createResult.getResponse().getRedirectedUrl();
        assertNotNull(redirected);
        assertTrue(redirected.startsWith("/tasks/"));

        Long createdId = Long.parseLong(redirected.substring("/tasks/".length()));
        Task_24162006 savedTask = taskRepository.findByTaskIdAndUserUserId(createdId, demoUser.getUserId()).orElseThrow();
        assertNotNull(savedTask.getProofImagePath());
        assertTrue(savedTask.getProofImagePath().startsWith("/uploads/proofs/"));

        // Detail page renders proof path & uploaded file is served over HTTP
        mockMvc.perform(get("/tasks/{id}", createdId).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(savedTask.getProofImagePath())));

        mockMvc.perform(get(savedTask.getProofImagePath()))
                .andExpect(status().isOk());

        // Delete task
        mockMvc.perform(post("/tasks/{id}/delete", createdId).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));
    }
}
