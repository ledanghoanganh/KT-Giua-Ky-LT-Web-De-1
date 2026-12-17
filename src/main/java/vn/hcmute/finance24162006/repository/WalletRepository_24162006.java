package vn.hcmute.finance24162006.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hcmute.finance24162006.entity.Wallet_24162006;

import java.util.List;

public interface WalletRepository_24162006 extends JpaRepository<Wallet_24162006, Long> {

    List<Wallet_24162006> findByUserUserIdOrderByWalletIdAsc(Long userId);
}
