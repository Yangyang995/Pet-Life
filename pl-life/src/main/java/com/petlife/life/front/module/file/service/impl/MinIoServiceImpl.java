package com.petlife.life.front.module.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.config.BigFileClient;
import com.petlife.base.constant.SystemConstant;
import com.petlife.life.front.module.file.domain.dto.UploadDTO;
import com.petlife.life.front.module.file.domain.entity.FileRecord;
import com.petlife.life.front.module.file.domain.entity.UploadTask;
import com.petlife.life.front.module.file.domain.form.ConfirmChunkForm;
import com.petlife.life.front.module.file.domain.form.FileForm;
import com.petlife.life.front.module.file.service.FileRecordService;
import com.petlife.life.front.module.file.service.MinIoService;
import com.petlife.life.front.module.file.service.UploadTaskService;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import io.minio.messages.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MinIoServiceImpl implements MinIoService {


    private final MinioClient minioClient;
    private final BigFileClient bigFileClient;

    private final FileRecordService fileRecordService;
    private final UploadTaskService uploadTaskService;
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.endpoint}")
    private String endpoint;

    // 分片上传临时桶名
    private static final String CHUNK_BUCKET_NAME = "chunk-temp-bucket";

    // 存储分片上传状态
    private final ConcurrentHashMap<String, List<Integer>> chunkUploadStatus = new ConcurrentHashMap<>();

    /**
     * 上传文件
     */
    @Override
    public String uploadFile(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            // 检查桶是否存在，不存在则创建
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 返回完整的文件访问路径
            return endpoint + "/" + bucketName + "/" + fileName;

        } catch (Exception e) {
            // 【关键修改】打印错误日志，让你看到真实原因
            e.printStackTrace();

            // 【关键修改】抛出异常，让上层知道上传失败，而不是返回null
            throw new RuntimeException("MinIO文件上传失败：" + e.getMessage());
        }
    }
    @Override
    public ResponseDTO<String> uploadFile01(MultipartFile file) {
        String s = uploadFile(file);
        if (s==null)
            return ResponseDTO.userErrorParam("上传失败");
        return ResponseDTO.ok(s);
    }
    @Override
    public String uploadTempFile(MultipartFile file) {
        String bucketName = "temp-bucket";
        try {
            if (!isAllowedFile(file, "picture"))
                throw new RuntimeException("文件格式不正确");
            if (file.getSize() > SystemConstant.MAX_PICTURE_SIZE)
                throw new RuntimeException("文件大小超出限制");

            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            // 检查桶是否存在，不存在则创建
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 返回文件存储路径（格式：桶名/文件名）
            return   endpoint+ "/"+ bucketName + "/" + fileName;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 下载文件
     */
    @Override
    public void downloadFile(String objectName, HttpServletResponse response) {
        String s=objectName.substring(objectName.lastIndexOf("/") + 1);

        try (InputStream in = getFileInputStream(objectName);
             OutputStream out = response.getOutputStream()) {

            // 设置响应头（支持浏览器下载）
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(s, StandardCharsets.UTF_8.name()));

            // 写入响应流
            byte[] buffer = new byte[1024];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            in.close();
            out.flush();
            out.close();
        } catch (Exception e) {
            throw new RuntimeException("文件下载失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件
     */
    @Override
    public boolean deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName.substring(objectName.lastIndexOf("/") + 1))
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean deleteTempFile(String objectName) {
        String bucketName = "temp-bucket";
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName.substring(objectName.lastIndexOf("/") + 1))
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取文件输入流
     */
    @Override
    public InputStream getFileInputStream(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName.substring(objectName.lastIndexOf("/") + 1))
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("获取文件流失败：" + e.getMessage());
        }
    }

    //判断文件是否存在
    @Override
    public boolean isObjectExists(String objectName) {
        try {
            // 调用statObject方法获取文件信息，如果文件不存在会抛出异常
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName.substring(objectName.lastIndexOf("/") + 1))
                            .build()
            );
            // 没有抛出异常，说明文件存在
            return true;
        } catch (ErrorResponseException e) {
            // 捕获404异常（文件不存在）
            if (e.errorResponse().code().equals("NoSuchKey")) {
                return false;
            }
            // 其他错误（如桶不存在等）
            throw new RuntimeException("判断文件存在性失败：" + e.getMessage());
        } catch (InvalidKeyException | InvalidResponseException | IOException
                 | NoSuchAlgorithmException | ServerException | InsufficientDataException
                 | InternalException | XmlParserException e) {
            // 处理其他异常
            throw new RuntimeException("判断文件存在性失败：" + e.getMessage());
        }
    }


    // 补充：复制文件（从临时桶到正式桶）
    @Override
    public boolean copyFile(String sourceBucket, String sourceObjectName, String targetBucket, String targetObjectName) {
        try {
            // 检查目标桶是否存在
            boolean targetBucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(targetBucket).build()
            );
            if (!targetBucketExists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(targetBucket).build()
                );
            }

            // 从源桶复制到目标桶（8.5.2版本使用 CopySource 构建源文件信息）
            minioClient.copyObject(
                    CopyObjectArgs.builder()
                            .source(
                                    // 关键修改：用 CopySource 替代 CopyObjectArgs.Source
                                    CopySource.builder()
                                            .bucket(sourceBucket)
                                            .object(sourceObjectName)
                                            .build()
                            )
                            .bucket(targetBucket)
                            .object(targetObjectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 批量删除临时桶文件
    @Override
    public void batchDeleteTempFiles(List<String> objectNames) {
        String tempBucket = "temp-bucket";
        try {
            for (String objectName : objectNames) {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(tempBucket)
                                .object(objectName)
                                .build()
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("批量删除临时文件失败：" + e.getMessage());
        }
    }

    // 补充：获取临时桶所有文件
    @Override
    public List<String> listTempObjects() {
        String tempBucket = "temp-bucket";
        List<String> objectNames = new ArrayList<>();
        try {
            // 遍历临时桶中的所有文件
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(tempBucket)
                            .recursive(true)
                            .build()
            );
            for (Result<Item> result : results) {
                Item item = result.get();
                objectNames.add(item.objectName()); // 收集文件名
            }
            return objectNames;
        } catch (Exception e) {
            throw new RuntimeException("获取临时文件列表失败：" + e.getMessage());
        }
    }

    //获取文件最后修改时间的方法
    @Override
    public Instant getObjectLastModified(String bucketName, String objectName) throws Exception {
        StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
        return stat.lastModified().toInstant(); // 返回文件最后修改时间
    }

    //判断是否是正确的格式
    @Override
    public boolean isAllowedFile(MultipartFile file, String type) {
        List<String> allowedExtensions = new ArrayList<>();
        // 允许的文件扩展名
        if (type.equals("video")) {
            allowedExtensions = Arrays.asList("mp4", "webm", "mov");
        }
        else if (type.equals("picture")) {
            allowedExtensions = Arrays.asList("jpg", "jpeg", "png", "gif");
        }

        if (file.isEmpty()) {
            return false;
        }

        // 获取文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }

        // 获取文件扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();

        return allowedExtensions.contains(extension);
    }

    // 分片上传相关方法实现

    @Override
    public String initChunkUpload(String fileName, Long totalSize, Long chunkSize) {
        try {
            // 生成文件唯一标识
            String fileId = UUID.randomUUID().toString();

            // 确保分片上传临时桶存在
            boolean chunkBucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(CHUNK_BUCKET_NAME).build()
            );
            if (!chunkBucketExists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(CHUNK_BUCKET_NAME).build()
                );
            }

            // 初始化分片上传状态
            chunkUploadStatus.put(fileId, new ArrayList<>());

            return fileId;
        } catch (Exception e) {
            throw new RuntimeException("初始化分片上传失败：" + e.getMessage());
        }
    }

    @Override
    public boolean uploadChunk(String fileId, Integer chunkIndex, byte[] chunkData) {
        try {
            // 检查文件ID是否有效
            if (!chunkUploadStatus.containsKey(fileId)) {
                throw new RuntimeException("文件ID无效或已过期");
            }

            // 检查分片是否已上传
            List<Integer> uploadedChunks = chunkUploadStatus.get(fileId);
            if (uploadedChunks.contains(chunkIndex)) {
                return true; // 分片已存在，返回成功
            }

            // 上传分片到MinIO
            String chunkObjectName = fileId + "/" + chunkIndex;

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(CHUNK_BUCKET_NAME)
                    .object(chunkObjectName)
                    .stream(new java.io.ByteArrayInputStream(chunkData), chunkData.length, -1)
                    .contentType("application/octet-stream")
                    .build()
            );

            // 更新上传状态
            uploadedChunks.add(chunkIndex);

            return true;
        } catch (Exception e) {
            throw new RuntimeException("上传分片失败：" + e.getMessage());
        }
    }

    @Override
    public String completeChunkUpload(String fileId, String fileName, Integer totalChunks) {
        try {
            // 检查文件ID是否有效
            if (!chunkUploadStatus.containsKey(fileId)) {
                throw new RuntimeException("文件ID无效或已过期");
            }

            List<Integer> uploadedChunks = chunkUploadStatus.get(fileId);

            // 检查是否所有分片都已上传
            if (uploadedChunks.size() != totalChunks) {
                throw new RuntimeException("分片上传不完整，已上传：" + uploadedChunks.size() + "/" + totalChunks);
            }

            // 生成最终文件名
            String finalFileName = UUID.randomUUID().toString() + "_" + fileName;

            // 确保目标桶存在
            boolean bucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
            );
            if (!bucketExists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
                );
            }

            // 创建合并后的文件
            List<ComposeSource> sources = new ArrayList<>();
            for (int i = 0; i < totalChunks; i++) {
                String chunkObjectName = fileId + "/" + i;
                sources.add(
                    ComposeSource.builder()
                        .bucket(CHUNK_BUCKET_NAME)
                        .object(chunkObjectName)
                        .build()
                );
            }

            // 合并分片
            minioClient.composeObject(
                ComposeObjectArgs.builder()
                    .bucket(bucketName)
                    .object(finalFileName)
                    .sources(sources)
                    .build()
            );

            // 清理临时分片文件
            for (int i = 0; i < totalChunks; i++) {
                String chunkObjectName = fileId + "/" + i;
                minioClient.removeObject(
                    RemoveObjectArgs.builder()
                        .bucket(CHUNK_BUCKET_NAME)
                        .object(chunkObjectName)
                        .build()
                );
            }

            // 清理上传状态
            chunkUploadStatus.remove(fileId);

            // 返回文件访问路径
            return endpoint + "/" + bucketName + "/" + finalFileName;
        } catch (Exception e) {
            throw new RuntimeException("完成分片上传失败：" + e.getMessage());
        }
    }

    @Override
    public List<Integer> checkChunkUploadStatus(String fileId) {
        if (!chunkUploadStatus.containsKey(fileId)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(chunkUploadStatus.get(fileId));
    }

    @Override
    public boolean cancelChunkUpload(String fileId) {
        try {
            if (!chunkUploadStatus.containsKey(fileId)) {
                return true; // 文件ID不存在，视为取消成功
            }

            List<Integer> uploadedChunks = chunkUploadStatus.get(fileId);

            // 删除所有已上传的分片
            for (Integer chunkIndex : uploadedChunks) {
                String chunkObjectName = fileId + "/" + chunkIndex;
                minioClient.removeObject(
                    RemoveObjectArgs.builder()
                        .bucket(CHUNK_BUCKET_NAME)
                        .object(chunkObjectName)
                        .build()
                );
            }

            // 清理上传状态
            chunkUploadStatus.remove(fileId);

            return true;
        } catch (Exception e) {
            throw new RuntimeException("取消分片上传失败：" + e.getMessage());
        }
    }

    @Override
    public ResponseDTO<UploadDTO> upload(FileForm fileForm) {
        // 1. 校验文件是否已上传
        String fileHash = fileForm.getFileHash();

        UploadDTO result = new UploadDTO();

        FileRecord fileRecord = fileRecordService.getBaseMapper().selectOne(new LambdaQueryWrapper<FileRecord>().eq(FileRecord::getFileHash,fileHash).ge(FileRecord::getExpiredTime,LocalDateTime.now()));
        //1.1 文件记录不存在，开启新的分片上传任务
        if(fileRecord == null){
            // 1.1.1 文件记录不存在，开启新的分片上传任务
            Map<String,Object> result1 = initChunkUpload02(fileForm.getFileName(), fileForm.getChunkCount());
            String uploadId = (String) result1.get("uploadId");
            List<UploadDTO.chunkInfo> chunkList = (List<UploadDTO.chunkInfo>) result1.get("chunkList");
            // 1.1.2 创建上传任务记录
            synchronized (fileHash){
                CompletableFuture.runAsync(() -> {
                    for(UploadDTO.chunkInfo chunkInfo : chunkList){
                        UploadTask uploadTask = new UploadTask()
                                .setChunkIndex(chunkInfo.getChunkIndex())
                                .setSrc(chunkInfo.getSrc())
                                .setUploadId(uploadId)
                                .setStatus(0)
                                .setExpiredTime(LocalDateTime.now().plusDays(1));
                        uploadTaskService.getBaseMapper().insert(uploadTask);
                    }
                }, threadPoolTaskExecutor);
                // 1.1.3 保存文件记录
                fileRecord = new FileRecord()
                        .setFileHash(fileHash)
                        .setFileName(fileForm.getFileName())
                        .setFileSize(fileForm.getFileSize())
                        .setSrc(null)
                        .setIsMerged(0)
                        .setUploadId(uploadId)
                        .setExpiredTime(LocalDateTime.now().plusDays(1));
                fileRecordService.getBaseMapper().insert(fileRecord);
            }

            //1.1.3 保存分片上传人物
            result.setUploadId(uploadId)
                    .setExist( false)
                    .setChunkList(chunkList)
                    .setObjectName(fileRecord.getFileName());


            return ResponseDTO.success(result);
        }
        if(fileRecord.getIsMerged() == 1){
            // 1.1文件已上传，返回已上传的URL
            result.setExist(true);
            result.setSrc(fileRecord.getSrc());
            return ResponseDTO.success(result);
        }
        //1.2 文件未上传 判断是否是断点上传

        List<UploadTask> uploadTasks = uploadTaskService.getBaseMapper().selectList(new LambdaQueryWrapper<UploadTask>().eq(UploadTask::getUploadId, fileRecord.getUploadId()).eq(UploadTask::getStatus, 0));
        if(!uploadTasks.isEmpty()){
            List<UploadDTO.chunkInfo> chunkList = new ArrayList<>();
            for(UploadTask uploadTask : uploadTasks){
                    UploadDTO.chunkInfo chunkInfo = new UploadDTO.chunkInfo();
                    chunkInfo.setChunkIndex(uploadTask.getChunkIndex());
                    chunkInfo.setSrc(uploadTask.getSrc());
                    chunkList.add(chunkInfo);
            }
            result.setExist(true);
            result.setChunkList(chunkList);
            return ResponseDTO.success(result);
        }
        // 1.2.2 不是断点上传，返回空列表
        result.setExist(false);
        return ResponseDTO.fail("服务器数据库异常");
    }
    /**
     * @return 是否上传成功
     */
    public ResponseDTO<Boolean> confirmChunkUpload(ConfirmChunkForm confirmChunkForm) {
        UploadTask uploadTask = new UploadTask();
        uploadTask.setUploadId(confirmChunkForm.getUploadId());
        uploadTask.setChunkEtag(confirmChunkForm.getChunkEtag());
        uploadTask.setChunkIndex(confirmChunkForm.getChunkIndex());
        if(confirmChunkForm.getSuccess()){
            uploadTask.setStatus(1);
        }else{
            uploadTask.setStatus(2);
        }
        int update = uploadTaskService.getBaseMapper().update(uploadTask, new LambdaUpdateWrapper<UploadTask>().eq(UploadTask::getUploadId, confirmChunkForm.getUploadId()).eq(UploadTask::getChunkIndex, confirmChunkForm.getChunkIndex()));
        return ResponseDTO.success(update > 0);
    }

    /**
     * 初始化分片上传
     * @param fileName 文件名
     * @param totalChunks 分片数量
     * @return Map<String,Object>
     *     uploadId    分片上传任务ID
     *     chunkList   分片信息列表
     *     objectName 文件名
     * 分片上传任务信息
     */

    public Map<String,Object> initChunkUpload02(String fileName, Integer totalChunks) {
        try {
            Map<String,Object> result = new HashMap<>();
            // 生成唯一的文件ID
            String fileId = UUID.randomUUID().toString();
            List<UploadDTO.chunkInfo> chunkInfoList = new ArrayList<>();

            // 创建分片上传任务
            String uploadID = bigFileClient.initMultiPartUpload(bucketName, fileId + "/" + fileName);
            for(int i=0;i<totalChunks;i++){
                String url = this.generateUploadFileURL(fileId, i);
                UploadDTO.chunkInfo chunkInfo = new UploadDTO.chunkInfo();
                chunkInfo.setChunkIndex( i);
                chunkInfo.setSrc(url);
                chunkInfoList.add(chunkInfo);
            }
            result.put("objectName",fileId + "/" + fileName);
            result.put("uploadId",uploadID);
            result.put("chunkList",chunkInfoList);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("初始化分片上传失败：" + e.getMessage());
        }
    }

    public ResponseDTO<String> mergeChunk(String uploadID, String objectName) {
        try {
            List<UploadTask> uploadTasks = uploadTaskService.getBaseMapper().selectList(new LambdaQueryWrapper<UploadTask>().eq(UploadTask::getUploadId, uploadID));
            // 检查是否所有分片都已上传
            if(uploadTasks.stream().anyMatch(task -> task.getStatus() != 1)){
                return ResponseDTO.fail("存在未上传的分片");
            }
            Part[] parts = bigFileClient.listMultipart(bucketName, null, objectName, null, null, uploadID, null, null)
                    .result().partList().toArray(new Part[0]);

            ObjectWriteResponse objectWriteResponse = bigFileClient.mergeMultipartUpload(bucketName, objectName, uploadID, parts);

            // 构建访问URL
            String finalObjectName = objectWriteResponse.object();
            String src = endpoint + "/" + bucketName + "/" + finalObjectName;
            fileRecordService.getBaseMapper().update(new FileRecord().setSrc(src).setIsMerged(1), new LambdaUpdateWrapper<FileRecord>().eq(FileRecord::getUploadId, uploadID));

            return ResponseDTO.success(src);
        } catch (Exception e) {
            throw new RuntimeException("合并分片失败：" + e.getMessage());
        }
    }

    /**
     * 获取分一个分片的上传的url
     * @param uploadId 上传ID
     * @param chunkIndex 分片索引
     * @return 上传URL
     */

    private String generateUploadFileURL(String uploadId, int chunkIndex) {
        try{
            Map<String,String> extraQueryParams = new HashMap<>();
            extraQueryParams.put("uploadId",uploadId);
            extraQueryParams.put("partNumber",String.valueOf(chunkIndex + 1));
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucketName)
                            .object(uploadId + "/" + chunkIndex)
                            .extraQueryParams(extraQueryParams)
                            .expiry(1, TimeUnit.DAYS)
                            .build()
            );
        }catch (Exception e){
            throw new RuntimeException("生成上传URL失败：" + e.getMessage());
        }
    }
}