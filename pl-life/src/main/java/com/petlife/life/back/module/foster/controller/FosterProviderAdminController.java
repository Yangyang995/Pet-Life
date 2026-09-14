package com.petlife.life.back.module.foster.controller;


import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.service.FosterProviderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/foster/provider/admin")
public class FosterProviderAdminController {

    @Autowired
    @Qualifier("fosterProviderServiceImpl")
    private FosterProviderService fosterProviderService;

    @GetMapping("get/{id}")
    @Operation(summary = "根据用户id获取寄养机构详细信息", description = "根据用户id查询寄养机构的详细信息")
    public ResponseDTO<FosterProviderEntity> getFosterProviderById(@PathVariable("id") Long userID) {
        return fosterProviderService.getProviderByUserId(userID);
    }



}
