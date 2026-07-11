package org.dromara.base.service;

import org.dromara.base.domain.bo.BaseStoreBo;
import org.dromara.base.domain.vo.BaseStoreVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 店铺Service接口
 *
 * @author Lion Li
 */
public interface IBaseStoreService {

    /**
     * 根据主键查询店铺详情
     *
     * @param storeId 主键
     * @return 店铺视图对象
     */
    BaseStoreVo queryById(Long storeId);

    /**
     * 分页查询店铺列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页对象
     * @return 分页结果
     */
    PageResult<BaseStoreVo> queryPageList(BaseStoreBo bo, PageQuery pageQuery);

    /**
     * 查询店铺列表
     *
     * @param bo 查询条件
     * @return 店铺列表
     */
    List<BaseStoreVo> queryList(BaseStoreBo bo);

    /**
     * 根据导入值解析店铺ID。
     * 支持匹配店铺名称、店铺编码、平台店铺名称，最后兜底匹配店铺ID。
     *
     * @param storeValue 导入文件中的店铺值
     * @return 店铺ID，空值返回null
     */
    Long resolveStoreId(Object storeValue);

    /**
     * 新增店铺
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean insertByBo(BaseStoreBo bo);

    /**
     * 修改店铺
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean updateByBo(BaseStoreBo bo);

    /**
     * 批量删除店铺
     *
     * @param ids     主键集合
     * @param isValid 是否校验
     * @return 是否成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
