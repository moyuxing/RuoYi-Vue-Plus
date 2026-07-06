package org.dromara.dataCenter.service;

import org.dromara.dataCenter.domain.bo.TableLogBo;
import org.dromara.dataCenter.domain.vo.TableLogVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.List;

/**
 * 导入日志Service
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface ITableLogService {

    PageResult<TableLogVo> queryPageList(TableLogBo bo, PageQuery pageQuery);

    TableLogVo queryById(Long id);

    Boolean insertByBo(TableLogBo bo);

    Boolean deleteWithValidByIds(List<Long> ids, Boolean isValid);
}
