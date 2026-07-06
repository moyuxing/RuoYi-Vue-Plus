package org.dromara.base.service;

import cn.hutool.core.lang.tree.Tree;
import org.dromara.base.domain.bo.BaseStoreGroupBo;
import org.dromara.base.domain.vo.BaseStoreGroupVo;

import java.util.Collection;
import java.util.List;

/**
 * 店铺分组Service接口
 *
 * @author Lion Li
 */
public interface IBaseStoreGroupService {

    /**
     * 根据主键查询店铺分组详情
     *
     * @param groupId 主键
     * @return 店铺分组视图对象
     */
    BaseStoreGroupVo queryById(Long groupId);

    /**
     * 查询店铺分组列表
     *
     * @param bo 查询条件
     * @return 店铺分组列表
     */
    List<BaseStoreGroupVo> queryList(BaseStoreGroupBo bo);

    /**
     * 查询店铺分组树结构
     *
     * @param bo 查询条件
     * @return 树结构列表
     */
    List<Tree<Long>> selectTreeList(BaseStoreGroupBo bo);

    /**
     * 新增店铺分组
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean insertByBo(BaseStoreGroupBo bo);

    /**
     * 修改店铺分组
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean updateByBo(BaseStoreGroupBo bo);

    /**
     * 批量删除店铺分组
     *
     * @param ids     主键集合
     * @param isValid 是否校验
     * @return 是否成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 是否存在子节点
     *
     * @param groupId 分组ID
     * @return 结果
     */
    boolean hasChildByGroupId(Long groupId);

    /**
     * 校验分组名称是否唯一
     *
     * @param bo 分组信息
     * @return 结果
     */
    boolean checkGroupNameUnique(BaseStoreGroupBo bo);

}
