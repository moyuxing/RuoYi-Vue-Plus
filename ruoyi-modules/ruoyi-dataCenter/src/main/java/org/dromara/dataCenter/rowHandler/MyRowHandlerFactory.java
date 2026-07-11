package org.dromara.dataCenter.rowHandler;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.base.service.IBaseStoreService;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.rowHandler.impl.ImportDataRowHandler;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 导入处理器工厂（Spring Bean）
 *
 * <p>
 * 自动发现所有 {@link RowHandlerProvider} 实现类并注册，
 * 根据表配置的 dataHandler 字段路由到对应处理器。
 * 新增自定义处理器只需实现 RowHandlerProvider 并标注 @Component，
 * 无需修改本类。
 * </p>
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MyRowHandlerFactory {

    /**
     * Spring 自动注入所有 RowHandlerProvider Bean（允许为空）
     */
    private final List<RowHandlerProvider> providers;

    private final IBaseStoreService baseStoreService;

    private final Map<String, RowHandlerProvider> providerMap = new HashMap<>();

    @PostConstruct
    void init() {
        if (providers != null) {
            providerMap.putAll(providers.stream()
                .collect(Collectors.toMap(RowHandlerProvider::getKey, Function.identity())));
            log.info("已注册 {} 个自定义导入处理器: {}", providerMap.size(), providerMap.keySet());
        }
    }

    /**
     * 根据表配置获取对应的行处理器
     *
     * @param tableInfoVo  表元数据（含 dataHandler 字段）
     * @param tableDataBo  导入参数
     * @param batchHandler 批量写入回调
     * @return 对应的 MyRowHandler 实例
     */
    public MyRowHandler getMyRowHandler(TableInfoVo tableInfoVo, TableDataBo tableDataBo,
                                        BiConsumer<List<Map<String, Object>>, MyRowHandler> batchHandler) {
        String key = tableInfoVo.getDataHandler();
        if (StrUtil.isEmpty(key)) {
            return new ImportDataRowHandler(tableInfoVo, tableDataBo, batchHandler, baseStoreService);
        }

        RowHandlerProvider provider = providerMap.get(key);
        if (provider != null) {
            return withBaseStoreService(provider.create(tableInfoVo, tableDataBo, batchHandler));
        }

        log.warn("未找到自定义处理器 '{}'，回退到默认处理器", key);
        return new ImportDataRowHandler(tableInfoVo, tableDataBo, batchHandler, baseStoreService);
    }

    private MyRowHandler withBaseStoreService(MyRowHandler rowHandler) {
        if (rowHandler instanceof ImportDataRowHandler importDataRowHandler) {
            importDataRowHandler.setBaseStoreService(baseStoreService);
        }
        return rowHandler;
    }
}
