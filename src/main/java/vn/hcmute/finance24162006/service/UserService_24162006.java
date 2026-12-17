package vn.hcmute.finance24162006.service;

import vn.hcmute.finance24162006.dto.ProfileForm_24162006;
import vn.hcmute.finance24162006.dto.RegisterForm_24162006;
import vn.hcmute.finance24162006.entity.User_24162006;

import java.util.Optional;

public interface UserService_24162006 {

    User_24162006 register(RegisterForm_24162006 form);

    Optional<User_24162006> authenticate(String usernameOrEmail, String rawPassword);

    Optional<User_24162006> findById(Long userId);

    User_24162006 updateProfile(Long userId, ProfileForm_24162006 form);
}
