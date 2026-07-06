package org.dromara.dataCenter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.bo.TableInfoBo;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.service.IFieldInfoService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 数据表管理Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/dataCenter/tableInfo")
public class TableInfoController extends BaseController {

    private final ITableInfoService tableInfoService;
    private final IFieldInfoService fieldInfoService;

    /**
     * 分页查询表列表
     */
    @SaCheckPermission("dataCenter:tableInfo:list")
    @GetMapping("/list")
    public R<PageResult<TableInfoVo>> list(TableInfoBo bo, PageQuery pageQuery) {
        return R.ok(tableInfoService.queryPageList(bo, pageQuery));
    }

    /**
     * 获取表详情（含字段列表）
     *
     * @param id 表ID
     */
    @SaCheckPermission("dataCenter:tableInfo:query")
    @GetMapping("/{id}")
    public R<TableInfoVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        TableInfoVo vo = tableInfoService.queryById(id);
        if (vo != null) {
            List<FieldInfoVo> fieldInfos = fieldInfoService.queryListByTableId(id);
            vo.setFieldInfoList(fieldInfos);
        }
        return R.ok(vo);
    }

    /**
     * 删除表（含DROP TABLE）
     *
     * @param ids 表ID数组
     */
    @SaCheckPermission("dataCenter:tableInfo:remove")
    @Log(title = "数据表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(tableInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 上传文件解析表头（返回字段列表供前端预览）
     *
     * @param file          上传的文件
     * @param sheetIndex    Sheet索引
     * @param titleRowStart 标题行号
     * @param dataRowStart  数据起始行号
     */
    @SaCheckPermission("dataCenter:tableInfo:upload")
    @Log(title = "数据表", businessType = BusinessType.OTHER)
    @PostMapping("/uploadFile")
    public R<List<FieldInfo>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Integer sheetIndex,
            @RequestParam(required = false, defaultValue = "1") Integer titleRowStart,
            @RequestParam(required = false, defaultValue = "2") Integer dataRowStart) {
        List<FieldInfo> fieldInfos = tableInfoService.parseFile(file, sheetIndex, titleRowStart, dataRowStart);
        return R.ok(fieldInfos);
    }

    /**
     * 确认建表（提交字段配置，执行CREATE TABLE）
     */
    @SaCheckPermission("dataCenter:tableInfo:create")
    @Log(title = "数据表", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping("/createTable")
    public R<Void> createTable(@Validated(AddGroup.class) @RequestBody TableInfoBo bo) {
        tableInfoService.createTable(bo);
        return R.ok();
    }

    /**
     * 修改表结构（比对字段变更，执行ALTER TABLE）
     */
    @SaCheckPermission("dataCenter:tableInfo:edit")
    @Log(title = "数据表", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/updateTable")
    public R<Void> updateTable(@Validated(EditGroup.class) @RequestBody TableInfoBo bo) {
        return toAjax(tableInfoService.updateTable(bo));
    }
}
