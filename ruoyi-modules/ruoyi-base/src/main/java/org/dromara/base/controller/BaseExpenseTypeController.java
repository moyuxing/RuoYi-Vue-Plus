package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.tree.Tree;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseExpenseTypeBo;
import org.dromara.base.domain.vo.BaseExpenseTypeVo;
import org.dromara.base.service.IBaseExpenseTypeService;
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
 * 费用类型Controller
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/expenseType")
public class BaseExpenseTypeController extends BaseController {

    private final IBaseExpenseTypeService baseExpenseTypeService;

    /**
     * 查询费用类型列表
     */
    @SaCheckPermission("base:expenseType:list")
    @GetMapping("/list")
    public R<List<BaseExpenseTypeVo>> list(BaseExpenseTypeBo bo) {
        List<BaseExpenseTypeVo> list = baseExpenseTypeService.queryList(bo);
        return R.ok(list);
    }

    /**
     * 查询费用类型树
     */
    @SaCheckPermission("base:expenseType:list")
    @GetMapping("/tree")
    public R<List<Tree<Long>>> tree(BaseExpenseTypeBo bo) {
        return R.ok(baseExpenseTypeService.selectTreeList(bo));
    }

    /**
     * 导出费用类型列表
     */
    @SaCheckPermission("base:expenseType:export")
    @Log(title = "费用类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseExpenseTypeBo bo, HttpServletResponse response) {
        List<BaseExpenseTypeVo> list = baseExpenseTypeService.queryList(bo);
        ExcelBuilder.of(list, BaseExpenseTypeVo.class).sheetName("费用类型").toResponse(response);
    }

    /**
     * 获取费用类型详细信息
     */
    @SaCheckPermission("base:expenseType:query")
    @GetMapping("/{expenseTypeId}")
    public R<BaseExpenseTypeVo> getInfo(@NotNull(message = "主键不能为空")
                                         @PathVariable("expenseTypeId") Long expenseTypeId) {
        return R.ok(baseExpenseTypeService.queryById(expenseTypeId));
    }

    /**
     * 新增费用类型
     */
    @SaCheckPermission("base:expenseType:add")
    @Log(title = "费用类型", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseExpenseTypeBo bo) {
        if (!baseExpenseTypeService.checkTypeNameUnique(bo)) {
            return R.fail("新增类型'" + bo.getTypeName() + "'失败，类型名称已存在");
        }
        return toAjax(baseExpenseTypeService.insertByBo(bo));
    }

    /**
     * 修改费用类型
     */
    @SaCheckPermission("base:expenseType:edit")
    @Log(title = "费用类型", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseExpenseTypeBo bo) {
        if (!baseExpenseTypeService.checkTypeNameUnique(bo)) {
            return R.fail("修改类型'" + bo.getTypeName() + "'失败，类型名称已存在");
        }
        return toAjax(baseExpenseTypeService.updateByBo(bo));
    }

    /**
     * 删除费用类型
     */
    @SaCheckPermission("base:expenseType:remove")
    @Log(title = "费用类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{expenseTypeIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] expenseTypeIds) {
        return toAjax(baseExpenseTypeService.deleteWithValidByIds(Arrays.asList(expenseTypeIds), true));
    }

}
