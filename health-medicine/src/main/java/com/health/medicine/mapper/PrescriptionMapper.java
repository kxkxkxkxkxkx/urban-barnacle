package com.health.medicine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.common.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {
}
