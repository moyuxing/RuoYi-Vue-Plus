package org.dromara.dataCenter.reader;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.dromara.dataCenter.utils.ImportFileUtil;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件读取器抽象基类
 * 采用模板方法模式，定义 beforeRead → read → afterRead 生命周期
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
public abstract class MyReader {

    protected MultipartFile file;

    protected MyRowHandler myRowHandler;

    public MyReader(MultipartFile file, MyRowHandler myRowHandler) {
        this.file = file;
        this.myRowHandler = myRowHandler;
    }

    public MultipartFile getFile() {
        return file;
    }

    /**
     * 读取前操作
     */
    protected abstract void beforeRead() throws Exception;

    /**
     * 读取数据
     */
    protected abstract void read() throws Exception;

    /**
     * 读取后操作
     */
    protected abstract void afterRead() throws Exception;

    /**
     * 启动读取流程
     */
    public void start() throws Exception {
        log.debug("读取数据前操作");
        beforeRead();
        log.debug("开始读取处理数据");
        read();
        log.debug("读取导入数据后操作");
        afterRead();
    }

    /**
     * 保存原始文件到磁盘
     */
    @SuppressWarnings("unused")
    protected void saveFile() {
        try {
            if (file == null) {
                log.warn("文件为空，跳过保存");
                return;
            }
            if (myRowHandler == null) {
                log.warn("行处理器为空，跳过保存");
                return;
            }
            String tableName = "unknown_table";
            if (myRowHandler.getTableInfoVo() != null) {
                tableName = myRowHandler.getTableInfoVo().getTableName();
                if (StrUtil.isBlank(tableName)) {
                    tableName = "unknown_table";
                }
            }
            String siteIdStr = "null";
            if (myRowHandler.getTableDataBo() != null) {
                Long siteId = myRowHandler.getTableDataBo().getSiteId();
                if (siteId != null) {
                    siteIdStr = String.valueOf(siteId);
                }
            }
            String batchNumberStr = "null";
            Long batchNumber = myRowHandler.getBatchNumber();
            if (batchNumber != null) {
                batchNumberStr = String.valueOf(batchNumber);
            }
            String originalFileName = file.getOriginalFilename();
            if (StrUtil.isBlank(originalFileName)) {
                originalFileName = "unnamed_file";
            }
            String fileName = tableName + "_" + siteIdStr + "_" + batchNumberStr + "_" + originalFileName;
            fileName = cleanFileName(fileName);
            ImportFileUtil.saveMultipartFile(file, "", fileName);
            log.info("文件保存成功: {}", fileName);
        } catch (Exception e) {
            log.error("保存导入文件失败", e);
        }
    }

    private String cleanFileName(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "unnamed_file";
        }
        return fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

}
