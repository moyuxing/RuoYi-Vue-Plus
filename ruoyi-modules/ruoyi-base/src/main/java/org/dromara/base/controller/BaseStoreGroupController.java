package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.tree.Tree;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseStoreGroupBo;
import org.dromara.base.domain.vo.BaseStoreGroupVo;
import org.dromara.base.service.IBaseStoreGroupService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 店铺分组Controller
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/storeGroup")
public class BaseStoreGroupController extends BaseController {

    private final IBaseStoreGroupService baseStoreGroupService;

    /**
     * 查询店铺分组列表
     */
    @SaCheckPermission("base:storeGroup:list")
    @GetMapping("/list")
    public R<List<BaseStoreGroupVo>> list(BaseStoreGroupBo bo) {
        List<BaseStoreGroupVo> list = baseStoreGroupService.queryList(bo);
        return R.ok(list);
    }

    /**
     * 查询店铺分组树
     */
    @SaCheckPermission("base:storeGroup:list")
    @GetMapping("/tree")
    public R<List<Tree<Long>>> tree(BaseStoreGroupBo bo) {
        return R.ok(baseStoreGroupService.selectTreeList(bo));
    }

    /**
     * 导出店铺分组列表
     */
    @SaCheckPermission("base:storeGroup:export")
    @Log(title = "店铺分组", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseStoreGroupBo bo, HttpServletResponse response) {
        List<BaseStoreGroupVo> list = baseStoreGroupService.queryList(bo);
        ExcelBuilder.of(list, BaseStoreGroupVo.class).sheetName("店铺分组").toResponse(response);
    }

    /**
     * 获取店铺分组详细信息
     *
     * @param groupId 分组ID
     */
    @SaCheckPermission("base:storeGroup:query")
    @GetMapping("/{groupId}")
    public R<BaseStoreGroupVo> getInfo(@NotNull(message = "主键不能为空")
                                        @PathVariable("groupId") Long groupId) {
        return R.ok(baseStoreGroupService.queryById(groupId));
    }

    /**
     * 新增店铺分组
     */
    @SaCheckPermission("base:storeGroup:add")
    @Log(title = "店铺分组", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseStoreGroupBo bo) {
        if (!baseStoreGroupService.checkGroupNameUnique(bo)) {
            return R.fail("新增分组'" + bo.getGroupName() + "'失败，分组名称已存在");
        }
        return toAjax(baseStoreGroupService.insertByBo(bo));
    }

    /**
     * 修改店铺分组
     */
    @SaCheckPermission("base:storeGroup:edit")
    @Log(title = "店铺分组", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseStoreGroupBo bo) {
        if (!baseStoreGroupService.checkGroupNameUnique(bo)) {
            return R.fail("修改分组'" + bo.getGroupName() + "'失败，分组名称已存在");
        }
        return toAjax(baseStoreGroupService.updateByBo(bo));
    }

    /**
     * 删除店铺分组
     *
     * @param groupIds 分组ID串
     */
    @SaCheckPermission("base:storeGroup:remove")
    @Log(title = "店铺分组", businessType = BusinessType.DELETE)
    @DeleteMapping("/{groupIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] groupIds) {
        return toAjax(baseStoreGroupService.deleteWithValidByIds(Arrays.asList(groupIds), true));
    }

}
