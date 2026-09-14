package com.petlife.life.front.module.file.util;

import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

public class FileTypeValidator {
    private static final Tika tika = new Tika();
    // 定义允许的文件类型MIME白名单
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "application/pdf",
            "text/plain"
    );

    /**
     * 验证文件的实际类型是否被允许
     * @param file 文件对象（可以是完整文件或第一个分片）
     * @return 是否通过验证
     */
    public static boolean validateFileType(MultipartFile file) throws IOException {
        // 使用Tika检测真实的MIME类型，仅读取文件开头部分，高效
        String detectedMimeType = tika.detect(file.getInputStream());
        return ALLOWED_MIME_TYPES.contains(detectedMimeType);
    }
}
