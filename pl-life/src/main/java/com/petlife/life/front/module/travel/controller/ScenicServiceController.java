package com.petlife.life.front.module.travel.controller;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.ScenicServiceForm;
import com.petlife.life.front.module.travel.domain.vo.ScenicServiceVO;
import com.petlife.life.front.module.travel.service.ScenicServiceIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/travel/scenic/service")
@RequiredArgsConstructor
@Tag(name = "景区可提供服务")
public class ScenicServiceController {

    private final ScenicServiceIService scenicServiceIService;

    @GetMapping("/list")
    @Operation(summary = "按景区产品ID查询服务列表")
    public ResponseDTO<List<ScenicServiceVO>> list(@RequestParam Long productId) {
        return scenicServiceIService.listByProductId(productId);
    }

    @PostMapping
    @Operation(summary = "新增服务项")
    public ResponseDTO<Long> create(@Valid @RequestBody ScenicServiceForm form) {
        return scenicServiceIService.create(form);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新服务项")
    public ResponseDTO<Boolean> update(@PathVariable Long id, @Valid @RequestBody ScenicServiceForm form) {
        return scenicServiceIService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除服务项")
    public ResponseDTO<Boolean> delete(@PathVariable Long id) {
        return scenicServiceIService.delete(id);
    }
}
