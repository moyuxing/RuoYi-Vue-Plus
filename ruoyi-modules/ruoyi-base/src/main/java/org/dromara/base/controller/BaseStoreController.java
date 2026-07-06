package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseStoreBo;
import org.dromara.base.domain.vo.BaseStoreVo;
import org.dromara.base.service.IBaseStoreService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 店铺Controller
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/store")
public class BaseStoreController extends BaseController {

    private final IBaseStoreService baseStoreService;

    /**
     * 查询店铺列表
     */
    @SaCheckPermission("base:store:list")
    @GetMapping("/list")
    public R<PageResult<BaseStoreVo>> list(BaseStoreBo bo, PageQuery pageQuery) {
        return R.ok(baseStoreService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出店铺列表
     */
    @SaCheckPermission("base:store:export")
    @Log(title = "店铺", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseStoreBo bo, HttpServletResponse response) {
        List<BaseStoreVo> list = baseStoreService.queryList(bo);
        ExcelBuilder.of(list, BaseStoreVo.class).sheetName("店铺").toResponse(response);
    }

    /**
     * 获取店铺详细信息
     *
     * @param storeId 店铺ID
     */
    @SaCheckPermission("base:store:query")
    @GetMapping("/{storeId}")
    public R<BaseStoreVo> getInfo(@NotNull(message = "主键不能为空")
                                   @PathVariable("storeId") Long storeId) {
        return R.ok(baseStoreService.queryById(storeId));
    }

    /**
     * 新增店铺
     */
    @SaCheckPermission("base:store:add")
    @Log(title = "店铺", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseStoreBo bo) {
        return toAjax(baseStoreService.insertByBo(bo));
    }

    /**
     * 修改店铺
     */
    @SaCheckPermission("base:store:edit")
    @Log(title = "店铺", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseStoreBo bo) {
        return toAjax(baseStoreService.updateByBo(bo));
    }

    /**
     * 删除店铺
     *
     * @param storeIds 店铺ID串
     */
    @SaCheckPermission("base:store:remove")
    @Log(title = "店铺", businessType = BusinessType.DELETE)
    @DeleteMapping("/{storeIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] storeIds) {
        return toAjax(baseStoreService.deleteWithValidByIds(Arrays.asList(storeIds), true));
    }

}
