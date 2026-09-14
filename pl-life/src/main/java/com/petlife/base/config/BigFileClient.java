package com.petlife.base.config;

import com.google.common.collect.Multimap;
import io.minio.CreateMultipartUploadResponse;
import io.minio.ListPartsResponse;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.errors.*;
import io.minio.messages.Part;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class BigFileClient extends MinioClient{
    public BigFileClient(MinioClient client) {
        super(client);
    }

    /**
     * 创建分片上传任务 - 在MinIO服务器上初始化一个分片上传会话
     * 获取uploadId - 返回一个唯一的uploadId，用于标识这次分片上传会话
     * @param bucket 存储桶名称
     * @param region 区域 (null 表示默认区域)
     * @param object 对象名称 (文件路径)
     * @param headers 额外的请求头
     * @param extraQueryParams 额外的查询参数
     * @return 上传ID
     */
    public String initMultiPartUpload(String bucket, String region, String object, Multimap<String, String> headers, Multimap<String, String> extraQueryParams)  {
        try {
            CreateMultipartUploadResponse response = this.createMultipartUpload(bucket, region, object, headers, extraQueryParams);
            return response.result().uploadId();
        } catch (IOException | InvalidKeyException | NoSuchAlgorithmException | InsufficientDataException | 
                 ServerException | InternalException | XmlParserException | InvalidResponseException | 
                 ErrorResponseException e) {
            throw new RuntimeException("初始化分片上传失败", e);
        }
    }
    /**
     * 合并分片上传 - 将之前初始化的分片上传任务合并为一个完整的对象
     * @param bucketName 存储桶名称
     * @param region 区域 (null 表示默认区域)
     * @param objectName 对象名称 (文件路径)
     * @param uploadId 上传ID (由initMultiPartUpload返回)
     * @param parts 分片信息数组
     * @param extraHeaders 额外的请求头
     * @param extraQueryParams 额外的查询参数
     * @return 合并后的对象写入响应
     */
    public ObjectWriteResponse mergeMultipartUpload(String bucketName, String region, String objectName, String uploadId, Part[] parts, Multimap<String, String> extraHeaders, Multimap<String, String> extraQueryParams)  {
         try {
            return this.completeMultipartUpload(bucketName, region, objectName, uploadId, parts, extraHeaders, extraQueryParams);
        } catch (IOException | InvalidKeyException | NoSuchAlgorithmException | InsufficientDataException |
                 ServerException | InternalException | XmlParserException | InvalidResponseException |
                 ErrorResponseException e) {
            throw new RuntimeException("合并分片上传失败", e);
        }
    }
    /**
     * 列出分片上传 - 获取已上传的分片信息
     * @param bucketName 存储桶名称
     * @param region 区域 (null 表示默认区域)
     * @param objectName 对象名称 (文件路径)
     * @param maxParts 最大返回分片数量 (null 表示默认值)
     * @param partNumberMarker 分片编号标记 (null 表示从第一个分片开始)
     * @param uploadId 上传ID (由initMultiPartUpload返回)
     * @param extraHeaders 额外的请求头
     * @param extraQueryParams 额外的查询参数
     * @return ListPartsResponse 包含的重要信息是：List<Part> 分片信息列表 可以通过part.partNumber()获取分片编号，part.size()获取分片大小，part.etag()获取分片的ETag
     * 可以通过listPartsResponse.parts()获取分片信息列表
     */
    public ListPartsResponse listMultipart(String bucketName, String region, String objectName, Integer maxParts, Integer partNumberMarker, String uploadId, Multimap<String, String> extraHeaders, Multimap<String, String> extraQueryParams)  {
        try {
            return this.listParts(bucketName, region, objectName, maxParts, partNumberMarker, uploadId, extraHeaders, extraQueryParams);
        } catch (IOException | InvalidKeyException | NoSuchAlgorithmException | InsufficientDataException |
                 ServerException | InternalException | XmlParserException | InvalidResponseException |
                 ErrorResponseException e) {
            throw new RuntimeException("列出分片上传失败", e);
        }
    }



    /**
     * 简化版初始化分片上传
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @return 上传ID
     */
    public String initMultiPartUpload(String bucketName, String objectName) {
        return initMultiPartUpload(bucketName, null, objectName, null, null);
    }

    /**
     * 简化版合并分片上传
     * @param bucketName 存储桶名称
     * @param objectName 对象名称
     * @param uploadId 上传ID
     * @param parts 分片数组
     * @return 合并结果
     */
    public ObjectWriteResponse mergeMultipartUpload(String bucketName, String objectName, 
                                                  String uploadId, Part[] parts) {
        return mergeMultipartUpload(bucketName, null, objectName, uploadId, parts, null, null);
    }

    public boolean cancelMultiPartUpload(String bucketName, String objectName, String uploadId) {
        try {
            this.abortMultipartUpload(bucketName, null, objectName, uploadId, null, null);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}