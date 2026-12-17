package vn.hcmute.finance24162006.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.hcmute.finance24162006.service.FileStorageService_24162006;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl_24162006 implements FileStorageService_24162006 {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp", "svg");
    private static final Set<String> SAMPLE_FILENAMES = Set.of(
            "bien-lai-hoc-phi-hk1-2026-2027.svg",
            "hoa-don-tien-phong-12-2026.svg",
            "bien-lai-hoc-bong-hk1.svg",
            "bien-lai-mua-giao-trinh.svg"
    );

    private final Path proofsRoot;

    public FileStorageServiceImpl_24162006(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.proofsRoot = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("proofs");
    }

    @Override
    public String storeProofImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn tệp hình minh chứng hợp lệ.");
        }
        String original = file.getOriginalFilename() == null ? "proof.png" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String extension = extractExtension(original);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Chỉ hỗ trợ định dạng ảnh: png, jpg, jpeg, gif, webp, svg.");
        }
        String sanitized = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID().toString().substring(0, 8) + "_" + sanitized;
        try {
            Files.createDirectories(proofsRoot);
            Path destination = proofsRoot.resolve(storedName).normalize();
            if (!destination.startsWith(proofsRoot)) {
                throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/proofs/" + storedName;
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu hình minh chứng: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void deleteProofImageIfCustom(String webPath) {
        if (webPath == null || !webPath.startsWith("/uploads/proofs/")) {
            return;
        }
        String filename = webPath.substring("/uploads/proofs/".length());
        if (filename.isBlank() || SAMPLE_FILENAMES.contains(filename)) {
            return;
        }
        try {
            Path target = proofsRoot.resolve(filename).normalize();
            if (target.startsWith(proofsRoot)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
        }
    }

    private String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase();
    }
}
