package org.dromara.dataCenter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.dromara.dataCenter.domain.bo.TableLogBo;
import org.dromara.dataCenter.domain.vo.TableLogVo;
import org.dromara.dataCenter.service.ITableLogService;
import org.dromara.system.api.OssService;
import org.dromara.system.api.domain.OssDTO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 导入日志Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/dataCenter/tableLog")
public class TableLogController extends BaseController {

    private final ITableLogService tableLogService;
    private final OssService ossService;

    /**
     * 分页查询导入日志
     */
    @SaCheckPermission("dataCenter:tableLog:list")
    @GetMapping("/list")
    public R<PageResult<TableLogVo>> list(TableLogBo bo, PageQuery pageQuery) {
        return R.ok(tableLogService.queryPageList(bo, pageQuery));
    }

    /**
     * 删除导入日志
     *
     * @param ids 日志ID数组
     */
    @SaCheckPermission("dataCenter:tableLog:remove")
    @Log(title = "导入日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(tableLogService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 下载原始文件（通过ossId）
     *
     * @param id 日志ID
     */
    @SaCheckPermission("dataCenter:tableLog:download")
    @Log(title = "导入日志", businessType = BusinessType.OTHER)
    @GetMapping("/{id}/download")
    public R<String> download(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {
        TableLogVo logVo = tableLogService.queryById(id);
        if (logVo == null || logVo.getOssId() == null) {
            return R.fail("未找到对应的文件记录");
        }
        List<OssDTO> ossList = ossService.selectByIds(logVo.getOssId().toString());
        if (ossList.isEmpty()) {
            return R.fail("OSS文件不存在");
        }
        return R.ok(ossList.get(0).getUrl());
    }
}
