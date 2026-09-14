package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterCollections;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.FosterCollectionsMapper;
import com.petlife.life.front.module.user.mapper.FosterServicesMapper;
import com.petlife.life.front.module.user.service.IFosterCollectionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Primary
public class FosterCollectionsServiceImpl extends ServiceImpl<FosterCollectionsMapper, FosterCollections> implements IFosterCollectionsService {

    @Autowired
    private FosterCollectionsMapper fosterCollectionsMapper;
    @Autowired
    private FosterServicesMapper fosterServicesMapper;

    @Override
    public ResponseDTO<String> collectService(Long serviceId) {
        if (serviceId == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.fail("用户未登录");
        }
        // 检查服务是否存在
        FosterServices fosterServices = fosterServicesMapper.selectById(serviceId);
        if (fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 检查用户是否已收藏该服务
        FosterCollections fosterCollections = fosterCollectionsMapper.selectOne(new LambdaQueryWrapper<FosterCollections>()
                .eq(FosterCollections::getUserId, user.getId())
                .eq(FosterCollections::getProviderId, fosterServices.getProviderId())
                .eq(FosterCollections::getServiceId, serviceId));
        if (fosterCollections != null) {
            return ResponseDTO.fail("用户已收藏该服务");
        }
        FosterCollections collections = new FosterCollections();
        collections.setUserId(user.getId());
        collections.setProviderId(fosterServices.getProviderId());
        collections.setServiceId(serviceId);
        collections.setIsDeleted(0);
        collections.setCreateTime(LocalDateTime.now());
        collections.setUpdateTime(LocalDateTime.now());
        fosterCollectionsMapper.insert(collections);
        return ResponseDTO.success("收藏成功");
    }

    @Override
    public ResponseDTO<String> deleteService(Long collectionId) {
        if (collectionId == null) {
            return ResponseDTO.fail("收藏ID不能为空");
        }
        //检查收藏是否存在
        FosterCollections collections = getById(collectionId);
        if (collections == null) {
            return ResponseDTO.fail("收藏不存在");
        }
        //删除收藏
        boolean success = this.removeById(collectionId);
        if(!success) {
            return ResponseDTO.fail("删除失败");
        }
        return ResponseDTO.success("删除成功");
    }

    @Override
    public ResponseDTO<PageResult<FosterServicesVO>> getCollections(Long userId, Integer pageNum, Integer pageSize) {
        if(userId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        Page<FosterCollections> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FosterCollections> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterCollections::getUserId, userId)
                .eq(FosterCollections::getIsDeleted, 0)
                        .orderByDesc(FosterCollections::getCreateTime);
        page = fosterCollectionsMapper.selectPage(page, queryWrapper);
        if(page.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("用户未收藏任何服务");
        }
        Page<FosterServices> page1 = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FosterServices> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.in(FosterServices::getId, page.getRecords().stream().map(FosterCollections::getServiceId).toList());
        page1 = fosterServicesMapper.selectPage(page1, queryWrapper1);
        if(page1.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("用户收藏的服务不存在");
        }
        IPage<FosterServicesVO> convert = page1.convert(FosterServicesVO::fromEntity);
        PageResult<FosterServicesVO> fosterServicesFormPageResult = PageResult.of(
                convert.getCurrent(),
                convert.getSize(),
                convert.getTotal(),
                convert.getPages(),
                convert.getRecords()
        );
        return ResponseDTO.success(fosterServicesFormPageResult);
    }

    @Override
    public ResponseDTO<FosterServicesDetailVO> getCollectionsDetail(Long collectionId) {
        if(collectionId == null) {
            return ResponseDTO.fail("收藏ID不能为空");
        }
        //检查收藏是否存在
        LambdaQueryWrapper<FosterCollections> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterCollections::getServiceId, collectionId)
                .eq(FosterCollections::getIsDeleted, 0);
        FosterCollections collections = fosterCollectionsMapper.selectOne(queryWrapper);
        if (collections == null) {
            return ResponseDTO.fail("收藏不存在");
        }
        //查询服务详情
        FosterServices fosterServices = fosterServicesMapper.selectById(collections.getServiceId());
        if (fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        //转换为VO
        FosterServicesDetailVO fosterServicesDetailVO = FosterServicesDetailVO.fromEntity(fosterServices);
        return ResponseDTO.success(fosterServicesDetailVO);
    }
}
