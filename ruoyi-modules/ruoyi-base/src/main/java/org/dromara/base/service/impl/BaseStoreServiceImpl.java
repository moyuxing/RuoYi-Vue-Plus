package org.dromara.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.base.domain.BaseStore;
import org.dromara.base.domain.bo.BaseStoreBo;
import org.dromara.base.domain.vo.BaseStoreVo;
import org.dromara.base.mapper.BaseStoreMapper;
import org.dromara.base.service.IBaseStoreService;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 店铺Service业务层处理
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class BaseStoreServiceImpl implements IBaseStoreService {

    private final BaseStoreMapper baseStoreMapper;

    /**
     * 根据主键查询店铺详情
     *
     * @param storeId 主键
     * @return 店铺视图对象
     */
    @Override
    public BaseStoreVo queryById(Long storeId) {
        return baseStoreMapper.selectVoById(storeId);
    }

    /**
     * 分页查询店铺列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页对象
     * @return 分页结果
     */
    @Override
    public PageResult<BaseStoreVo> queryPageList(BaseStoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BaseStore> lqw = buildQueryWrapper(bo);
        Page<BaseStoreVo> page = baseStoreMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    /**
     * 查询店铺列表
     *
     * @param bo 查询条件
     * @return 店铺列表
     */
    @Override
    public List<BaseStoreVo> queryList(BaseStoreBo bo) {
        LambdaQueryWrapper<BaseStore> lqw = buildQueryWrapper(bo);
        return baseStoreMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BaseStore> buildQueryWrapper(BaseStoreBo bo) {
        return Wrappers.<BaseStore>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getStoreName()), BaseStore::getStoreName, bo.getStoreName())
            .eq(StringUtils.isNotBlank(bo.getStoreCode()), BaseStore::getStoreCode, bo.getStoreCode())
            .eq(bo.getGroupId() != null, BaseStore::getGroupId, bo.getGroupId())
            .eq(StringUtils.isNotBlank(bo.getPlatform()), BaseStore::getPlatform, bo.getPlatform())
            .like(StringUtils.isNotBlank(bo.getStorePlatformName()), BaseStore::getStorePlatformName, bo.getStorePlatformName())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseStore::getStatus, bo.getStatus())
            .orderByAsc(BaseStore::getOrderNum, BaseStore::getStoreId);
    }

    /**
     * 新增店铺
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    @Override
    public Boolean insertByBo(BaseStoreBo bo) {
        BaseStore add = MapstructUtils.convert(bo, BaseStore.class);
        boolean flag = baseStoreMapper.insert(add) > 0;
        if (flag) {
            bo.setStoreId(add.getStoreId());
        }
        return flag;
    }

    /**
     * 修改店铺
     *
     * @param bo 业务对象
     * @return 是否成功
     */
    @Override
    public Boolean updateByBo(BaseStoreBo bo) {
        BaseStore update = MapstructUtils.convert(bo, BaseStore.class);
        return baseStoreMapper.updateById(update) > 0;
    }

    /**
     * 批量删除店铺
     *
     * @param ids     主键集合
     * @param isValid 是否校验
     * @return 是否成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // TODO 业务校验
        }
        return baseStoreMapper.deleteByIds(ids) > 0;
    }

}
