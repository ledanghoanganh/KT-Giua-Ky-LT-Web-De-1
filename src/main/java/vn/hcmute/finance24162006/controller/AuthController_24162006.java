package vn.hcmute.finance24162006.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.hcmute.finance24162006.dto.LoginForm_24162006;
import vn.hcmute.finance24162006.dto.RegisterForm_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.service.UserService_24162006;

import java.util.Optional;

@Controller
public class AuthController_24162006 {

    private final UserService_24162006 userService;

    public AuthController_24162006(UserService_24162006 userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(name = "registered", required = false) String registered,
                            @RequestParam(name = "logout", required = false) String logout,
                            @RequestParam(name = "authRequired", required = false) String authRequired,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute("currentUser") != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("loginForm", new LoginForm_24162006());
        if (registered != null) {
            model.addAttribute("successMessage", "Đăng ký tài khoản thành công! Vui lòng đăng nhập để sử dụng.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Bạn đã đăng xuất khỏi hệ thống.");
        }
        if (authRequired != null) {
            model.addAttribute("warningMessage", "Vui lòng đăng nhập để truy cập trang quản lý tài chính.");
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginForm") LoginForm_24162006 loginForm,
                               BindingResult bindingResult,
                               HttpSession session,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }
        Optional<User_24162006> authenticated = userService.authenticate(loginForm.getUsername(), loginForm.getPassword());
        if (authenticated.isPresent()) {
            session.setAttribute("currentUser", authenticated.get());
            return "redirect:/dashboard";
        }
        model.addAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không chính xác.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute("currentUser") != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registerForm", new RegisterForm_24162006());
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("registerForm") RegisterForm_24162006 registerForm,
                                  BindingResult bindingResult,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.register(registerForm);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }

    @PostMapping("/logout")
    public String logoutPost(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
