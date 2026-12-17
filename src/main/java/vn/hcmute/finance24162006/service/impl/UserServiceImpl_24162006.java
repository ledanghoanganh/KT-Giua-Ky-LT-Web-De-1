package vn.hcmute.finance24162006.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hcmute.finance24162006.dto.ProfileForm_24162006;
import vn.hcmute.finance24162006.dto.RegisterForm_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.entity.Wallet_24162006;
import vn.hcmute.finance24162006.repository.UserRepository_24162006;
import vn.hcmute.finance24162006.repository.WalletRepository_24162006;
import vn.hcmute.finance24162006.service.UserService_24162006;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class UserServiceImpl_24162006 implements UserService_24162006 {

    private final UserRepository_24162006 userRepository;
    private final WalletRepository_24162006 walletRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl_24162006(UserRepository_24162006 userRepository,
                                    WalletRepository_24162006 walletRepository,
                                    PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User_24162006 register(RegisterForm_24162006 form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim();

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại trong hệ thống.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
        }

        User_24162006 user = new User_24162006();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone() == null ? null : form.getPhone().trim());
        user.setMonthlyBudgetLimit(form.getMonthlyBudgetLimit() == null
                ? new BigDecimal("15000000.00")
                : form.getMonthlyBudgetLimit());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));

        User_24162006 saved = userRepository.save(user);

        Wallet_24162006 cashWallet = new Wallet_24162006();
        cashWallet.setWalletName("Ví tiền mặt");
        cashWallet.setWalletType("CASH");
        cashWallet.setInitialBalance(new BigDecimal("1500000.00"));
        cashWallet.setUser(saved);

        Wallet_24162006 bankWallet = new Wallet_24162006();
        bankWallet.setWalletName("Tài khoản ngân hàng");
        bankWallet.setWalletType("BANK");
        bankWallet.setInitialBalance(new BigDecimal("5000000.00"));
        bankWallet.setUser(saved);

        walletRepository.save(cashWallet);
        walletRepository.save(bankWallet);
        return saved;
    }

    @Override
    public Optional<User_24162006> authenticate(String usernameOrEmail, String rawPassword) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || rawPassword == null) {
            return Optional.empty();
        }
        String key = usernameOrEmail.trim();
        Optional<User_24162006> userOpt = userRepository.findByUsernameIgnoreCase(key);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmailIgnoreCase(key);
        }
        return userOpt.filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()));
    }

    @Override
    public Optional<User_24162006> findById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    @Transactional
    public User_24162006 updateProfile(Long userId, ProfileForm_24162006 form) {
        User_24162006 user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng."));
        String email = form.getEmail().trim();
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getUserId().equals(userId)) {
                throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
            }
        });
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPhone(form.getPhone() == null ? null : form.getPhone().trim());
        user.setMonthlyBudgetLimit(form.getMonthlyBudgetLimit());
        return userRepository.save(user);
    }
}
