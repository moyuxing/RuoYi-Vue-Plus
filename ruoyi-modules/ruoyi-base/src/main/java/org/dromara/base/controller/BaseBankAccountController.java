package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseBankAccountBo;
import org.dromara.base.domain.vo.BaseBankAccountVo;
import org.dromara.base.service.IBaseBankAccountService;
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

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/bankAccount")
public class BaseBankAccountController extends BaseController {

    private final IBaseBankAccountService baseBankAccountService;

    @SaCheckPermission("base:bankAccount:list")
    @GetMapping("/list")
    public R<PageResult<BaseBankAccountVo>> list(BaseBankAccountBo bo, PageQuery pageQuery) {
        return R.ok(baseBankAccountService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("base:bankAccount:export")
    @Log(title = "银行账户", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseBankAccountBo bo, HttpServletResponse response) {
        List<BaseBankAccountVo> list = baseBankAccountService.queryList(bo);
        ExcelBuilder.of(list, BaseBankAccountVo.class).sheetName("银行账户").toResponse(response);
    }

    @SaCheckPermission("base:bankAccount:query")
    @GetMapping("/{accountId}")
    public R<BaseBankAccountVo> getInfo(@NotNull(message = "主键不能为空")
                                         @PathVariable("accountId") Long accountId) {
        return R.ok(baseBankAccountService.queryById(accountId));
    }

    @SaCheckPermission("base:bankAccount:add")
    @Log(title = "银行账户", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseBankAccountBo bo) {
        return toAjax(baseBankAccountService.insertByBo(bo));
    }

    @SaCheckPermission("base:bankAccount:edit")
    @Log(title = "银行账户", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseBankAccountBo bo) {
        return toAjax(baseBankAccountService.updateByBo(bo));
    }

    @SaCheckPermission("base:bankAccount:remove")
    @Log(title = "银行账户", businessType = BusinessType.DELETE)
    @DeleteMapping("/{accountIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] accountIds) {
        return toAjax(baseBankAccountService.deleteWithValidByIds(Arrays.asList(accountIds), true));
    }

}
