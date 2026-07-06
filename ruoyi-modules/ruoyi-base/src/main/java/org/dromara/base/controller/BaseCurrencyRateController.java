package org.dromara.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.bo.BaseCurrencyRateBo;
import org.dromara.base.domain.vo.BaseCurrencyRateVo;
import org.dromara.base.service.IBaseCurrencyRateService;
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
@RequestMapping("/base/currencyRate")
public class BaseCurrencyRateController extends BaseController {

    private final IBaseCurrencyRateService baseCurrencyRateService;

    @SaCheckPermission("base:currencyRate:list")
    @GetMapping("/list")
    public R<PageResult<BaseCurrencyRateVo>> list(BaseCurrencyRateBo bo, PageQuery pageQuery) {
        return R.ok(baseCurrencyRateService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("base:currencyRate:export")
    @Log(title = "汇率", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseCurrencyRateBo bo, HttpServletResponse response) {
        List<BaseCurrencyRateVo> list = baseCurrencyRateService.queryList(bo);
        ExcelBuilder.of(list, BaseCurrencyRateVo.class).sheetName("汇率").toResponse(response);
    }

    @SaCheckPermission("base:currencyRate:query")
    @GetMapping("/{rateId}")
    public R<BaseCurrencyRateVo> getInfo(@NotNull(message = "主键不能为空")
                                          @PathVariable("rateId") Long rateId) {
        return R.ok(baseCurrencyRateService.queryById(rateId));
    }

    @SaCheckPermission("base:currencyRate:add")
    @Log(title = "汇率", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseCurrencyRateBo bo) {
        return toAjax(baseCurrencyRateService.insertByBo(bo));
    }

    @SaCheckPermission("base:currencyRate:edit")
    @Log(title = "汇率", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseCurrencyRateBo bo) {
        return toAjax(baseCurrencyRateService.updateByBo(bo));
    }

    @SaCheckPermission("base:currencyRate:remove")
    @Log(title = "汇率", businessType = BusinessType.DELETE)
    @DeleteMapping("/{rateIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                           @PathVariable Long[] rateIds) {
        return toAjax(baseCurrencyRateService.deleteWithValidByIds(Arrays.asList(rateIds), true));
    }

}
