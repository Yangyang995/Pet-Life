package com.petlife.life.front.module.pet.controller;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.pet.domain.form.PetAddForm;
import com.petlife.life.front.module.pet.domain.form.PetUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetVO;
import com.petlife.life.front.module.pet.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {


    private final PetService petService;



    /**
     * 新增宠物信息
     */
    @PostMapping("/add")
    public ResponseDTO<Boolean> addPet(@RequestBody PetAddForm petAddForm ) {
        return petService.savePet(petAddForm);
    }

    /**
     * 根据ID删除宠物信息
     */
    @DeleteMapping("delete/{id}")
    public ResponseDTO<Boolean> deletePet(@PathVariable Long id) {
        return petService.deletePetById(id);
    }

    /**
     * 批量删除宠物信息
     */
    @DeleteMapping("/batch/delete")
    public ResponseDTO<Boolean> deletePets(@RequestBody List<Long> ids) {
        return petService.deletePetsByIds(ids);
    }

    /**
     * 更新宠物信息
     */
    @PutMapping("/update")
    public ResponseDTO<Boolean> updatePet(@RequestBody PetUpdateForm petUpdateForm) {
        return petService.updatePet(petUpdateForm);
    }

    /**
     * 根据ID查询宠物信息
     * @param userId 用户ID
     * @return 宠物VO对象
     */
    @GetMapping("/{id}")
    public ResponseDTO<List<PetVO>> listPetsByUserID(@PathVariable("id") Long userId) {
        return petService.listPetsByUserID(userId);
    }

    @GetMapping("/getOne/{id}")
    @Operation(summary = "根据宠物id查询宠物信息", description = "根据宠物id查询宠物信息")
    public ResponseDTO<PetVO> getPetById(@PathVariable("id") Long petId) {
        return petService.getPetById(petId);
    }



}