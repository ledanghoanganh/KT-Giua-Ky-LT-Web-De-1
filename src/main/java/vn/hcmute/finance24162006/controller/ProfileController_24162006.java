package vn.hcmute.finance24162006.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.hcmute.finance24162006.dto.ProfileForm_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;
import vn.hcmute.finance24162006.service.UserService_24162006;
import vn.hcmute.finance24162006.service.WalletService_24162006;

@Controller
public class ProfileController_24162006 {

    private final UserService_24162006 userService;
    private final WalletService_24162006 walletService;

    public ProfileController_24162006(UserService_24162006 userService, WalletService_24162006 walletService) {
        this.userService = userService;
        this.walletService = walletService;
    }

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        User_24162006 sessionUser = (User_24162006) session.getAttribute("currentUser");
        User_24162006 user = userService.findById(sessionUser.getUserId()).orElse(sessionUser);
        ProfileForm_24162006 form = new ProfileForm_24162006();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        form.setMonthlyBudgetLimit(user.getMonthlyBudgetLimit());

        model.addAttribute("user", user);
        model.addAttribute("profileForm", form);
        model.addAttribute("wallets", walletService.findByUserId(user.getUserId()));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm_24162006 profileForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User_24162006 sessionUser = (User_24162006) session.getAttribute("currentUser");
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", sessionUser);
            model.addAttribute("wallets", walletService.findByUserId(sessionUser.getUserId()));
            return "profile";
        }
        try {
            User_24162006 updated = userService.updateProfile(sessionUser.getUserId(), profileForm);
            session.setAttribute("currentUser", updated);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ cá nhân thành công.");
            return "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("user", sessionUser);
            model.addAttribute("wallets", walletService.findByUserId(sessionUser.getUserId()));
            model.addAttribute("errorMessage", ex.getMessage());
            return "profile";
        }
    }
}
