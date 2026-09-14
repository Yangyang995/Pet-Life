package com.petlife.life.front.module.foster.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.domain.form.ProviderAddForm;
import com.petlife.life.front.module.foster.domain.form.ProviderUpdateForm;
import com.petlife.life.front.module.foster.domain.query.ProviderQuery;
import com.petlife.life.front.module.foster.domain.query.ProviderQueryByRedis;
import com.petlife.life.front.module.foster.domain.vo.FosterAuditCard;
import com.petlife.life.front.module.foster.domain.vo.ProviderAdminVO;
import com.petlife.life.front.module.foster.domain.vo.ProviderListVO;
import com.petlife.life.front.module.foster.domain.vo.ProviderVO;
import com.petlife.life.front.module.foster.service.FosterProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 寄养方控制器
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/foster/provider")
@Tag(name = "寄养方管理", description = "寄养方相关接口")
public class FosterProviderController {

    private final FosterProviderService fosterProviderService;

    @GetMapping("/judge")
    @Operation(summary = "根据用户ID判断是否已经添加过寄养方了")
    public ResponseDTO<Boolean> judgeByUserID() {
        return fosterProviderService.judgeByUserID();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "根据用户id获取寄养机构详细信息", description = "根据用户id查询寄养机构的详细信息")
    public ResponseDTO<FosterProviderEntity> getFosterProviderById(@PathVariable("id") Long userID) {
        return fosterProviderService.getProviderByUserId(userID);
    }


    @PostMapping("/add")
    @Operation(summary = "添加寄养方")
    public ResponseDTO<Long> addProvider(@Validated @RequestBody ProviderAddForm addForm) throws InterruptedException, JsonProcessingException {
        return fosterProviderService.addProvider(addForm);
    }

    @PutMapping("/update")
    @Operation(summary = "更新寄养方")
    public ResponseDTO<Boolean> updateProvider(@Validated @RequestBody ProviderUpdateForm updateForm) {
        return fosterProviderService.updateProvider(updateForm);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除寄养方")
    public ResponseDTO<Boolean> deleteProvider(@PathVariable Long id) {
        return fosterProviderService.deleteProvider(id);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取寄养方详情")
    public ResponseDTO<ProviderVO> getProviderById(@PathVariable Long id) {
        return fosterProviderService.getProviderById(id);
    }

    @GetMapping("/detail")
    @Operation(summary = "获取寄养方详情")
    public ResponseDTO<ProviderVO> getDetail( @RequestParam Long id) {
        return fosterProviderService.getProviderById(id);
    }


    @PostMapping("/aduit/{id}")
    @Operation(summary = "审核寄养方",description = "审核寄养方，状态值为1表示审核通过，状态值为2表示审核拒绝")
    public ResponseDTO<Boolean> verifyProvider(@PathVariable Long id,
                                               @RequestParam Integer status) {
        return fosterProviderService.verifyProvider(id, status);
    }


    @PostMapping("/listByPage")
    @Operation(summary = "分页条件查询寄养方列表", description = "经纬度查询,距离排序,半径默认是5KM")
    public ResponseDTO<PageResult<ProviderListVO>> getProviderPageList(@RequestBody ProviderQueryByRedis query) throws JsonProcessingException {
        return fosterProviderService.queryProviderPage(query);
    }

    @PostMapping("/admin/list")
    @Operation(summary = "后台分页条件查询", description = "后台分页条件查询")
    public ResponseDTO<PageResult<ProviderAdminVO>> getProviderList(@RequestBody ProviderQuery query) {
        return fosterProviderService.getProviderList(query);
    }

    @GetMapping("/card")
    @Operation(summary = "卡片功能")
    public ResponseDTO<FosterAuditCard> getFosterAuditCard() {
        return fosterProviderService.getFosterAuditCard();
    }
}