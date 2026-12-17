# AnhFinManage — Website Quản lý Tài chính Cá nhân (Đề số 1)

- **Sinh viên thực hiện:** Lê Đặng Hoàng Anh
- **MSSV:** `24162006`
- **Mã đề:** `01`
- **Công nghệ:** Spring Boot 3.4.5 · Spring Data JPA · Thymeleaf & Thymeleaf Layout Dialect · Bootstrap 5.3 · Chart.js · MySQL 8 (H2 cho test)

---

## 1. Kiến trúc 3 tầng & Quy tắc đặt tên (`*_24162006.java`)

Toàn bộ các lớp Java (Entity, Enum, DTO, Repository, Service, ServiceImpl, Controller, Config, Interceptor, Seeder, Test) đều tuân thủ quy tắc `Tên_24162006.java` trong package gốc `vn.hcmute.finance24162006`:

1. **Presentation Layer (MVC):**
   - `controller/`: `HomeController_24162006`, `AuthController_24162006`, `ProfileController_24162006`, `DashboardController_24162006`, `TaskController_24162006`, `CategoryController_24162006`
   - `config/`: `AuthInterceptor_24162006`, `WebMvcConfig_24162006`, `SecurityConfig_24162006`, `DataSeeder_24162006`
   - `resources/templates/`: Layout Dialect `layouts/user_layout.html`, `fragments/header.html`, `fragments/footer.html` và các view Thymeleaf.
2. **Business Layer:**
   - `service/` & `service/impl/`: `UserService_24162006`, `WalletService_24162006`, `CategoryService_24162006`, `TaskService_24162006`, `DashboardService_24162006`, `FileStorageService_24162006` và các class `*Impl_24162006`.
   - `dto/`: `LoginForm_24162006`, `RegisterForm_24162006`, `ProfileForm_24162006`, `CategoryForm_24162006`, `TaskForm_24162006`, `DashboardSummary_24162006`, `CategoryStat_24162006`, `WalletSummary_24162006`.
3. **Data Access Layer:**
   - `entity/`: `User_24162006`, `Wallet_24162006`, `Category_24162006`, `Task_24162006`, `FlowType_24162006`, `TaskStatus_24162006`, `TaskPriority_24162006`.
   - `repository/`: `UserRepository_24162006`, `WalletRepository_24162006`, `CategoryRepository_24162006`, `TaskRepository_24162006`.

---

## 2. Thiết kế Cơ sở dữ liệu (MySQL)

1. **`finance_users`** (`User_24162006`): lưu thông tin tài khoản người dùng (`user_id`, `username`, `password_hash`, `full_name`, `email`, `phone`, `monthly_budget_limit`, `created_at`).
2. **`finance_wallets`** (`Wallet_24162006`): các ví/tài khoản cá nhân của từng user (`wallet_id`, `wallet_name`, `wallet_type`, `initial_balance`, `user_id`).
3. **`categories`** (`Category_24162006`): danh mục thu/chi (`category_id`, `category_code`, `category_name`, `flow_type`, `budget_allocation`, `color_hex`, `description`, `user_id`).
4. **`tasks`** (`Task_24162006`): nhiệm vụ tài chính cá nhân (`task_id`, `task_code`, `title`, `description`, `amount`, `transaction_type`, `status`, `priority`, `due_date`, `completed_date`, `payment_method`, `proof_image_path`, `proof_note`, `category_id`, `user_id`, `wallet_id`).

---

## 3. Đối chiếu yêu cầu đề thi (Câu 1 – Câu 5)

- **Câu 1 (1.5đ):** Cấu trúc 3 tầng + JPA + MySQL + Thymeleaf Layout Dialect (`user_layout.html`). Header có menu `Trang Chủ`, `Sản phẩm` (`/tasks`), `Danh mục` (`/categories`), `Đăng nhập`/`Profile`, `Đăng xuất`. Footer hiển thị `Họ tên: Lê Đặng Hoàng Anh | MSSV: 24162006 | Mã đề: 01`.
- **Câu 2 (1.5đ):** Đăng ký (`/register`), Đăng nhập (`/login`), Đăng xuất (`/logout`) sử dụng `HttpSession` (`currentUser`) và mã hóa mật khẩu BCrypt. Đăng nhập thành công chuyển vào `/dashboard`, thất bại quay lại trang đăng nhập kèm thông báo lỗi.
- **Câu 3 (2.0đ):** Trang `/dashboard` hiển thị KPI (Tổng thu nhập, Tổng chi tiêu, Chênh lệch thu chi, Số dư các ví, Tiến độ nhiệm vụ), 2 biểu đồ Chart.js, bảng thống kê Category và chức năng **lọc theo `startDate` và `endDate`**.
- **Câu 4 (2.0đ):** Trang chi tiết nhiệm vụ (`/tasks/{id}`) hiển thị đầy đủ thông tin và hình minh chứng (biên lai chuyển tiền) lưu trong thư mục web `uploads/proofs/` (truy cập qua `/uploads/proofs/...`), hỗ trợ tải lên / thay thế ảnh trực tiếp. Có sẵn nhiệm vụ mẫu **Đóng học phí học kỳ 1 năm học 2026-2027** kèm biên lai.
- **Câu 5 (3.0đ):** CRUD đầy đủ (Tạo, Xem, Cập nhật, Xóa) cho `Tasks` (`/tasks`) và `Category` (`/categories`) kèm tìm kiếm đa điều kiện và phân trang (6 mục/trang).

---

## 4. Hướng dẫn chạy & kiểm thử

### Cấu hình MySQL
Mặc định trong `src/main/resources/application.properties`:
- URL: `jdbc:mysql://localhost:3306/finance_24162006?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8`
- Username / Password: `root` / `123456` (có thể ghi đè qua biến môi trường `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

### Chạy ứng dụng
```bash
mvn spring-boot:run
```
Truy cập: `http://localhost:8081`

**Tài khoản demo được seed tự động:**
- Username: `hoanganh`
- Password: `123456`

### Chạy bộ kiểm thử tích hợp (H2 Test Profile)
```bash
mvn test
```
