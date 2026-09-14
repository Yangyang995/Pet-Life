package com.petlife.life.front.module.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import com.petlife.life.front.module.user.service.IFosterCollectionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/fosterCollections")
@Tag(name = "寄养收藏相关接口")
public class FosterCollectionsController {

    @Autowired
    private IFosterCollectionsService fosterCollectionsService;

    @PostMapping("/collectService")
    @Operation(summary = "收藏寄养服务")
    public ResponseDTO<String> collectService(Long serviceId) {
        return fosterCollectionsService.collectService(serviceId);
    }

    @PostMapping("/deleteService")
    @Operation(summary = "删除寄养服务")
    public ResponseDTO<String> deleteService(Long collectionId) {
        return fosterCollectionsService.deleteService(collectionId);
    }

    @GetMapping("/getCollections")
    @Operation(summary = "分页获取收藏寄养服务")
    public ResponseDTO<PageResult<FosterServicesVO>> getCollections(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserHolder.getUser().getId();
        return fosterCollectionsService.getCollections(userId, pageNum, pageSize);
    }

    @GetMapping("/getCollectionsDetail")
    @Operation(summary = "获取收藏寄养服务详情")
    public ResponseDTO<FosterServicesDetailVO> getCollectionsDetail(Long collectionId) {
        return fosterCollectionsService.getCollectionsDetail(collectionId);
    }


}
