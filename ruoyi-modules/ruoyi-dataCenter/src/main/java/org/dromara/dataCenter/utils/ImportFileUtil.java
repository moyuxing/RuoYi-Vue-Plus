package org.dromara.dataCenter.utils;

import cn.hutool.core.io.FileUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 导入文件工具类
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class ImportFileUtil {

    /**
     * 保存MultipartFile到指定目录
     *
     * @param file      上传的文件
     * @param directory 目标目录（相对于用户目录）
     * @param fileName  文件名
     */
    public static void saveMultipartFile(MultipartFile file, String directory, String fileName) {
        try {
            String userHome = System.getProperty("user.home");
            String saveDir = userHome + File.separator + "import_files";
            if (directory != null && !directory.isEmpty()) {
                saveDir = saveDir + File.separator + directory;
            }
            File dir = new File(saveDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File targetFile = new File(dir, fileName);
            file.transferTo(targetFile);
        } catch (IOException e) {
            throw new RuntimeException("保存文件失败: " + fileName, e);
        }
    }
}
