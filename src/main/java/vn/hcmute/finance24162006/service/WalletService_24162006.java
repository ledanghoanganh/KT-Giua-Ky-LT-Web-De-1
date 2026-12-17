package vn.hcmute.finance24162006.service;

import vn.hcmute.finance24162006.entity.Wallet_24162006;

import java.util.List;

public interface WalletService_24162006 {

    List<Wallet_24162006> findByUserId(Long userId);
}
