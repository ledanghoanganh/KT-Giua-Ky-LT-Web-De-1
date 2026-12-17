package vn.hcmute.finance24162006.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hcmute.finance24162006.entity.User_24162006;

import java.util.Optional;

public interface UserRepository_24162006 extends JpaRepository<User_24162006, Long> {

    Optional<User_24162006> findByUsernameIgnoreCase(String username);

    Optional<User_24162006> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
}
