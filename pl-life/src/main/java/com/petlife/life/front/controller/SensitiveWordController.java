package com.petlife.life.front.controller;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.util.SensitiveWordFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensitive-word")
@RequiredArgsConstructor
@Tag(name = "违规词管理接口")
public class SensitiveWordController {

    private final SensitiveWordFilter sensitiveWordFilter;

    @PostMapping("/check")
    @Operation(summary = "检查文本是否包含违规词")
    public ResponseDTO<Boolean> checkSensitiveWord(@RequestBody String text) {
        boolean contains = sensitiveWordFilter.containsSensitiveWord(text);
        return ResponseDTO.success(contains);
    }

    @PostMapping("/find")
    @Operation(summary = "查找文本中的违规词")
    public ResponseDTO<List<String>> findSensitiveWords(@RequestBody String text) {
        List<String> words = sensitiveWordFilter.findSensitiveWords(text);
        return ResponseDTO.success(words);
    }

    @PostMapping("/filter")
    @Operation(summary = "过滤文本中的违规词")
    public ResponseDTO<String> filterSensitiveWords(
            @RequestBody String text,
            @RequestParam(defaultValue = "*") String replacement) {
        String filtered = sensitiveWordFilter.filterSensitiveWords(text, replacement);
        return ResponseDTO.success(filtered);
    }

    @PostMapping("/add")
    @Operation(summary = "添加违规词")
    public ResponseDTO<Boolean> addSensitiveWord(@RequestBody String word) {
        sensitiveWordFilter.addSensitiveWord(word);
        return ResponseDTO.success(true);
    }
}