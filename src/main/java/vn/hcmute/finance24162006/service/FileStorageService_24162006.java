package vn.hcmute.finance24162006.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService_24162006 {

    String storeProofImage(MultipartFile file);

    void deleteProofImageIfCustom(String webPath);
}
