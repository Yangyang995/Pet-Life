package com.petlife.life.front.module.foster.domain.vo;

import com.petlife.life.front.module.foster.enums.ProviderStatusEnum;
import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 寄养方后台VO
 */
@Data
@Schema(description = "寄养方后台VO")
public class ProviderAdminVO {
    @Schema(description = "寄养方ID")
    private Long id;
    @Schema(description = "联系人")
    private String contactName;
    @Schema(description = "联系电话")
    private String contactPhone;
    @Schema(description = "类型")
    private ProviderTypeEnum providerType;
    @Schema(description = "可寄养宠物类型")
    private List<PetTypeEnum>  petTypes;
    @Schema(description = "机构名称")
    private String name;
    @Schema(description = "申请时间")
    private String createTime;
    @Schema(description = "审核状态")
    private ProviderStatusEnum status;
}
