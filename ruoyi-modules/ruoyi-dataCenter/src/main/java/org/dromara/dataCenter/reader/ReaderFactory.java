package org.dromara.dataCenter.reader;

import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件读取器工厂
 * 根据文件后缀分发到不同的Reader实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class ReaderFactory {

    /**
     * 根据文件名后缀获取对应的Reader
     *
     * @param file         上传的文件
     * @param myRowHandler 行处理器
     * @return MyReader实例
     */
    public static MyReader getMyReader(MultipartFile file, MyRowHandler myRowHandler) {
        String fileName = file.getOriginalFilename();
        if (fileName != null && fileName.toLowerCase().endsWith(".csv")) {
            return new MyCsvReader(file, myRowHandler);
        } else {
            return new MyExcelReader(file, myRowHandler);
        }
    }
}
