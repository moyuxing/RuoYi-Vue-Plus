package org.dromara.dataCenter.reader;

import cn.hutool.poi.excel.sax.Excel03SaxReader;
import cn.hutool.poi.excel.sax.Excel07SaxReader;
import cn.hutool.poi.excel.sax.ExcelSaxReader;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

/**
 * Excel文件读取器
 * 基于Hutool SAX（事件驱动）模式读取，内存友好，支持大文件
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class MyExcelReader extends MyReader {

    private ExcelSaxReader excelSaxReader;

    public MyExcelReader(MultipartFile file, MyRowHandler myRowHandler) {
        super(file, myRowHandler);
        if (file.getOriginalFilename() != null && file.getOriginalFilename().endsWith(".xlsx")) {
            excelSaxReader = new Excel07SaxReader(myRowHandler);
        } else {
            excelSaxReader = new Excel03SaxReader(myRowHandler);
        }
    }

    @Override
    protected void beforeRead() throws Exception {
        myRowHandler.beforeRead();
    }

    @Override
    public void read() throws Exception {
        File tempFile = File.createTempFile("excel_", ".xlsx");
        try {
            file.transferTo(tempFile);
            excelSaxReader.read(tempFile.getAbsolutePath());
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    @Override
    protected void afterRead() throws Exception {
        try {
            myRowHandler.afterRead();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
