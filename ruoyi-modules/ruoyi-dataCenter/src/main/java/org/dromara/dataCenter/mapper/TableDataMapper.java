package org.dromara.dataCenter.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;

import java.util.List;
import java.util.Map;

/**
 * 动态表数据Mapper（直接执行SQL）
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface TableDataMapper {

    /**
     * 分页查询动态表数据
     */
    Page<Map<String, Object>> queryDataPageList(@Param("bo") TableDataBo bo,
                                                 @Param("tableInfo") TableInfoVo tableInfo,
                                                 @Param("fieldInfos") List<FieldInfoVo> fieldInfos,
                                                 Page<?> page);

}
