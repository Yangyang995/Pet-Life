package com.petlife.life.front.module.user.domain.vo;

import com.petlife.life.front.module.user.enums.UserRoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * UserInfo
 * </p>
 *
 * @author han
 * @Date 2025/12/19 20:12
 */
@Data
@Accessors(chain = true)
public class UserInfo {

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "用户身份")
    private UserRoleEnum userRole;
}
