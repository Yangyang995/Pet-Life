package com.petlife.life.front.module.file.service;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.file.domain.dto.UploadDTO;
import com.petlife.life.front.module.file.domain.form.ConfirmChunkForm;
import com.petlife.life.front.module.file.domain.form.FileForm;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;

public interface MinIoService {

    /**
     * 上传文件到MinIO
     * @param file 上传的文件
     * @return 存储路径
     */
    String uploadFile(MultipartFile file);
    ResponseDTO<String> uploadFile01(MultipartFile file);

    String uploadTempFile(MultipartFile file);

    /**
     * 从MinIO下载文件
     * @param objectName 文件名
     * @param response 响应流（用于浏览器下载）
     */
    void downloadFile(String objectName, HttpServletResponse response);

    /**
     * 删除MinIO中的文件
     * @param objectName 文件名
     * @return 是否删除成功
     */
    boolean deleteFile(String objectName);

    boolean deleteTempFile(String objectName);

    /**
     * 获取文件输入流
     * @param objectName 文件名
     * @return 输入流
     */
    InputStream getFileInputStream(String objectName);

    //判断文件是否存在
    boolean isObjectExists(String objectName);

    boolean copyFile(String sourceBucket, String sourceObjectName, String targetBucket, String targetObjectName);

    void batchDeleteTempFiles(List<String> objectNames);

    List<String> listTempObjects();

    Instant getObjectLastModified(String bucketName, String objectName) throws Exception;

    boolean isAllowedFile(MultipartFile file, String type);
 // =================== 自定义分片上传 ===================
    /**
     * 初始化分片上传
     * @param fileName 文件名
     * @param totalSize 文件总大小
     * @param chunkSize 分片大小
     * @return 文件唯一标识
     */
    String initChunkUpload(String fileName, Long totalSize, Long chunkSize);

    /**
     * 上传分片
     * @param fileId 文件唯一标识
     * @param chunkIndex 分片索引
     * @param chunkData 分片数据
     * @return 上传结果
     */
    boolean uploadChunk(String fileId, Integer chunkIndex, byte[] chunkData);

    /**
     * 完成分片上传
     * @param fileId 文件唯一标识
     * @param fileName 文件名
     * @param totalChunks 总分片数
     * @return 文件存储路径
     */
    String completeChunkUpload(String fileId, String fileName, Integer totalChunks);

    /**
     * 检查分片上传状态
     * @param fileId 文件唯一标识
     * @return 已上传的分片索引列表
     */
    List<Integer> checkChunkUploadStatus(String fileId);

    /**
     * 取消分片上传
     * @param fileId 文件唯一标识
     * @return 是否取消成功
     */
    boolean cancelChunkUpload(String fileId);
    // ==================== 使用minio-java-sdk实现分片上传 ====================
    ResponseDTO<UploadDTO>  upload(FileForm fileForm);
    /**
     * 确认分片上传
     * @param confirmChunkForm 确认分片上传表单
     * @return 是否上传成功
     */
    ResponseDTO<Boolean> confirmChunkUpload(ConfirmChunkForm confirmChunkForm);


    /**
     * 合并分片上传
     * @param uploadId 上传任务ID
     * @param objectName 文件名
     * @return 文件存储路径
     */
    ResponseDTO<String> mergeChunk(String uploadId, String objectName);






}