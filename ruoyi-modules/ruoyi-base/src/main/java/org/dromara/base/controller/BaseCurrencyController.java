package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseCurrencyBo;
import org.dromara.base.domain.vo.BaseCurrencyVo;
import org.dromara.base.service.IBaseCurrencyService;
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
@RequestMapping("/base/currency")
public class BaseCurrencyController extends BaseController {

    private final IBaseCurrencyService baseCurrencyService;

    @SaCheckPermission("base:currency:list")
    @GetMapping("/list")
    public R<PageResult<BaseCurrencyVo>> list(BaseCurrencyBo bo, PageQuery pageQuery) {
        return R.ok(baseCurrencyService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("base:currency:export")
    @Log(title = "币种", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseCurrencyBo bo, HttpServletResponse response) {
        List<BaseCurrencyVo> list = baseCurrencyService.queryList(bo);
        ExcelBuilder.of(list, BaseCurrencyVo.class).sheetName("币种").toResponse(response);
    }

    @SaCheckPermission("base:currency:query")
    @GetMapping("/{currencyId}")
    public R<BaseCurrencyVo> getInfo(@NotNull(message = "主键不能为空")
                                      @PathVariable("currencyId") Long currencyId) {
        return R.ok(baseCurrencyService.queryById(currencyId));
    }

    @SaCheckPermission("base:currency:add")
    @Log(title = "币种", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseCurrencyBo bo) {
        return toAjax(baseCurrencyService.insertByBo(bo));
    }

    @SaCheckPermission("base:currency:edit")
    @Log(title = "币种", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseCurrencyBo bo) {
        return toAjax(baseCurrencyService.updateByBo(bo));
    }

    @SaCheckPermission("base:currency:remove")
    @Log(title = "币种", businessType = BusinessType.DELETE)
    @DeleteMapping("/{currencyIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] currencyIds) {
        return toAjax(baseCurrencyService.deleteWithValidByIds(Arrays.asList(currencyIds), true));
    }

}
