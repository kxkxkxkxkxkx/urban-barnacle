package com.health.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.common.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}
