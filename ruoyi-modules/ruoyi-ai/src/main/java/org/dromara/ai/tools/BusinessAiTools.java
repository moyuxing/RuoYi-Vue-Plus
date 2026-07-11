package org.dromara.ai.tools;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.base.domain.bo.BaseBankAccountBo;
import org.dromara.base.domain.bo.BaseCurrencyBo;
import org.dromara.base.domain.bo.BaseCurrencyRateBo;
import org.dromara.base.domain.bo.BaseExpenseTypeBo;
import org.dromara.base.domain.bo.BaseStoreBo;
import org.dromara.base.domain.bo.BaseStoreGroupBo;
import org.dromara.base.domain.vo.BaseBankAccountVo;
import org.dromara.base.domain.vo.BaseCurrencyRateVo;
import org.dromara.base.domain.vo.BaseCurrencyVo;
import org.dromara.base.domain.vo.BaseExpenseTypeVo;
import org.dromara.base.domain.vo.BaseStoreGroupVo;
import org.dromara.base.domain.vo.BaseStoreVo;
import org.dromara.base.service.IBaseBankAccountService;
import org.dromara.base.service.IBaseCurrencyRateService;
import org.dromara.base.service.IBaseCurrencyService;
import org.dromara.base.service.IBaseExpenseTypeService;
import org.dromara.base.service.IBaseStoreGroupService;
import org.dromara.base.service.IBaseStoreService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.bo.TableInfoBo;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.service.IFieldInfoService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.dromara.finance.domain.bo.FinExpenseDetailBo;
import org.dromara.finance.domain.bo.FinParseRuleBo;
import org.dromara.finance.domain.bo.FinParseRuleDetailBo;
import org.dromara.finance.domain.vo.FinExpenseDetailVo;
import org.dromara.finance.domain.vo.FinParseRuleDetailVo;
import org.dromara.finance.domain.vo.FinParseRuleVo;
import org.dromara.finance.service.IFinExpenseDetailService;
import org.dromara.finance.service.IFinParseExecutorService;
import org.dromara.finance.service.IFinParseRuleService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Business tools exposed to Snail AI.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessAiTools {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 100;
    private static final Pattern SQL_IDENTIFIER = Pattern.compile("^[a-z][a-z0-9_]{1,62}$");
    private static final Set<String> DATA_CENTER_RESERVED_FIELDS = Set.of(
        "id", "batch_no", "site_id", "import_time", "create_time", "update_time", "period"
    );

    private final IBaseStoreService storeService;
    private final IBaseStoreGroupService storeGroupService;
    private final IBaseCurrencyService currencyService;
    private final IBaseCurrencyRateService currencyRateService;
    private final IBaseExpenseTypeService expenseTypeService;
    private final IBaseBankAccountService bankAccountService;
    private final ITableInfoService tableInfoService;
    private final IFieldInfoService fieldInfoService;
    private final IFinParseRuleService parseRuleService;
    private final IFinParseExecutorService parseExecutorService;
    private final IFinExpenseDetailService expenseDetailService;

    @Tool(name = "base_store_list", description = "查询店铺列表，可按店铺名称、编码、平台、分组和状态过滤")
    public List<BaseStoreVo> listStores(StoreQueryInput input) {
        BaseStoreBo bo = new BaseStoreBo();
        if (input != null) {
            bo.setStoreName(input.storeName());
            bo.setStoreCode(input.storeCode());
            bo.setPlatform(input.platform());
            bo.setGroupId(input.groupId());
            bo.setStorePlatformName(input.storePlatformName());
            bo.setStatus(input.status());
        }
        return limit(storeService.queryList(bo), input == null ? null : input.limit());
    }

    @Tool(name = "base_store_get", description = "根据店铺ID查询店铺详情")
    public BaseStoreVo getStore(@ToolParam(description = "店铺ID") Long storeId) {
        return storeService.queryById(storeId);
    }

    @Tool(name = "base_store_resolve", description = "根据店铺名称、店铺编码、平台店铺名称或店铺ID解析店铺ID")
    public Long resolveStore(@ToolParam(description = "店铺名称、编码、平台店铺名称或店铺ID") String storeValue) {
        return storeService.resolveStoreId(storeValue);
    }

    @Tool(name = "base_store_create", description = "新增店铺。不会回显或读取店铺密码，敏感凭据请在后台维护")
    public String createStore(StoreWriteInput input) {
        BaseStoreBo bo = toStoreBo(input, false);
        Boolean success = storeService.insertByBo(bo);
        return success ? "店铺创建成功，storeId=" + bo.getStoreId() : "店铺创建失败";
    }

    @Tool(name = "base_store_update", description = "修改店铺基础信息。不会修改店铺密码，敏感凭据请在后台维护")
    public String updateStore(StoreWriteInput input) {
        BaseStoreBo bo = toStoreBo(input, true);
        Boolean success = storeService.updateByBo(bo);
        return success ? "店铺更新成功，storeId=" + bo.getStoreId() : "店铺更新失败";
    }

    @Tool(name = "base_store_group_list", description = "查询店铺分组列表")
    public List<BaseStoreGroupVo> listStoreGroups(StoreGroupQueryInput input) {
        BaseStoreGroupBo bo = new BaseStoreGroupBo();
        if (input != null) {
            bo.setGroupName(input.groupName());
            bo.setGroupCode(input.groupCode());
            bo.setParentId(input.parentId());
            bo.setStatus(input.status());
        }
        List<BaseStoreGroupVo> values = filterStoreGroups(storeGroupService.queryList(bo), input);
        return limit(values, input == null ? null : input.limit());
    }

    @Tool(name = "base_store_group_create", description = "新增店铺分组")
    public String createStoreGroup(StoreGroupWriteInput input) {
        BaseStoreGroupBo bo = toStoreGroupBo(input, false);
        Boolean success = storeGroupService.insertByBo(bo);
        return successWithOptionalId(success, "店铺分组创建", "groupId", bo.getGroupId());
    }

    @Tool(name = "base_store_group_update", description = "修改店铺分组")
    public String updateStoreGroup(StoreGroupWriteInput input) {
        BaseStoreGroupBo bo = toStoreGroupBo(input, true);
        if (bo.getParentId() == null) {
            BaseStoreGroupVo current = requireStoreGroup(bo.getGroupId());
            bo.setParentId(current.getParentId());
        }
        Boolean success = storeGroupService.updateByBo(bo);
        return success ? "店铺分组更新成功，groupId=" + bo.getGroupId() : "店铺分组更新失败";
    }

    @Tool(name = "base_currency_list", description = "查询币种列表")
    public List<BaseCurrencyVo> listCurrencies(CurrencyQueryInput input) {
        BaseCurrencyBo bo = new BaseCurrencyBo();
        if (input != null) {
            bo.setCurrencyCode(upper(input.currencyCode()));
            bo.setCurrencyName(input.currencyName());
            bo.setBaseCurrency(upper(input.baseCurrency()));
            bo.setStatus(input.status());
        }
        List<BaseCurrencyVo> values = filterCurrencies(currencyService.queryList(bo), input);
        return limit(values, input == null ? null : input.limit());
    }

    @Tool(name = "base_currency_create", description = "新增币种")
    public String createCurrency(CurrencyWriteInput input) {
        BaseCurrencyBo bo = toCurrencyBo(input, false);
        Boolean success = currencyService.insertByBo(bo);
        return successWithOptionalId(success, "币种创建", "currencyId", bo.getCurrencyId());
    }

    @Tool(name = "base_currency_update", description = "修改币种")
    public String updateCurrency(CurrencyWriteInput input) {
        BaseCurrencyBo bo = toCurrencyBo(input, true);
        Boolean success = currencyService.updateByBo(bo);
        return success ? "币种更新成功，currencyId=" + bo.getCurrencyId() : "币种更新失败";
    }

    @Tool(name = "base_currency_rate_list", description = "查询汇率列表，可按币种、来源、状态过滤")
    public List<BaseCurrencyRateVo> listCurrencyRates(CurrencyRateQueryInput input) {
        BaseCurrencyRateBo bo = new BaseCurrencyRateBo();
        if (input != null) {
            bo.setCurrencyId(input.currencyId());
            bo.setRateSource(input.rateSource());
            bo.setStatus(input.status());
        }
        return limit(currencyRateService.queryList(bo), input == null ? null : input.limit());
    }

    @Tool(name = "base_currency_rate_create", description = "新增汇率")
    public String createCurrencyRate(CurrencyRateWriteInput input) {
        BaseCurrencyRateBo bo = toCurrencyRateBo(input, false);
        Boolean success = currencyRateService.insertByBo(bo);
        return successWithOptionalId(success, "汇率创建", "rateId", bo.getRateId());
    }

    @Tool(name = "base_currency_rate_update", description = "修改汇率")
    public String updateCurrencyRate(CurrencyRateWriteInput input) {
        BaseCurrencyRateBo bo = toCurrencyRateBo(input, true);
        Boolean success = currencyRateService.updateByBo(bo);
        return success ? "汇率更新成功，rateId=" + bo.getRateId() : "汇率更新失败";
    }

    @Tool(name = "base_expense_type_list", description = "查询费用类型列表")
    public List<BaseExpenseTypeVo> listExpenseTypes(ExpenseTypeQueryInput input) {
        BaseExpenseTypeBo bo = new BaseExpenseTypeBo();
        if (input != null) {
            bo.setTypeName(input.typeName());
            bo.setTypeCode(input.typeCode());
            bo.setParentId(input.parentId());
            bo.setStatus(input.status());
        }
        List<BaseExpenseTypeVo> values = filterExpenseTypes(expenseTypeService.queryList(bo), input);
        return limit(values, input == null ? null : input.limit());
    }

    @Tool(name = "base_expense_type_create", description = "新增费用类型")
    public String createExpenseType(ExpenseTypeWriteInput input) {
        BaseExpenseTypeBo bo = toExpenseTypeBo(input, false);
        Boolean success = expenseTypeService.insertByBo(bo);
        return successWithOptionalId(success, "费用类型创建", "expenseTypeId", bo.getExpenseTypeId());
    }

    @Tool(name = "base_expense_type_update", description = "修改费用类型")
    public String updateExpenseType(ExpenseTypeWriteInput input) {
        BaseExpenseTypeBo bo = toExpenseTypeBo(input, true);
        if (bo.getParentId() == null) {
            BaseExpenseTypeVo current = requireExpenseType(bo.getExpenseTypeId());
            bo.setParentId(current.getParentId());
        }
        Boolean success = expenseTypeService.updateByBo(bo);
        return success ? "费用类型更新成功，expenseTypeId=" + bo.getExpenseTypeId() : "费用类型更新失败";
    }

    @Tool(name = "base_bank_account_list", description = "查询银行账户列表，返回前会遮蔽银行账号中间位")
    public List<BankAccountView> listBankAccounts(BankAccountQueryInput input) {
        BaseBankAccountBo bo = new BaseBankAccountBo();
        if (input != null) {
            bo.setAccountName(input.accountName());
            bo.setBankName(input.bankName());
            bo.setCurrencyCode(upper(input.currencyCode()));
            bo.setHolderName(input.holderName());
            bo.setStatus(input.status());
        }
        List<BaseBankAccountVo> values = filterBankAccounts(bankAccountService.queryList(bo), input);
        return limit(values, input == null ? null : input.limit()).stream()
            .map(BusinessAiTools::toBankAccountView)
            .toList();
    }

    @Tool(name = "base_bank_account_create", description = "新增银行账户。可写入银行账号，但查询工具只返回遮蔽后的账号")
    public String createBankAccount(BankAccountWriteInput input) {
        BaseBankAccountBo bo = toBankAccountBo(input, false);
        Boolean success = bankAccountService.insertByBo(bo);
        return successWithOptionalId(success, "银行账户创建", "accountId", bo.getAccountId());
    }

    @Tool(name = "base_bank_account_update", description = "修改银行账户。可写入银行账号，但查询工具只返回遮蔽后的账号")
    public String updateBankAccount(BankAccountWriteInput input) {
        BaseBankAccountBo bo = toBankAccountBo(input, true);
        Boolean success = bankAccountService.updateByBo(bo);
        return success ? "银行账户更新成功，accountId=" + bo.getAccountId() : "银行账户更新失败";
    }

    @Tool(name = "data_center_table_list", description = "查询数据中心表列表")
    public List<TableInfoVo> listDataCenterTables(DataCenterTableQueryInput input) {
        TableInfoBo bo = new TableInfoBo();
        if (input != null) {
            bo.setTableName(input.tableName());
            bo.setTableDisplay(input.tableDisplay());
            bo.setTableNumber(input.tableNumber());
        }
        return limit(tableInfoService.queryList(bo), input == null ? null : input.limit());
    }

    @Tool(name = "data_center_table_get_schema", description = "根据数据中心表ID、表名或表编号查询字段结构")
    public DataCenterSchemaResult getDataCenterTableSchema(DataCenterSchemaInput input) {
        if (input == null) {
            throw new ServiceException("查询条件不能为空");
        }
        TableInfoVo table = tableInfoService.queryByIdOrTableNumber(input.tableId(), input.tableNumber());
        if (table == null && StrUtil.isNotBlank(input.tableName())) {
            table = tableInfoService.getByTableName(input.tableName());
        }
        if (table == null) {
            throw new ServiceException("数据中心表不存在");
        }
        List<FieldInfoVo> fields = fieldInfoService.queryListByTableId(table.getId());
        return new DataCenterSchemaResult(table, fields);
    }

    @Tool(name = "data_center_table_exists", description = "检查数据中心动态表名是否已经存在")
    public Boolean dataCenterTableExists(@ToolParam(description = "数据库表名") String tableName) {
        if (StrUtil.isBlank(tableName)) {
            return false;
        }
        String trimmed = tableName.trim();
        return tableInfoService.existsTable(trimmed)
            || (!trimmed.startsWith("dc_upload_") && tableInfoService.existsTable("dc_upload_" + trimmed));
    }

    @Tool(name = "data_center_table_create", description = "通过结构化字段定义创建数据中心动态表。禁止传入原始SQL，表名和字段名必须是小写字母数字下划线")
    public String createDataCenterTable(DataCenterCreateTableInput input) {
        TableInfoBo bo = toTableInfoBo(input);
        tableInfoService.createTable(bo);
        return "数据中心表创建成功，tableName=" + bo.getTableName();
    }

    @Tool(name = "finance_parse_rule_list", description = "查询财务费用解析规则列表")
    public List<FinParseRuleVo> listFinanceParseRules(FinParseRuleQueryInput input) {
        FinParseRuleBo bo = new FinParseRuleBo();
        if (input != null) {
            bo.setRuleName(input.ruleName());
            bo.setTableId(input.tableId());
            bo.setPlatform(input.platform());
            bo.setStatus(input.status());
        }
        List<FinParseRuleVo> values = filterParseRules(parseRuleService.queryList(bo), input);
        return limit(values, input == null ? null : input.limit());
    }

    @Tool(name = "finance_parse_rule_get", description = "根据规则ID查询财务费用解析规则详情，包含规则明细")
    public FinParseRuleVo getFinanceParseRule(@ToolParam(description = "解析规则ID") Long ruleId) {
        return parseRuleService.queryById(ruleId);
    }

    @Tool(name = "finance_parse_rule_create", description = "新增财务费用解析规则和明细")
    public String createFinanceParseRule(FinParseRuleWriteInput input) {
        FinParseRuleBo bo = toParseRuleBo(input, false);
        Boolean success = parseRuleService.insertByBo(bo);
        return successWithOptionalId(success, "解析规则创建", "ruleId", bo.getRuleId());
    }

    @Tool(name = "finance_parse_rule_update", description = "修改财务费用解析规则和明细。明细采用先删后增的业务逻辑")
    public String updateFinanceParseRule(FinParseRuleWriteInput input) {
        FinParseRuleBo bo = toParseRuleBo(input, true);
        if (bo.getDetailList() == null) {
            FinParseRuleVo current = requireParseRule(bo.getRuleId());
            bo.setDetailList(current.getDetailList() == null ? List.of() : current.getDetailList().stream()
                .map(BusinessAiTools::toParseRuleDetailBo)
                .toList());
        }
        Boolean success = parseRuleService.updateByBo(bo);
        return success ? "解析规则更新成功，ruleId=" + bo.getRuleId() : "解析规则更新失败";
    }

    @Tool(name = "finance_parse_rule_execute", description = "执行财务费用解析规则。可指定period如202506；不传period则执行全量未解析数据")
    public Integer executeFinanceParseRule(FinParseExecuteInput input) {
        if (input == null || input.ruleId() == null) {
            throw new ServiceException("规则ID不能为空");
        }
        if (StrUtil.isBlank(input.period())) {
            return parseExecutorService.execute(input.ruleId());
        }
        return parseExecutorService.executeByPeriod(input.ruleId(), input.period());
    }

    @Tool(name = "finance_expense_detail_list", description = "分页查询财务费用明细")
    public PageResult<FinExpenseDetailVo> listFinanceExpenseDetails(FinExpenseDetailQueryInput input) {
        FinExpenseDetailBo bo = new FinExpenseDetailBo();
        if (input != null) {
            bo.setExpenseTypeId(input.expenseTypeId());
            bo.setBeginDate(input.beginDate());
            bo.setEndDate(input.endDate());
            bo.setCurrencyCode(upper(input.currencyCode()));
            bo.setStoreId(input.storeId());
            bo.setSourceTableId(input.sourceTableId());
            bo.setRuleId(input.ruleId());
        }
        PageQuery pageQuery = new PageQuery(safeLimit(input == null ? null : input.pageSize()), safePage(input == null ? null : input.pageNo()));
        return expenseDetailService.queryPageList(bo, pageQuery);
    }

    @Tool(name = "finance_expense_detail_get", description = "根据明细ID查询单条财务费用明细")
    public FinExpenseDetailVo getFinanceExpenseDetail(@ToolParam(description = "财务明细ID") Long detailId) {
        return expenseDetailService.queryById(detailId);
    }

    private static BaseStoreBo toStoreBo(StoreWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("店铺信息不能为空");
        }
        BaseStoreBo bo = new BaseStoreBo();
        bo.setStoreId(requiredId(input.storeId(), requireId, "店铺ID不能为空"));
        bo.setStoreName(input.storeName());
        bo.setStoreCode(input.storeCode());
        bo.setGroupId(input.groupId());
        bo.setPlatform(input.platform());
        bo.setStorePlatformName(input.storePlatformName());
        bo.setStoreAccount(input.storeAccount());
        bo.setCountry(input.country());
        bo.setDefaultCurrency(input.defaultCurrency());
        bo.setContactPerson(input.contactPerson());
        bo.setContactPhone(input.contactPhone());
        bo.setContactEmail(input.contactEmail());
        bo.setSettlementCycle(input.settlementCycle());
        bo.setOpenTime(input.openTime());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(input.orderNum());
        bo.setRemark(input.remark());
        return bo;
    }

    private static BaseStoreGroupBo toStoreGroupBo(StoreGroupWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("店铺分组信息不能为空");
        }
        BaseStoreGroupBo bo = new BaseStoreGroupBo();
        bo.setGroupId(requiredId(input.groupId(), requireId, "分组ID不能为空"));
        bo.setParentId(input.parentId());
        bo.setGroupName(input.groupName());
        bo.setGroupCode(input.groupCode());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(writeOrder(input.orderNum(), requireId));
        bo.setRemark(input.remark());
        return bo;
    }

    private static BaseCurrencyBo toCurrencyBo(CurrencyWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("币种信息不能为空");
        }
        BaseCurrencyBo bo = new BaseCurrencyBo();
        bo.setCurrencyId(requiredId(input.currencyId(), requireId, "币种ID不能为空"));
        bo.setCurrencyCode(upper(input.currencyCode()));
        bo.setCurrencyName(input.currencyName());
        bo.setCurrencySymbol(input.currencySymbol());
        bo.setBaseCurrency(input.baseCurrency());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(input.orderNum());
        bo.setRemark(input.remark());
        return bo;
    }

    private static BaseCurrencyRateBo toCurrencyRateBo(CurrencyRateWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("汇率信息不能为空");
        }
        BaseCurrencyRateBo bo = new BaseCurrencyRateBo();
        bo.setRateId(requiredId(input.rateId(), requireId, "汇率ID不能为空"));
        bo.setCurrencyId(input.currencyId());
        bo.setExchangeRate(input.exchangeRate());
        bo.setEffectiveStartDate(input.effectiveStartDate());
        bo.setEffectiveEndDate(input.effectiveEndDate());
        bo.setRateSource(input.rateSource());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(input.orderNum());
        bo.setRemark(input.remark());
        return bo;
    }

    private static BaseExpenseTypeBo toExpenseTypeBo(ExpenseTypeWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("费用类型信息不能为空");
        }
        BaseExpenseTypeBo bo = new BaseExpenseTypeBo();
        bo.setExpenseTypeId(requiredId(input.expenseTypeId(), requireId, "费用类型ID不能为空"));
        bo.setParentId(input.parentId());
        bo.setTypeName(input.typeName());
        bo.setTypeCode(input.typeCode());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(writeOrder(input.orderNum(), requireId));
        bo.setRemark(input.remark());
        return bo;
    }

    private static BaseBankAccountBo toBankAccountBo(BankAccountWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("银行账户信息不能为空");
        }
        BaseBankAccountBo bo = new BaseBankAccountBo();
        bo.setAccountId(requiredId(input.accountId(), requireId, "账户ID不能为空"));
        bo.setAccountName(input.accountName());
        bo.setAccountNumber(input.accountNumber());
        bo.setBankName(input.bankName());
        bo.setBranchName(input.branchName());
        bo.setCurrencyCode(upper(input.currencyCode()));
        bo.setHolderName(input.holderName());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(input.orderNum());
        bo.setRemark(input.remark());
        return bo;
    }

    private static TableInfoBo toTableInfoBo(DataCenterCreateTableInput input) {
        if (input == null) {
            throw new ServiceException("建表信息不能为空");
        }
        String tableName = input.tableName() == null ? null : input.tableName().trim();
        if (StrUtil.isBlank(tableName) || !SQL_IDENTIFIER.matcher(tableName).matches()) {
            throw new ServiceException("表名必须是小写字母开头，仅包含小写字母、数字、下划线，长度2-63");
        }
        if (input.fields() == null || input.fields().isEmpty()) {
            throw new ServiceException("字段列表不能为空");
        }
        if (input.fields().size() > 80) {
            throw new ServiceException("单次AI建表最多允许80个业务字段");
        }
        validateDataCenterFields(input.fields());
        DedupStrategyEnum dedupStrategy = parseEnum(input.dedupStrategy(), DedupStrategyEnum.NONE, DedupStrategyEnum.class);
        if (dedupStrategy == DedupStrategyEnum.UNIQUE_KEY
            && input.fields().stream().noneMatch(field -> field != null && Boolean.TRUE.equals(field.isUnique()))) {
            throw new ServiceException("UNIQUE_KEY去重策略至少需要设置一个唯一字段");
        }
        TableInfoBo bo = new TableInfoBo();
        bo.setTableName(tableName);
        bo.setTableDisplay(StrUtil.blankToDefault(input.tableDisplay(), tableName));
        bo.setTableNumber(input.tableNumber());
        bo.setTitleRowStart(input.titleRowStart());
        bo.setDataRowStart(input.dataRowStart());
        bo.setSheetIndex(input.sheetIndex());
        bo.setDedupStrategy(dedupStrategy);
        bo.setDataProcessType(parseEnum(input.dataProcessType(), DataProcessTypeEnum.SKIP, DataProcessTypeEnum.class));
        bo.setDataHandler(input.dataHandler());
        bo.setEncoding(input.encoding());
        bo.setRemark(input.remark());
        bo.setFieldInfoList(input.fields().stream().map(BusinessAiTools::toFieldInfo).toList());
        return bo;
    }

    private static FieldInfo toFieldInfo(DataCenterFieldInput input) {
        if (input == null) {
            throw new ServiceException("字段信息不能为空");
        }
        String fieldName = input.fieldName() == null ? null : input.fieldName().trim();
        if (StrUtil.isBlank(fieldName) || !SQL_IDENTIFIER.matcher(fieldName).matches()) {
            throw new ServiceException("字段名必须是小写字母开头，仅包含小写字母、数字、下划线，长度2-63");
        }
        if (DATA_CENTER_RESERVED_FIELDS.contains(fieldName)) {
            throw new ServiceException("字段名是系统保留字段，不能作为业务字段：" + fieldName);
        }
        if (input.width() != null && (input.width() < 1 || input.width() > 4000)) {
            throw new ServiceException("字符串字段宽度必须在1-4000之间：" + fieldName);
        }
        FieldInfo field = new FieldInfo();
        field.setFieldName(fieldName);
        field.setFieldDisplay(StrUtil.blankToDefault(input.fieldDisplay(), fieldName));
        field.setDataType(parseEnum(input.dataType(), DataTypeEnum.STRING, DataTypeEnum.class));
        field.setCellIndex(input.cellIndex());
        field.setWidth(input.width());
        field.setIsUnique(Boolean.TRUE.equals(input.isUnique()));
        field.setIsShow(input.isShow() == null || input.isShow());
        field.setIsNotNull(Boolean.TRUE.equals(input.isNotNull()));
        field.setFieldAttribute(parseEnum(input.fieldAttribute(), FieldAttributeEnum.NORMAL, FieldAttributeEnum.class));
        field.setSysIdentifier(false);
        return field;
    }

    private static FinParseRuleBo toParseRuleBo(FinParseRuleWriteInput input, boolean requireId) {
        if (input == null) {
            throw new ServiceException("解析规则信息不能为空");
        }
        FinParseRuleBo bo = new FinParseRuleBo();
        bo.setRuleId(requiredId(input.ruleId(), requireId, "规则ID不能为空"));
        bo.setRuleName(input.ruleName());
        bo.setTableId(input.tableId());
        bo.setPlatform(input.platform());
        bo.setHandlerBean(input.handlerBean());
        bo.setStatus(writeStatus(input.status(), requireId));
        bo.setOrderNum(input.orderNum());
        bo.setRemark(input.remark());
        if (input.detailList() != null) {
            bo.setDetailList(input.detailList().stream().map(BusinessAiTools::toParseRuleDetailBo).toList());
        }
        return bo;
    }

    private static FinParseRuleDetailBo toParseRuleDetailBo(FinParseRuleDetailInput input) {
        if (input == null) {
            throw new ServiceException("解析规则明细不能为空");
        }
        FinParseRuleDetailBo bo = new FinParseRuleDetailBo();
        bo.setDetailId(input.detailId());
        bo.setRuleId(input.ruleId());
        bo.setExpenseTypeId(input.expenseTypeId());
        bo.setDateField(input.dateField());
        bo.setDateExpression(input.dateExpression());
        bo.setAmountExpression(input.amountExpression());
        bo.setCurrencyField(input.currencyField());
        bo.setConditionJson(input.conditionJson());
        bo.setOrderNum(input.orderNum());
        return bo;
    }

    private static FinParseRuleDetailBo toParseRuleDetailBo(FinParseRuleDetailVo input) {
        FinParseRuleDetailBo bo = new FinParseRuleDetailBo();
        bo.setDetailId(input.getDetailId());
        bo.setRuleId(input.getRuleId());
        bo.setExpenseTypeId(input.getExpenseTypeId());
        bo.setDateField(input.getDateField());
        bo.setDateExpression(input.getDateExpression());
        bo.setAmountExpression(input.getAmountExpression());
        bo.setCurrencyField(input.getCurrencyField());
        bo.setConditionJson(input.getConditionJson());
        bo.setOrderNum(input.getOrderNum());
        return bo;
    }

    private static BankAccountView toBankAccountView(BaseBankAccountVo vo) {
        return new BankAccountView(
            vo.getAccountId(),
            vo.getAccountName(),
            maskAccountNumber(vo.getAccountNumber()),
            vo.getBankName(),
            vo.getBranchName(),
            vo.getCurrencyCode(),
            vo.getHolderName(),
            vo.getStatus()
        );
    }

    private static String maskAccountNumber(String accountNumber) {
        if (StrUtil.isBlank(accountNumber)) {
            return accountNumber;
        }
        String value = accountNumber.trim();
        if (value.length() <= 8) {
            return "****" + value.substring(Math.max(0, value.length() - 4));
        }
        return value.substring(0, 4) + "****" + value.substring(value.length() - 4);
    }

    private static void validateDataCenterFields(List<DataCenterFieldInput> fields) {
        Set<String> fieldNames = new HashSet<>();
        for (DataCenterFieldInput field : fields) {
            if (field == null || StrUtil.isBlank(field.fieldName())) {
                throw new ServiceException("字段信息不能为空");
            }
            String fieldName = field.fieldName().trim();
            if (!fieldNames.add(fieldName)) {
                throw new ServiceException("字段名重复：" + fieldName);
            }
        }
    }

    private BaseStoreGroupVo requireStoreGroup(Long groupId) {
        BaseStoreGroupVo current = storeGroupService.queryById(groupId);
        if (current == null) {
            throw new ServiceException("店铺分组不存在，groupId=" + groupId);
        }
        return current;
    }

    private BaseExpenseTypeVo requireExpenseType(Long expenseTypeId) {
        BaseExpenseTypeVo current = expenseTypeService.queryById(expenseTypeId);
        if (current == null) {
            throw new ServiceException("费用类型不存在，expenseTypeId=" + expenseTypeId);
        }
        return current;
    }

    private FinParseRuleVo requireParseRule(Long ruleId) {
        FinParseRuleVo current = parseRuleService.queryById(ruleId);
        if (current == null) {
            throw new ServiceException("解析规则不存在，ruleId=" + ruleId);
        }
        return current;
    }

    private static List<BaseStoreGroupVo> filterStoreGroups(List<BaseStoreGroupVo> values, StoreGroupQueryInput input) {
        if (values == null || input == null || input.parentId() == null) {
            return values;
        }
        return values.stream()
            .filter(value -> Objects.equals(value.getParentId(), input.parentId()))
            .toList();
    }

    private static List<BaseCurrencyVo> filterCurrencies(List<BaseCurrencyVo> values, CurrencyQueryInput input) {
        if (values == null || input == null || StrUtil.isBlank(input.baseCurrency())) {
            return values;
        }
        String baseCurrency = upper(input.baseCurrency());
        return values.stream()
            .filter(value -> sameText(value.getBaseCurrency(), baseCurrency))
            .toList();
    }

    private static List<BaseExpenseTypeVo> filterExpenseTypes(List<BaseExpenseTypeVo> values, ExpenseTypeQueryInput input) {
        if (values == null || input == null || input.parentId() == null) {
            return values;
        }
        return values.stream()
            .filter(value -> Objects.equals(value.getParentId(), input.parentId()))
            .toList();
    }

    private static List<BaseBankAccountVo> filterBankAccounts(List<BaseBankAccountVo> values, BankAccountQueryInput input) {
        if (values == null || input == null || StrUtil.isBlank(input.holderName())) {
            return values;
        }
        return values.stream()
            .filter(value -> containsText(value.getHolderName(), input.holderName()))
            .toList();
    }

    private static List<FinParseRuleVo> filterParseRules(List<FinParseRuleVo> values, FinParseRuleQueryInput input) {
        if (values == null || input == null) {
            return values;
        }
        return values.stream()
            .filter(value -> StrUtil.isBlank(input.ruleName()) || containsText(value.getRuleName(), input.ruleName()))
            .filter(value -> input.tableId() == null || Objects.equals(value.getTableId(), input.tableId()))
            .filter(value -> StrUtil.isBlank(input.platform()) || sameText(value.getPlatform(), input.platform()))
            .filter(value -> StrUtil.isBlank(input.status()) || sameText(value.getStatus(), input.status()))
            .toList();
    }

    private static boolean containsText(String value, String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return true;
        }
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean sameText(String left, String right) {
        if (StrUtil.isBlank(right)) {
            return true;
        }
        return left != null && left.trim().equalsIgnoreCase(right.trim());
    }

    private static Long requiredId(Long id, boolean required, String message) {
        if (required && id == null) {
            throw new ServiceException(message);
        }
        return id;
    }

    private static String writeStatus(String status, boolean update) {
        if (update) {
            return status;
        }
        return StrUtil.blankToDefault(status, "0");
    }

    private static Integer writeOrder(Integer orderNum, boolean update) {
        if (update) {
            return orderNum;
        }
        return orderNum == null ? 0 : orderNum;
    }

    private static String successWithOptionalId(Boolean success, String action, String idName, Long id) {
        if (!Boolean.TRUE.equals(success)) {
            return action + "失败";
        }
        if (id == null) {
            return action + "成功";
        }
        return action + "成功，" + idName + "=" + id;
    }

    private static String upper(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private static int safeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }

    private static int safePage(Integer pageNo) {
        if (pageNo == null || pageNo <= 0) {
            return 1;
        }
        return pageNo;
    }

    private static <T> List<T> limit(List<T> values, Integer limit) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        int size = safeLimit(limit);
        if (values.size() <= size) {
            return values;
        }
        return values.subList(0, size);
    }

    private static <E extends Enum<E>> E parseEnum(String value, E defaultValue, Class<E> enumType) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ServiceException("不支持的枚举值：" + value);
        }
    }

    public record StoreQueryInput(String storeName, String storeCode, String platform, Long groupId,
                                  String storePlatformName, String status, Integer limit) {
    }

    public record StoreWriteInput(Long storeId, String storeName, String storeCode, Long groupId, String platform,
                                  String storePlatformName, String storeAccount, String country, String defaultCurrency,
                                  String contactPerson, String contactPhone, String contactEmail,
                                  String settlementCycle, String openTime, String status, Integer orderNum,
                                  String remark) {
    }

    public record StoreGroupQueryInput(String groupName, String groupCode, Long parentId, String status, Integer limit) {
    }

    public record StoreGroupWriteInput(Long groupId, Long parentId, String groupName, String groupCode, String status,
                                       Integer orderNum, String remark) {
    }

    public record CurrencyQueryInput(String currencyCode, String currencyName, String baseCurrency, String status,
                                     Integer limit) {
    }

    public record CurrencyWriteInput(Long currencyId, String currencyCode, String currencyName, String currencySymbol,
                                     String baseCurrency, String status, Integer orderNum, String remark) {
    }

    public record CurrencyRateQueryInput(Long currencyId, String rateSource, String status, Integer limit) {
    }

    public record CurrencyRateWriteInput(Long rateId, Long currencyId, BigDecimal exchangeRate,
                                         LocalDate effectiveStartDate, LocalDate effectiveEndDate, String rateSource,
                                         String status, Integer orderNum, String remark) {
    }

    public record ExpenseTypeQueryInput(String typeName, String typeCode, Long parentId, String status, Integer limit) {
    }

    public record ExpenseTypeWriteInput(Long expenseTypeId, Long parentId, String typeName, String typeCode,
                                        String status, Integer orderNum, String remark) {
    }

    public record BankAccountQueryInput(String accountName, String bankName, String currencyCode, String holderName,
                                        String status, Integer limit) {
    }

    public record BankAccountWriteInput(Long accountId, String accountName, String accountNumber, String bankName,
                                        String branchName, String currencyCode, String holderName, String status,
                                        Integer orderNum, String remark) {
    }

    public record BankAccountView(Long accountId, String accountName, String maskedAccountNumber, String bankName,
                                  String branchName, String currencyCode, String holderName, String status) {
    }

    public record DataCenterTableQueryInput(String tableName, String tableDisplay, String tableNumber, Integer limit) {
    }

    public record DataCenterSchemaInput(Long tableId, String tableName, String tableNumber) {
    }

    public record DataCenterSchemaResult(TableInfoVo table, List<FieldInfoVo> fields) {
    }

    public record DataCenterCreateTableInput(String tableName, String tableDisplay, String tableNumber,
                                             Integer titleRowStart, Integer dataRowStart, Integer sheetIndex,
                                             String dedupStrategy, String dataProcessType, String dataHandler,
                                             String encoding, String remark, List<DataCenterFieldInput> fields) {
    }

    public record DataCenterFieldInput(String fieldName, String fieldDisplay, String dataType, Integer cellIndex,
                                       Integer width, Boolean isUnique, Boolean isShow, Boolean isNotNull,
                                       String fieldAttribute) {
    }

    public record FinParseRuleQueryInput(String ruleName, Long tableId, String platform, String status, Integer limit) {
    }

    public record FinParseRuleWriteInput(Long ruleId, String ruleName, Long tableId, String platform, String handlerBean,
                                         String status, Integer orderNum, String remark,
                                         List<FinParseRuleDetailInput> detailList) {
    }

    public record FinParseRuleDetailInput(Long detailId, Long ruleId, Long expenseTypeId, String dateField,
                                          String dateExpression, String amountExpression, String currencyField,
                                          String conditionJson, Integer orderNum) {
    }

    public record FinParseExecuteInput(Long ruleId, String period) {
    }

    public record FinExpenseDetailQueryInput(Long expenseTypeId, LocalDate beginDate, LocalDate endDate,
                                             String currencyCode, Long storeId, Long sourceTableId, Long ruleId,
                                             Integer pageSize, Integer pageNo) {
    }
}
