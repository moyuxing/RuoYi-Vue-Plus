package org.dromara.dataCenter.rowHandler;

import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * 自定义行处理器提供者接口
 *
 * <pre>
 * 实现此接口并标注为 Spring Bean，即可自动注册到 {@link MyRowHandlerFactory}。
 * 无需修改任何工厂代码。
 *
 * 示例：
 * &#64;Component
 * public class OrderRowHandlerProvider implements RowHandlerProvider {
 *     &#64;Override
 *     public String getKey() { return "order"; }
 *
 *     &#64;Override
 *     public MyRowHandler create(TableInfoVo t, TableDataBo b,
 *                                BiConsumer&lt;List&lt;Map&lt;String, Object&gt;&gt;, MyRowHandler&gt; h) {
 *         return new OrderRowHandler(t, b, h);
 *     }
 * }
 * </pre>
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface RowHandlerProvider {

    /**
     * 处理器唯一标识，对应 data_center_table_info.dataHandler 配置值
     */
    String getKey();

    /**
     * 创建处理器实例
     *
     * @param tableInfoVo  表元数据
     * @param tableDataBo  导入参数
     * @param batchHandler 批量写入回调
     * @return 处理器实例
     */
    MyRowHandler create(TableInfoVo tableInfoVo, TableDataBo tableDataBo,
                        BiConsumer<List<Map<String, Object>>, MyRowHandler> batchHandler);
}
