package com.petlife.base.common.domain;

import com.petlife.base.common.code.ErrorCode;
import com.petlife.base.common.code.SystemErrorCode;
import com.petlife.base.common.code.UserErrorCode;
import lombok.Data;

/*
* 控制器返回实体类
* */
@Data
public class ResponseDTO<T> {

    public static final int OK_CODE = 0;

    public static final String OK_MSG = "操作成功";

    private Integer code;

    private String level;


    private String msg;

    private Boolean ok;

    private T data;


    public ResponseDTO(Integer code, String level, boolean ok, String msg, T data) {
        this.code = code;
        this.level = level;
        this.ok = ok;
        this.msg = msg;
        this.data = data;
    }

    public ResponseDTO(Integer code, String level, boolean ok, String msg) {
        this.code = code;
        this.level = level;
        this.ok = ok;
        this.msg = msg;
    }

    public ResponseDTO(ErrorCode errorCode, boolean ok, String msg, T data) {
        this.code = errorCode.getCode();
        this.level = errorCode.getLevel();
        this.msg = msg;
        this.data = data;
        this.ok = ok;
    }

    public static <T> ResponseDTO<T> ok() {
        return new ResponseDTO<>(OK_CODE, null, true, OK_MSG, null);
    }

    public static <T> ResponseDTO<T> ok(T data) {
        return new ResponseDTO<>(OK_CODE, null, true, OK_MSG, data);
    }

    public static <T> ResponseDTO<T> ok(String msg, T data) {
        return new ResponseDTO<>(OK_CODE, null, true, msg, data);
    }

    public static <T> ResponseDTO<T> okMsg(String msg) {
        return new ResponseDTO<>(OK_CODE, null, true, msg, null);
    }

    // -------------------------------------------- 最常用的 用户参数 错误码 --------------------------------------------

    public static <T> ResponseDTO<T> userErrorParam() {
        return new ResponseDTO<>(UserErrorCode.PARAM_ERROR, false, null, null);
    }

    public static <T> ResponseDTO<T> fail(Integer code,String msg){
        return new ResponseDTO<>(code, null, false, msg, null);
    }

    public static <T> ResponseDTO<T> fail() {
        return new ResponseDTO<>(SystemErrorCode.SYSTEM_ERROR, false, null, null);
    }

    public static <T> ResponseDTO<T> fail(String msg) {
        return new ResponseDTO<>(SystemErrorCode.SYSTEM_ERROR, false, msg, null);
    }

    public static <T> ResponseDTO<T> userErrorParam(String msg) {
        return new ResponseDTO<>(UserErrorCode.PARAM_ERROR, false, msg, null);
    }

    // -------------------------------------------- 错误码 --------------------------------------------

    public static <T> ResponseDTO<T> error(ErrorCode errorCode) {
        return new ResponseDTO<>(errorCode, false, null, null);
    }

    public static <T> ResponseDTO<T> error(ErrorCode errorCode, boolean ok) {
        return new ResponseDTO<>(errorCode, ok, null, null);
    }

    public static <T> ResponseDTO<T> error(ResponseDTO<?> responseDTO) {
        return new ResponseDTO<>(responseDTO.getCode(), responseDTO.getLevel(), responseDTO.getOk(), responseDTO.getMsg(), null);
    }

    public static <T> ResponseDTO<T> error(ErrorCode errorCode, String msg) {
        return new ResponseDTO<>(errorCode, false, msg, null);
    }

    public static <T> ResponseDTO<T> errorData(ErrorCode errorCode, T data) {
        return new ResponseDTO<>(errorCode, false, null, data);
    }



    // 写一个success方法，兼容ok方法
    // 写一个success方法，兼容okMsg方法
    public static <T> ResponseDTO<T> success() {
        return ok();
    }

    public ResponseDTO<T> successMsg(String msg) {
        return okMsg(msg);
    }


    public static <T> ResponseDTO<T> success(T data) {
        return ok(data);
    }

    public static <T> ResponseDTO<T> success(String msg, T data) {
        return ok(msg, data);
    }
}