package vn.hcmute.finance24162006.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginForm_24162006 {

    @NotBlank(message = "Vui lòng nhập tên đăng nhập hoặc email")
    private String username;

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
