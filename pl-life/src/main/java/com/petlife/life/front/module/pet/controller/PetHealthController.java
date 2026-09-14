package com.petlife.life.front.module.pet.controller;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.pet.domain.entity.GrowthRecords;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordAddForm;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetHealthRecordVO;
import com.petlife.life.front.module.pet.service.PetHealthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pet/health")
@RequiredArgsConstructor
public class PetHealthController {


    private final PetHealthRecordService petHealthRecordService;

    /**
     * 新增健康记录
     */
    @PostMapping("/record/add")
    public ResponseDTO<?> addHealthRecord(@RequestBody PetHealthRecordAddForm addForm) {
        return petHealthRecordService.saveHealthRecord(addForm);
    }

    /**
     * 根据ID删除健康记录
     */
    @DeleteMapping("/record/delete/{id}")
    @Operation(summary = "删除健康记录", description = "返回删除的健康记录ID")
    public ResponseDTO<Long> deleteHealthRecord(@PathVariable Long id) {
        return petHealthRecordService.deleteHealthRecordById(id);
    }

    /**
     * 更新健康记录
     */
    @PutMapping("/record/update")
    public ResponseDTO<?> updateHealthRecord(@RequestBody PetHealthRecordUpdateForm updateForm) {
        return petHealthRecordService.updateHealthRecord(updateForm);
    }

    /**
     * 根据宠物ID查询健康记录列表
     */
    @GetMapping("/list/{id}")
    @Operation(summary = "查询健康记录列表", description = "返回健康记录列表")
    public ResponseDTO<PetHealthRecordVO> getAllByPetId(@PathVariable Long id) {
        return petHealthRecordService.listHealthRecordsByPetId(id);
    }
    /**
     * 根据ID查询健康记录
     */
    @GetMapping("/growth/{id}")
    @Operation(summary = "查询成长记录", description = "返回成长记录")
    public ResponseDTO<List<GrowthRecords>> getGrowthRecordById(@PathVariable Long id) {
        return petHealthRecordService.getGrowthRecordById(id);
    }


}