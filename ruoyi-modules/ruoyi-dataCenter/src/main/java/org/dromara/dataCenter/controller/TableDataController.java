package org.dromara.dataCenter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.ImportResult;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.service.ITableDataService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 动态表数据Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/dataCenter/tableData")
public class TableDataController extends BaseController {

    private final ITableDataService tableDataService;
    private final ITableInfoService tableInfoService;

    /**
     * 分页查询动态表数据
     */
    @SaCheckPermission("dataCenter:tableData:list")
    @GetMapping("/list")
    public R<PageResult<Map<String, Object>>> list(TableDataBo bo, PageQuery pageQuery) {
        return R.ok(tableDataService.queryDataPageList(bo, pageQuery));
    }

    /**
     * 导入Excel/CSV数据
     */
    @SaCheckPermission("dataCenter:tableData:import")
    @Log(title = "数据导入", businessType = BusinessType.IMPORT)
    @RepeatSubmit
    @PostMapping("/importExcel")
    public R<ImportResult> importExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "tableId", required = false) Long tableId,
            @RequestParam(value = "tableNumber", required = false) String tableNumber,
            @RequestParam(value = "siteId", required = false) Long siteId,
            @RequestParam(value = "sheetIndex", required = false) Integer sheetIndex,
            @RequestParam(value = "titleRowStart", required = false) Integer titleRowStart,
            @RequestParam(value = "dataRowStart", required = false) Integer dataRowStart,
            @RequestParam(value = "beginDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beginDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        TableInfoVo tableInfoVo = tableInfoService.queryByIdOrTableNumber(tableId, tableNumber);
        if (tableInfoVo == null) {
            return R.fail("数据表信息不存在");
        }
        TableDataBo bo = new TableDataBo();
        bo.setTableId(tableInfoVo.getId());
        bo.setSiteId(siteId);
        bo.setSheetIndex(sheetIndex);
        bo.setTitleRowStart(titleRowStart);
        bo.setDataRowStart(dataRowStart);
        bo.setBeginDate(beginDate);
        bo.setEndDate(endDate);
        ImportResult result = tableDataService.importFile(file, tableInfoVo, bo);
        return result.isSuccess() ? R.ok(result) : R.fail(result.getErrorMsg());
    }

    /**
     * 按ID删除数据
     */
    @SaCheckPermission("dataCenter:tableData:remove")
    @Log(title = "数据删除", businessType = BusinessType.DELETE)
    @DeleteMapping("/delete")
    public R<Void> delete(
            @RequestParam("ids") @NotEmpty(message = "主键不能为空") List<Long> ids,
            @RequestParam("tableId") Long tableId) {
        return toAjax(tableDataService.deleteWithValidByIds(ids, tableId, true));
    }

    /**
     * 按批次号删除
     */
    @SaCheckPermission("dataCenter:tableData:remove")
    @Log(title = "数据删除", businessType = BusinessType.DELETE)
    @DeleteMapping("/deleteByBatch")
    public R<Void> deleteByBatch(
            @RequestParam("tableId") Long tableId,
            @RequestParam("batchNo") String batchNo) {
        return toAjax(tableDataService.deleteByBatchNo(tableId, batchNo));
    }

    /**
     * CSV流式导出
     */
    @SaCheckPermission("dataCenter:tableData:export")
    @Log(title = "数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/exportData")
    public void exportData(@RequestBody TableDataBo bo, HttpServletResponse response) {
        tableDataService.exportData(bo, response);
    }
}
