package com.petlife.life.front.module.file.controller;


import com.petlife.base.aop.LogLevel;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.file.domain.dto.UploadDTO;
import com.petlife.life.front.module.file.domain.form.ConfirmChunkForm;
import com.petlife.life.front.module.file.domain.form.FileForm;
import com.petlife.life.front.module.file.service.MinIoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file")
public class UploadFileController {

    private final MinIoService minIoService;


    @Operation(summary = "上传文件", description = "上传文件")
    @PostMapping("/upload")
    @LogLevel(desc = "上传文件")
    public ResponseDTO<String> uploadFile(MultipartFile file) {
        return minIoService.uploadFile01(file);
    }



    @Operation(summary = "初始化分片上传", description = "初始化大文件分片上传")
    @PostMapping("/chunk/init")
    public ResponseDTO<UploadDTO> initChunkUpload(@RequestBody FileForm fileForm) {
         return minIoService.upload(fileForm);
    }

    @Operation(summary = "确认分片成功上传", description = "确认大文件分片上传成功")
    @PostMapping("/chunk/confirm")
    public ResponseDTO<Boolean> confirmChunkUpload(@RequestBody ConfirmChunkForm form) {
        return minIoService.confirmChunkUpload(form);
    }

    @Operation(summary = "合并分片上传", description = "合并大文件分片上传")
    @PutMapping("/chunk/merge")
    public ResponseDTO<String> mergeChunkUpload(@RequestParam("uploadId") String uploadId, @RequestParam("objectName") String objectName) {
        return minIoService.mergeChunk(uploadId, objectName);
    }




}
