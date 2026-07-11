package org.dromara.base.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseExpenseType;
import org.dromara.base.domain.bo.BaseExpenseTypeBo;
import org.dromara.base.domain.vo.BaseExpenseTypeVo;
import org.dromara.base.mapper.BaseExpenseTypeMapper;
import org.dromara.base.service.IBaseExpenseTypeService;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.core.utils.TreeBuildUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 费用类型Service业务层处理
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class BaseExpenseTypeServiceImpl implements IBaseExpenseTypeService {

    private final BaseExpenseTypeMapper baseExpenseTypeMapper;

    @Override
    public BaseExpenseTypeVo queryById(Long expenseTypeId) {
        BaseExpenseTypeVo type = baseExpenseTypeMapper.selectVoById(expenseTypeId);
        if (ObjectUtil.isNull(type)) {
            return null;
        }
        BaseExpenseTypeVo parentType = baseExpenseTypeMapper.lambda()
            .select(BaseExpenseType::getTypeName)
            .eq(BaseExpenseType::getExpenseTypeId, type.getParentId())
            .voOne();
        type.setParentName(ObjectUtil.isNotNull(parentType) ? parentType.getTypeName() : null);
        return type;
    }

    @Override
    public List<BaseExpenseTypeVo> queryList(BaseExpenseTypeBo bo) {
        LambdaQueryWrapper<BaseExpenseType> lqw = buildQueryWrapper(bo);
        return baseExpenseTypeMapper.selectVoList(lqw);
    }

    @Override
    public List<Tree<Long>> selectTreeList(BaseExpenseTypeBo bo) {
        List<BaseExpenseTypeVo> list = queryList(bo);
        return buildTreeSelect(list);
    }

    private List<Tree<Long>> buildTreeSelect(List<BaseExpenseTypeVo> list) {
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return TreeBuildUtils.buildMultiRoot(
            list,
            BaseExpenseTypeVo::getExpenseTypeId,
            BaseExpenseTypeVo::getParentId,
            (node, treeNode) -> treeNode
                .setId(node.getExpenseTypeId())
                .setParentId(node.getParentId())
                .setName(node.getTypeName())
                .setWeight(node.getOrderNum())
                .putExtra("disabled", SystemConstants.DISABLE.equals(node.getStatus()))
        );
    }

    private LambdaQueryWrapper<BaseExpenseType> buildQueryWrapper(BaseExpenseTypeBo bo) {
        return Wrappers.<BaseExpenseType>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getTypeName()), BaseExpenseType::getTypeName, bo.getTypeName())
            .eq(StringUtils.isNotBlank(bo.getTypeCode()), BaseExpenseType::getTypeCode, bo.getTypeCode())
            .eq(bo.getParentId() != null, BaseExpenseType::getParentId, bo.getParentId())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseExpenseType::getStatus, bo.getStatus())
            .orderByAsc(BaseExpenseType::getAncestors, BaseExpenseType::getParentId,
                BaseExpenseType::getOrderNum, BaseExpenseType::getExpenseTypeId);
    }

    @Override
    public Boolean insertByBo(BaseExpenseTypeBo bo) {
        BaseExpenseType add = MapstructUtils.convert(bo, BaseExpenseType.class);
        if (bo.getParentId() != null && bo.getParentId() != 0) {
            BaseExpenseType parent = baseExpenseTypeMapper.selectById(bo.getParentId());
            if (ObjectUtil.isNull(parent)) {
                throw new ServiceException("父级费用类型不存在");
            }
            if (!SystemConstants.NORMAL.equals(parent.getStatus())) {
                throw new ServiceException("父级费用类型已停用，不允许新增");
            }
            add.setAncestors(parent.getAncestors() + StringUtils.SEPARATOR + bo.getParentId());
        } else {
            add.setAncestors("0");
        }
        boolean flag = baseExpenseTypeMapper.insert(add) > 0;
        if (flag) {
            bo.setExpenseTypeId(add.getExpenseTypeId());
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(BaseExpenseTypeBo bo) {
        BaseExpenseType update = MapstructUtils.convert(bo, BaseExpenseType.class);
        BaseExpenseType oldType = baseExpenseTypeMapper.selectById(update.getExpenseTypeId());
        if (ObjectUtil.isNull(oldType)) {
            throw new ServiceException("费用类型不存在，无法修改");
        }
        if (!Objects.equals(oldType.getParentId(), update.getParentId())) {
            if (update.getParentId() == null || update.getParentId() == 0) {
                String oldAncestors = oldType.getAncestors();
                update.setParentId(0L);
                update.setAncestors("0");
                updateChildren(update.getExpenseTypeId(), "0", oldAncestors);
            } else {
                BaseExpenseType newParent = baseExpenseTypeMapper.selectById(update.getParentId());
                if (ObjectUtil.isNull(newParent)) {
                    throw new ServiceException("父级费用类型不存在");
                }
                String newAncestors = newParent.getAncestors() + StringUtils.SEPARATOR + newParent.getExpenseTypeId();
                String oldAncestors = oldType.getAncestors();
                update.setAncestors(newAncestors);
                updateChildren(update.getExpenseTypeId(), newAncestors, oldAncestors);
            }
        } else {
            update.setAncestors(oldType.getAncestors());
        }
        return baseExpenseTypeMapper.updateById(update) > 0;
    }

    private void updateChildren(Long typeId, String newAncestors, String oldAncestors) {
        List<BaseExpenseType> children = baseExpenseTypeMapper.lambda()
            .findInSet(typeId, BaseExpenseType::getAncestors)
            .list();
        for (BaseExpenseType child : children) {
            child.setAncestors(StringUtils.replaceOnce(child.getAncestors(), oldAncestors, newAncestors));
        }
        if (CollUtil.isNotEmpty(children)) {
            baseExpenseTypeMapper.updateBatchById(children);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            for (Long id : ids) {
                if (hasChildById(id)) {
                    throw new ServiceException("存在子类型，不允许删除");
                }
            }
        }
        return baseExpenseTypeMapper.deleteByIds(ids) > 0;
    }

    @Override
    public boolean hasChildById(Long expenseTypeId) {
        return baseExpenseTypeMapper.lambda().eq(BaseExpenseType::getParentId, expenseTypeId).exists();
    }

    @Override
    public boolean checkTypeNameUnique(BaseExpenseTypeBo bo) {
        boolean exist = baseExpenseTypeMapper.lambda()
            .eq(BaseExpenseType::getTypeName, bo.getTypeName())
            .eq(BaseExpenseType::getParentId, bo.getParentId())
            .neIfPresent(BaseExpenseType::getExpenseTypeId, bo.getExpenseTypeId())
            .exists();
        return !exist;
    }

}
