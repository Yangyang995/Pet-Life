package com.petlife.life.front.module.pet.domain.vo;

import com.petlife.life.front.module.pet.domain.entity.Deworming;
import com.petlife.life.front.module.pet.domain.entity.Medical;
import com.petlife.life.front.module.pet.domain.entity.Vaccine;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class PetHealthRecordVO {
    @Schema(description = "疫苗接种记录")
    private  List<Vaccine> vaccineList;
    @Schema(description = "驱虫疫苗记录")
    private  List<Deworming> dewormingList;
    @Schema(description = "医疗记录")
    private  List<Medical> medicalList;
}