package com.example.back.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUtil {

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 文件
     * @param directory 子目录
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    public String uploadFile(MultipartFile file, String directory) throws IOException {
        // 创建目录
        String dirPath = uploadPath + File.separator + directory;
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        // 获取原始文件名和扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 生成新的文件名
        String newFilename = UUID.randomUUID().toString() + extension;
        String filePath = dirPath + File.separator + newFilename;

        // 保存文件
        File dest = new File(filePath);
        file.transferTo(dest);

        // 返回文件访问路径
        return directory + "/" + newFilename;
    }

    /**
     * 删除文件
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }

        String filePath = uploadPath + File.separator + fileUrl.replace("/", File.separator);
        File file = new File(filePath);
        return file.exists() && file.delete();
    }

    /**
     * 获取文件的绝对路径
     * @param fileUrl 文件URL
     * @return 文件的绝对路径
     */
    public String getAbsolutePath(String fileUrl) {
        return uploadPath + File.separator + fileUrl.replace("/", File.separator);
    }
}