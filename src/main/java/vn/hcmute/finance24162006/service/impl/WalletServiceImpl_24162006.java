package vn.hcmute.finance24162006.service.impl;

import org.springframework.stereotype.Service;
import vn.hcmute.finance24162006.entity.Wallet_24162006;
import vn.hcmute.finance24162006.repository.WalletRepository_24162006;
import vn.hcmute.finance24162006.service.WalletService_24162006;

import java.util.List;

@Service
public class WalletServiceImpl_24162006 implements WalletService_24162006 {

    private final WalletRepository_24162006 walletRepository;

    public WalletServiceImpl_24162006(WalletRepository_24162006 walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    public List<Wallet_24162006> findByUserId(Long userId) {
        return walletRepository.findByUserUserIdOrderByWalletIdAsc(userId);
    }
}
