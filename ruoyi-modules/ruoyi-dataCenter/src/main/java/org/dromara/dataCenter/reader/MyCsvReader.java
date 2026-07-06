package org.dromara.dataCenter.reader;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReadConfig;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.StrUtil;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.Charset;

/**
 * CSV文件读取器
 * 基于Hutool CsvReader流式读取，支持多种编码自动检测
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class MyCsvReader extends MyReader {

    public MyCsvReader(MultipartFile file, MyRowHandler myRowHandler) {
        super(file, myRowHandler);
    }

    @Override
    protected void beforeRead() throws Exception {
        myRowHandler.beforeRead();
    }

    @Override
    public void read() throws Exception {
        TableInfoVo tableInfoVo = myRowHandler.getTableInfoVo();
        Charset charset = detectCharset(tableInfoVo);

        try (InputStream is = file.getInputStream()) {
            Reader reader = IoUtil.getReader(is, charset);
            CsvReadConfig config = new CsvReadConfig().setSkipEmptyRows(true);
            CsvData csvData = CsvUtil.getReader(reader, config).read();

            // 处理标题行（标题行号从1开始，但csvData行索引从0开始）
            int titleRowIndex = myRowHandler.getTitleRowStart() - 1;
            if (titleRowIndex >= 0 && titleRowIndex < csvData.getRowCount()) {
                myRowHandler.buildTitleMapFromCsv(csvData.getRow(titleRowIndex));
            }

            // 处理数据行（从dataRowStart开始）
            int dataStartIndex = myRowHandler.getDataRowStart() - 1;
            for (int i = Math.max(dataStartIndex, 0); i < csvData.getRowCount(); i++) {
                myRowHandler.handle(csvData.getRow(i));
            }

            // CSV需要手动触发doAfterAllAnalysed
            myRowHandler.doAfterAllAnalysed();
        }
    }

    /**
     * 检测文件编码
     */
    private Charset detectCharset(TableInfoVo tableInfoVo) {
        // 优先使用TableInfo配置的编码
        if (tableInfoVo != null && StrUtil.isNotEmpty(tableInfoVo.getEncoding())) {
            return Charset.forName(tableInfoVo.getEncoding());
        }
        // 默认UTF-8
        return Charset.forName("UTF-8");
    }

    @Override
    protected void afterRead() throws Exception {
        myRowHandler.afterRead();
    }
}
