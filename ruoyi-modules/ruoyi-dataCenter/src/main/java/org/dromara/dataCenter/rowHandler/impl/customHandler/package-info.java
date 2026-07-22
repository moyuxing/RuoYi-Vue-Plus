/**
 * 自定义导入处理器扩展点
 *
 * <h3>快速上手（3步）</h3>
 * <pre>
 * 1. 新建 Handler 类，继承 ImportDataRowHandler，重写 doImport()
 *    {@code public class OrderRowHandler extends ImportDataRowHandler { ... }}
 *
 * 2. 创建 Provider 并标注 @Component（Spring 自动发现，无需改工厂）
 *    {@code @Component}
 *    {@code public class OrderRowHandlerProvider implements RowHandlerProvider \{}
 *        {@code public String getKey() { return "order"; }}
 *        {@code public MyRowHandler create(...) { return new OrderRowHandler(..., injectedService); }}
 *    }
 *
 * 3. 建表时将"自定义处理器"设为 "order"
 * </pre>
 *
 * <h3>可重写的钩子方法</h3>
 * <pre>
 * - doImport()            — 每批数据写入前调用（最常用，执行标准导入流程）
 * - beforeRead()          — 读取开始前
 * - afterRead()           — 读取结束后
 * - buildSystemFields()   — 构建系统字段
 * - buildTitleMapFromExcel() — Excel标题映射
 * </pre>
 *
 * <h3>完整示例</h3>
 * <pre>
 * public class MyHandler extends ImportDataRowHandler {
 *     private boolean first = true;
 *     private final MyDomainService myDomainService;
 *
 *     public MyHandler(..., MyDomainService myDomainService) {
 *         super(...);
 *         this.myDomainService = myDomainService;
 *     }
 *
 *     &#64;Override
 *     protected void doImport() {
 *         if (first) { deleteOldData(); first = false; }
 *         super.doImport();  // 执行标准导入流程
 *     }
 *
 *     private void deleteOldData() {
 *         myDomainService.deleteOldData(tableInfoVo.getTableName());
 *     }
 * }
 * </pre>
 *
 * @author ZDD
 * @date 2026-07-01
 */
package org.dromara.dataCenter.rowHandler.impl.customHandler;
