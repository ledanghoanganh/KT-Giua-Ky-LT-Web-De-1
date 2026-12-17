package vn.hcmute.finance24162006.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.hcmute.finance24162006.entity.Category_24162006;
import vn.hcmute.finance24162006.entity.FlowType_24162006;
import vn.hcmute.finance24162006.entity.TaskPriority_24162006;
import vn.hcmute.finance24162006.entity.TaskStatus_24162006;
import vn.hcmute.finance24162006.entity.Task_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.entity.Wallet_24162006;
import vn.hcmute.finance24162006.repository.CategoryRepository_24162006;
import vn.hcmute.finance24162006.repository.TaskRepository_24162006;
import vn.hcmute.finance24162006.repository.UserRepository_24162006;
import vn.hcmute.finance24162006.repository.WalletRepository_24162006;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder_24162006 implements CommandLineRunner {

    private static final List<String> SAMPLE_PROOFS = List.of(
            "bien-lai-hoc-phi-hk1-2026-2027.svg",
            "hoa-don-tien-phong-12-2026.svg",
            "bien-lai-hoc-bong-hk1.svg",
            "bien-lai-mua-giao-trinh.svg"
    );

    private final UserRepository_24162006 userRepository;
    private final WalletRepository_24162006 walletRepository;
    private final CategoryRepository_24162006 categoryRepository;
    private final TaskRepository_24162006 taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path proofsRoot;

    public DataSeeder_24162006(UserRepository_24162006 userRepository,
                               WalletRepository_24162006 walletRepository,
                               CategoryRepository_24162006 categoryRepository,
                               TaskRepository_24162006 taskRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.proofsRoot = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("proofs");
    }

    @Override
    @Transactional
    public void run(String... args) {
        copySampleProofImages();
        if (userRepository.count() > 0) {
            return;
        }

        User_24162006 demoUser = new User_24162006();
        demoUser.setUsername("hoanganh");
        demoUser.setPasswordHash(passwordEncoder.encode("123456"));
        demoUser.setFullName("Lê Đặng Hoàng Anh");
        demoUser.setEmail("hoanganh24162006@student.hcmute.edu.vn");
        demoUser.setPhone("0901234567");
        demoUser.setMonthlyBudgetLimit(new BigDecimal("20000000.00"));
        demoUser = userRepository.save(demoUser);

        Wallet_24162006 vcb = saveWallet("Tài khoản Vietcombank", "BANK", "18000000", demoUser);
        Wallet_24162006 cash = saveWallet("Ví tiền mặt", "CASH", "2500000", demoUser);
        Wallet_24162006 momo = saveWallet("Ví điện tử MoMo", "EWALLET", "1800000", demoUser);
        Wallet_24162006 savings = saveWallet("Sổ tiết kiệm mục tiêu", "SAVINGS", "10000000", demoUser);

        Category_24162006 hocPhi = saveCategory("HOCPHI", "Học phí & Đào tạo", FlowType_24162006.EXPENSE,
                "15000000", "#dc2626", "Các khoản đóng học phí, lệ phí thi và chứng chỉ.", demoUser);
        Category_24162006 nhaCua = saveCategory("NHACUA", "Tiền phòng & Điện nước", FlowType_24162006.EXPENSE,
                "4000000", "#ea580c", "Chi phí thuê trọ, điện, nước và internet hàng tháng.", demoUser);
        Category_24162006 anUong = saveCategory("ANUONG", "Ăn uống & Sinh hoạt", FlowType_24162006.EXPENSE,
                "3500000", "#d97706", "Chi tiêu ăn uống, thực phẩm và nhu yếu phẩm.", demoUser);
        Category_24162006 hocTap = saveCategory("HOCTAP", "Sách vở & Thiết bị học tập", FlowType_24162006.EXPENSE,
                "1500000", "#7c3aed", "Giáo trình, tài liệu tham khảo và phụ kiện học tập.", demoUser);
        Category_24162006 diLai = saveCategory("DILAI", "Di chuyển & Xăng xe", FlowType_24162006.EXPENSE,
                "800000", "#0891b2", "Chi phí xăng xe, gửi xe, vé xe buýt.", demoUser);
        Category_24162006 sucKhoe = saveCategory("SUCKHOE", "Y tế & Thể thao", FlowType_24162006.EXPENSE,
                "1000000", "#db2777", "Khám sức khỏe, thuốc men và tập luyện thể thao.", demoUser);
        Category_24162006 thuNhap = saveCategory("THUNHAP", "Lương Part-time & Dự án", FlowType_24162006.INCOME,
                "8000000", "#16a34a", "Thu nhập từ công việc bán thời gian và dự án web.", demoUser);
        Category_24162006 hocBong = saveCategory("HOCBONG", "Học bổng & Hỗ trợ gia đình", FlowType_24162006.INCOME,
                "6000000", "#059669", "Học bổng khuyến khích học tập và trợ cấp hàng tháng.", demoUser);

        saveTask("FIN-2026-001", "Đóng học phí học kỳ 1 năm học 2026-2027",
                "Thanh toán học phí 18 tín chỉ HK1 năm học 2026-2027 tại Trường ĐH Sư phạm Kỹ thuật TP.HCM qua cổng thanh toán Vietcombank.",
                "12500000", FlowType_24162006.EXPENSE, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.HIGH,
                LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5), "Chuyển khoản Vietcombank",
                "/uploads/proofs/bien-lai-hoc-phi-hk1-2026-2027.svg",
                "Biên lai chuyển tiền Vietcombank - Mã GD: VCB20261205001",
                hocPhi, demoUser, vcb);

        saveTask("FIN-2026-002", "Thanh toán tiền phòng trọ & điện nước tháng 12/2026",
                "Tiền thuê phòng 2.700.000đ + điện nước dịch vụ 500.000đ tại khu vực Thủ Đức.",
                "3200000", FlowType_24162006.EXPENSE, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.HIGH,
                LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2), "Ví điện tử MoMo",
                "/uploads/proofs/hoa-don-tien-phong-12-2026.svg",
                "Hóa đơn tiền phòng tháng 12/2026 - Mã GD: MOMO261202",
                nhaCua, demoUser, momo);

        saveTask("FIN-2026-003", "Nhận lương trợ giảng & dự án web tháng 12",
                "Thu nhập làm trợ giảng môn Lập trình Web và hoàn thành module báo cáo cho khách hàng.",
                "6500000", FlowType_24162006.INCOME, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.MEDIUM,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), "Chuyển khoản Vietcombank",
                null, null, thuNhap, demoUser, vcb);

        saveTask("FIN-2026-004", "Nhận học bổng Khuyến khích học tập HK1",
                "Học bổng khuyến khích học tập loại Giỏi học kỳ 1 năm học 2026-2027.",
                "4500000", FlowType_24162006.INCOME, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.HIGH,
                LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20), "Chuyển khoản Vietcombank",
                "/uploads/proofs/bien-lai-hoc-bong-hk1.svg",
                "Thông báo ghi có học bổng HCMUTE",
                hocBong, demoUser, vcb);

        saveTask("FIN-2026-005", "Mua giáo trình Spring Boot 3 & Cơ sở dữ liệu",
                "Mua 2 cuốn sách chuyên ngành tại Nhà sách Kỹ thuật phục vụ đồ án giữa kỳ.",
                "480000", FlowType_24162006.EXPENSE, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.MEDIUM,
                LocalDate.of(2026, 11, 14), LocalDate.of(2026, 11, 14), "Tiền mặt",
                "/uploads/proofs/bien-lai-mua-giao-trinh.svg",
                "Hóa đơn Nhà sách Kỹ thuật HD-KT-2026-8841",
                hocTap, demoUser, cash);

        saveTask("FIN-2026-006", "Chi tiêu ăn uống & siêu thị tuần 2 tháng 12",
                "Mua thực phẩm, rau củ và bữa trưa tại căn tin trường.",
                "950000", FlowType_24162006.EXPENSE, TaskStatus_24162006.IN_PROGRESS, TaskPriority_24162006.MEDIUM,
                LocalDate.of(2026, 12, 14), null, "Ví điện tử MoMo",
                null, null, anUong, demoUser, momo);

        saveTask("FIN-2026-007", "Đổ xăng & bảo dưỡng xe máy định kỳ",
                "Thay nhớt và đổ đầy bình xăng di chuyển đi học và thực tập.",
                "320000", FlowType_24162006.EXPENSE, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.LOW,
                LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 8), "Tiền mặt",
                null, null, diLai, demoUser, cash);

        saveTask("FIN-2026-008", "Gia hạn thẻ tập Gym & Bơi lội tháng 12",
                "Đăng ký gói tập luyện rèn luyện sức khỏe cuối năm.",
                "450000", FlowType_24162006.EXPENSE, TaskStatus_24162006.PENDING, TaskPriority_24162006.LOW,
                LocalDate.of(2026, 12, 22), null, "Ví điện tử MoMo",
                null, null, sucKhoe, demoUser, momo);

        saveTask("FIN-2026-009", "Đóng tiền Internet cáp quang tháng 12/2026",
                "Cước Internet FPT gói sinh viên tại phòng trọ.",
                "220000", FlowType_24162006.EXPENSE, TaskStatus_24162006.OVERDUE, TaskPriority_24162006.HIGH,
                LocalDate.of(2026, 12, 1), null, "Chuyển khoản Vietcombank",
                null, null, nhaCua, demoUser, vcb);

        saveTask("FIN-2026-010", "Trợ cấp sinh hoạt gia đình tháng 12",
                "Gia đình chuyển khoản hỗ trợ chi phí ăn uống và học tập tháng 12.",
                "3000000", FlowType_24162006.INCOME, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.MEDIUM,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1), "Chuyển khoản Vietcombank",
                null, null, hocBong, demoUser, vcb);

        saveTask("FIN-2026-011", "Đăng ký lệ phí thi chứng chỉ tiếng Anh TOEIC",
                "Chuẩn bị lệ phí thi TOEIC đầu ra tại IIG Việt Nam.",
                "1500000", FlowType_24162006.EXPENSE, TaskStatus_24162006.PENDING, TaskPriority_24162006.HIGH,
                LocalDate.of(2026, 12, 28), null, "Chuyển khoản Vietcombank",
                null, null, hocPhi, demoUser, savings);

        saveTask("FIN-2026-012", "Nhận lương Part-time tháng 10/2026",
                "Thu nhập làm dự án cộng tác viên phát triển giao diện web.",
                "4200000", FlowType_24162006.INCOME, TaskStatus_24162006.COMPLETED, TaskPriority_24162006.MEDIUM,
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 10, 25), "Chuyển khoản Vietcombank",
                null, null, thuNhap, demoUser, vcb);
    }

    private void copySampleProofImages() {
        try {
            Files.createDirectories(proofsRoot);
            for (String filename : SAMPLE_PROOFS) {
                Path target = proofsRoot.resolve(filename);
                if (!Files.exists(target)) {
                    ClassPathResource resource = new ClassPathResource("static/images/sample-proofs/" + filename);
                    if (resource.exists()) {
                        try (InputStream in = resource.getInputStream()) {
                            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    private Wallet_24162006 saveWallet(String name, String type, String balance, User_24162006 user) {
        Wallet_24162006 wallet = new Wallet_24162006();
        wallet.setWalletName(name);
        wallet.setWalletType(type);
        wallet.setInitialBalance(new BigDecimal(balance));
        wallet.setUser(user);
        return walletRepository.save(wallet);
    }

    private Category_24162006 saveCategory(String code, String name, FlowType_24162006 flowType,
                                           String budget, String colorHex, String desc, User_24162006 user) {
        Category_24162006 cat = new Category_24162006();
        cat.setCategoryCode(code);
        cat.setCategoryName(name);
        cat.setFlowType(flowType);
        cat.setBudgetAllocation(new BigDecimal(budget));
        cat.setColorHex(colorHex);
        cat.setDescription(desc);
        cat.setCreatedBy(user);
        return categoryRepository.save(cat);
    }

    private void saveTask(String code, String title, String desc, String amount,
                          FlowType_24162006 type, TaskStatus_24162006 status, TaskPriority_24162006 priority,
                          LocalDate dueDate, LocalDate completedDate, String method,
                          String proofPath, String proofNote,
                          Category_24162006 category, User_24162006 user, Wallet_24162006 wallet) {
        Task_24162006 task = new Task_24162006();
        task.setTaskCode(code);
        task.setTitle(title);
        task.setDescription(desc);
        task.setAmount(new BigDecimal(amount));
        task.setTransactionType(type);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setCompletedDate(completedDate);
        task.setPaymentMethod(method);
        task.setProofImagePath(proofPath);
        task.setProofNote(proofNote);
        task.setCategory(category);
        task.setUser(user);
        task.setWallet(wallet);
        taskRepository.save(task);
    }
}
