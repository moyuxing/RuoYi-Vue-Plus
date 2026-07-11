package org.dromara.base.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseStoreGroup;
import org.dromara.base.domain.bo.BaseStoreGroupBo;
import org.dromara.base.domain.vo.BaseStoreGroupVo;
import org.dromara.base.mapper.BaseStoreGroupMapper;
import org.dromara.base.service.IBaseStoreGroupService;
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
 * 店铺分组Service业务层处理
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class BaseStoreGroupServiceImpl implements IBaseStoreGroupService {

    private final BaseStoreGroupMapper baseStoreGroupMapper;

    /**
     * 根据主键查询店铺分组详情
     */
    @Override
    public BaseStoreGroupVo queryById(Long groupId) {
        BaseStoreGroupVo group = baseStoreGroupMapper.selectVoById(groupId);
        if (ObjectUtil.isNull(group)) {
            return null;
        }
        BaseStoreGroupVo parentGroup = baseStoreGroupMapper.lambda()
            .select(BaseStoreGroup::getGroupName)
            .eq(BaseStoreGroup::getGroupId, group.getParentId())
            .voOne();
        group.setParentName(ObjectUtil.isNotNull(parentGroup) ? parentGroup.getGroupName() : null);
        return group;
    }

    /**
     * 查询店铺分组列表
     */
    @Override
    public List<BaseStoreGroupVo> queryList(BaseStoreGroupBo bo) {
        LambdaQueryWrapper<BaseStoreGroup> lqw = buildQueryWrapper(bo);
        return baseStoreGroupMapper.selectVoList(lqw);
    }

    /**
     * 查询店铺分组树结构
     */
    @Override
    public List<Tree<Long>> selectTreeList(BaseStoreGroupBo bo) {
        List<BaseStoreGroupVo> list = queryList(bo);
        return buildTreeSelect(list);
    }

    /**
     * 构建下拉树结构
     */
    private List<Tree<Long>> buildTreeSelect(List<BaseStoreGroupVo> list) {
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return TreeBuildUtils.buildMultiRoot(
            list,
            BaseStoreGroupVo::getGroupId,
            BaseStoreGroupVo::getParentId,
            (node, treeNode) -> treeNode
                .setId(node.getGroupId())
                .setParentId(node.getParentId())
                .setName(node.getGroupName())
                .setWeight(node.getOrderNum())
                .putExtra("disabled", SystemConstants.DISABLE.equals(node.getStatus()))
        );
    }

    private LambdaQueryWrapper<BaseStoreGroup> buildQueryWrapper(BaseStoreGroupBo bo) {
        return Wrappers.<BaseStoreGroup>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getGroupName()), BaseStoreGroup::getGroupName, bo.getGroupName())
            .eq(StringUtils.isNotBlank(bo.getGroupCode()), BaseStoreGroup::getGroupCode, bo.getGroupCode())
            .eq(bo.getParentId() != null, BaseStoreGroup::getParentId, bo.getParentId())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseStoreGroup::getStatus, bo.getStatus())
            .orderByAsc(BaseStoreGroup::getAncestors, BaseStoreGroup::getParentId,
                BaseStoreGroup::getOrderNum, BaseStoreGroup::getGroupId);
    }

    /**
     * 新增店铺分组
     */
    @Override
    public Boolean insertByBo(BaseStoreGroupBo bo) {
        BaseStoreGroup add = MapstructUtils.convert(bo, BaseStoreGroup.class);
        if (bo.getParentId() != null && bo.getParentId() != 0) {
            BaseStoreGroup parent = baseStoreGroupMapper.selectById(bo.getParentId());
            if (ObjectUtil.isNull(parent)) {
                throw new ServiceException("父分组不存在");
            }
            if (!SystemConstants.NORMAL.equals(parent.getStatus())) {
                throw new ServiceException("父分组已停用，不允许新增");
            }
            add.setAncestors(parent.getAncestors() + StringUtils.SEPARATOR + bo.getParentId());
        } else {
            add.setAncestors("0");
        }
        boolean flag = baseStoreGroupMapper.insert(add) > 0;
        if (flag) {
            bo.setGroupId(add.getGroupId());
        }
        return flag;
    }

    /**
     * 修改店铺分组
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(BaseStoreGroupBo bo) {
        BaseStoreGroup update = MapstructUtils.convert(bo, BaseStoreGroup.class);
        BaseStoreGroup oldGroup = baseStoreGroupMapper.selectById(update.getGroupId());
        if (ObjectUtil.isNull(oldGroup)) {
            throw new ServiceException("分组不存在，无法修改");
        }
        if (!Objects.equals(oldGroup.getParentId(), update.getParentId())) {
            if (update.getParentId() == null || update.getParentId() == 0) {
                String oldAncestors = oldGroup.getAncestors();
                update.setParentId(0L);
                update.setAncestors("0");
                updateChildren(update.getGroupId(), "0", oldAncestors);
            } else {
                BaseStoreGroup newParent = baseStoreGroupMapper.selectById(update.getParentId());
                if (ObjectUtil.isNull(newParent)) {
                    throw new ServiceException("父分组不存在");
                }
                String newAncestors = newParent.getAncestors() + StringUtils.SEPARATOR + newParent.getGroupId();
                String oldAncestors = oldGroup.getAncestors();
                update.setAncestors(newAncestors);
                updateChildren(update.getGroupId(), newAncestors, oldAncestors);
            }
        } else {
            update.setAncestors(oldGroup.getAncestors());
        }
        return baseStoreGroupMapper.updateById(update) > 0;
    }

    private void updateChildren(Long groupId, String newAncestors, String oldAncestors) {
        List<BaseStoreGroup> children = baseStoreGroupMapper.lambda()
            .findInSet(groupId, BaseStoreGroup::getAncestors)
            .list();
        for (BaseStoreGroup child : children) {
            child.setAncestors(StringUtils.replaceOnce(child.getAncestors(), oldAncestors, newAncestors));
        }
        if (CollUtil.isNotEmpty(children)) {
            baseStoreGroupMapper.updateBatchById(children);
        }
    }

    /**
     * 批量删除店铺分组
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            for (Long id : ids) {
                if (hasChildByGroupId(id)) {
                    throw new ServiceException("存在子分组，不允许删除");
                }
            }
        }
        return baseStoreGroupMapper.deleteByIds(ids) > 0;
    }

    /**
     * 是否存在子节点
     */
    @Override
    public boolean hasChildByGroupId(Long groupId) {
        return baseStoreGroupMapper.lambda().eq(BaseStoreGroup::getParentId, groupId).exists();
    }

    /**
     * 校验分组名称是否唯一
     */
    @Override
    public boolean checkGroupNameUnique(BaseStoreGroupBo bo) {
        boolean exist = baseStoreGroupMapper.lambda()
            .eq(BaseStoreGroup::getGroupName, bo.getGroupName())
            .eq(BaseStoreGroup::getParentId, bo.getParentId())
            .neIfPresent(BaseStoreGroup::getGroupId, bo.getGroupId())
            .exists();
        return !exist;
    }

}
