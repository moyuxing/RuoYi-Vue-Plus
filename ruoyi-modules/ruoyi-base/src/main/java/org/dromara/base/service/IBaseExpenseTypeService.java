package org.dromara.base.service;

import cn.hutool.core.lang.tree.Tree;
import org.dromara.base.domain.bo.BaseExpenseTypeBo;
import org.dromara.base.domain.vo.BaseExpenseTypeVo;

import java.util.Collection;
import java.util.List;

/**
 * 费用类型Service接口
 *
 * @author Lion Li
 */
public interface IBaseExpenseTypeService {

    /**
     * 根据主键查询费用类型详情
     *
     * @param expenseTypeId 主键
     * @return 费用类型视图对象
     */
    BaseExpenseTypeVo queryById(Long expenseTypeId);

    /**
     * 查询费用类型列表
     *
     * @param bo 查询条件
     * @return 费用类型列表
     */
    List<BaseExpenseTypeVo> queryList(BaseExpenseTypeBo bo);

    /**
     * 查询费用类型树结构
     *
     * @param bo 查询条件
     * @return 树结构列表
     */
    List<Tree<Long>> selectTreeList(BaseExpenseTypeBo bo);

    /**
     * 新增费用类型
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean insertByBo(BaseExpenseTypeBo bo);

    /**
     * 修改费用类型
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    Boolean updateByBo(BaseExpenseTypeBo bo);

    /**
     * 批量删除费用类型
     *
     * @param ids     主键集合
     * @param isValid 是否校验
     * @return 是否成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 是否存在子节点
     *
     * @param expenseTypeId 费用类型ID
     * @return 结果
     */
    boolean hasChildById(Long expenseTypeId);

    /**
     * 校验类型名称是否唯一
     *
     * @param bo 类型信息
     * @return 结果
     */
    boolean checkTypeNameUnique(BaseExpenseTypeBo bo);

}
