package com.petlife.life.front.module.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.AdditionalServicesForm;
import com.petlife.life.front.module.user.domain.Form.FosterSearchForm;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.vo.AdditionalServicesVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import com.petlife.life.front.module.user.service.IFosterServicesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/fosterServices")
@Tag(name = "寄养服务接口")
public class FosterServicesController {

    @Autowired
    private IFosterServicesService fosterServicesService;

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/addFosterServices")
    @Operation(summary = "添加寄养服务")
    public ResponseDTO<Map<String, Object>> addFosterServices(@RequestBody FosterServicesForm fosterServicesForm) {
        return fosterServicesService.addFosterServices(fosterServicesForm);
    }

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/addAdditionalServices")
    @Operation(summary = "添加附加服务")
    public ResponseDTO<String> addAdditionalServices(@RequestBody AdditionalServicesForm additionalServicesForm) {
        return fosterServicesService.addAdditionalServices(additionalServicesForm);
    }

    @GetMapping("/getAdditionalServices")
    @Operation(summary = "获取附加服务")
    public ResponseDTO<PageResult<AdditionalServicesVO>> getAdditionalServices(@RequestParam Long serviceId,
                                                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return fosterServicesService.getAdditionalServices(serviceId, pageNum, pageSize);
    }

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/deleteFosterServices")
    @Operation(summary = "删除寄养服务")
    public ResponseDTO<String> deleteFosterServices(@RequestParam Long id) {
        return fosterServicesService.deleteFosterServices(id);
    }

    @PostMapping("/FosterServicesDetails")
    @Operation(summary = "获取寄养服务详情")
    public ResponseDTO<FosterServicesDetailVO> getFosterServicesDetails(@RequestParam Long id) {
        return fosterServicesService.getFosterServicesDetails(id);
    }

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/updateFosterServices")
    @Operation(summary = "更新寄养服务")
    public ResponseDTO<String> updateFosterServices(@RequestBody FosterServicesForm fosterServicesForm,
                                                    @RequestParam Long id) {
        return fosterServicesService.updateFosterServices(fosterServicesForm, id);
    }

    @GetMapping("/searchFosterServices")
    @Operation(summary = "分页查看寄养服务")
    public ResponseDTO<PageResult<FosterServicesVO>> searchFosterServices(@RequestParam Long providerId,
                                                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return fosterServicesService.searchFosterServices(providerId, pageNum, pageSize);
    }

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/updateStatus")
    @Operation(summary = "更新上架，下架状态")
    public ResponseDTO<String> updateStatus(@RequestParam Long id,
                                            @RequestParam Integer status) {
        return fosterServicesService.updateStatus(id, status);
    }

    @PostMapping("/conditionQueryService")
    @Operation(summary = "条件查询寄养服务")
    public ResponseDTO<PageResult<FosterServicesVO>> conditionQueryService(@RequestBody FosterSearchForm fosterSearchForm,
                                                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        return fosterServicesService.conditionQueryService(fosterSearchForm, pageNum, pageSize);
    }

    @GetMapping("/getRecent30DaysVacancy")
    @Operation(summary = "获取最近30天每日空位状态")
    public ResponseDTO<int[]> getRecent30DaysVacancy(@RequestParam Long serviceId) {
        return fosterServicesService.getRecent30DaysVacancy(serviceId);
    }


}

