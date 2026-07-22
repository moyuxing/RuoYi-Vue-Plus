package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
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
import org.dromara.system.domain.bo.SysTenantBo;
import org.dromara.system.domain.vo.SysTenantCreateResultVo;
import org.dromara.system.domain.vo.SysTenantVo;
import org.dromara.system.service.ISysTenantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 租户管理。
 *
 * @author codex
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/tenant")
public class SysTenantController extends BaseController {

    private final ISysTenantService tenantService;

    /**
     * 分页查询租户列表。
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 租户分页数据
     */
    @SaCheckPermission("system:tenant:list")
    @GetMapping("/list")
    public R<PageResult<SysTenantVo>> list(SysTenantBo bo, PageQuery pageQuery) {
        return R.ok(tenantService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出租户列表。
     *
     * @param bo       查询条件
     * @param response 响应流
     */
    @SaCheckPermission("system:tenant:export")
    @Log(title = "租户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(SysTenantBo bo, HttpServletResponse response) {
        List<SysTenantVo> list = tenantService.queryList(bo);
        ExcelBuilder.of(list, SysTenantVo.class).sheetName("租户管理").toResponse(response);
    }

    /**
     * 查询租户详情。
     *
     * @param tenantId 租户ID
     * @return 租户详情
     */
    @SaCheckPermission("system:tenant:query")
    @GetMapping("/{tenantId}")
    public R<SysTenantVo> getInfo(@NotNull(message = "租户ID不能为空")
                                  @PathVariable Long tenantId) {
        return R.ok(tenantService.queryById(tenantId));
    }

    /**
     * 新增租户，同时创建数据源配置和默认 SnailAI 应用配置。
     *
     * @param bo 租户信息
     * @return 操作结果
     */
    @SaCheckPermission("system:tenant:add")
    @Log(title = "租户管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping()
    public R<SysTenantCreateResultVo> add(@Validated(AddGroup.class) @RequestBody SysTenantBo bo) {
        return R.ok(tenantService.insertByBo(bo));
    }

    /**
     * 修改租户资料、数据源配置和 SnailAI 应用配置。
     *
     * @param bo 租户信息
     * @return 操作结果
     */
    @SaCheckPermission("system:tenant:edit")
    @Log(title = "租户管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody SysTenantBo bo) {
        return toAjax(tenantService.updateByBo(bo));
    }

    /**
     * 修改租户状态。
     *
     * @param bo 租户状态信息
     * @return 操作结果
     */
    @SaCheckPermission("system:tenant:edit")
    @Log(title = "租户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody SysTenantBo bo) {
        return toAjax(tenantService.updateTenantStatus(bo.getTenantId(), bo.getStatus()));
    }

    /**
     * 重新从 master 加载租户注册表并注册数据源。
     *
     * @return 操作结果
     */
    @SaCheckPermission("system:tenant:edit")
    @Log(title = "租户管理", businessType = BusinessType.UPDATE)
    @PostMapping("/refresh")
    public R<Void> refresh() {
        return toAjax(tenantService.refreshTenantRegistry());
    }

    /**
     * Initialize a tenant database.
     *
     * @param tenantCode tenant code
     * @return result
     */
    @SaCheckPermission("system:tenant:edit")
    @Log(title = "租户管理", businessType = BusinessType.UPDATE)
    @PostMapping("/{tenantCode}/init-db")
    public R<Void> initDb(@PathVariable String tenantCode) {
        return toAjax(tenantService.initializeTenantDatabase(tenantCode));
    }

    /**
     * Drop and initialize a tenant database.
     *
     * @param tenantCode tenant code
     * @return result
     */
    @SaCheckPermission("system:tenant:edit")
    @Log(title = "绉熸埛绠＄悊", businessType = BusinessType.UPDATE)
    @PostMapping("/{tenantCode}/reinit-db")
    public R<Void> reinitDb(@PathVariable String tenantCode) {
        return toAjax(tenantService.reinitializeTenantDatabase(tenantCode));
    }

    /**
     * 删除租户配置。
     *
     * @param tenantIds 租户ID列表
     * @return 操作结果
     */
    @SaCheckPermission("system:tenant:remove")
    @Log(title = "租户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{tenantIds}")
    public R<Void> remove(@NotEmpty(message = "租户ID不能为空")
                          @PathVariable Long[] tenantIds) {
        return toAjax(tenantService.deleteWithValidByIds(List.of(tenantIds)));
    }
}
