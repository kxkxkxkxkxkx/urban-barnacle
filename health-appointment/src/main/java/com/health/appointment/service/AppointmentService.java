package com.health.appointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.appointment.mapper.AppointmentMapper;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.Appointment;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentMapper appointmentMapper;
    private final RedisUtil redisUtil;

    public AppointmentService(AppointmentMapper appointmentMapper, RedisUtil redisUtil) {
        this.appointmentMapper = appointmentMapper;
        this.redisUtil = redisUtil;
    }

    public PageResult<Appointment> page(Integer current, Integer size, Long patientId) {
        Page<Appointment> page = new Page<>(current, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (patientId != null) {
            wrapper.eq(Appointment::getPatientId, patientId);
        }
        wrapper.orderByDesc(Appointment::getCreateTime);
        Page<Appointment> result = appointmentMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public Appointment getById(Long id) {
        String cacheKey = RedisConstant.APPOINTMENT_PREFIX + id;
        Appointment cached = redisUtil.get(cacheKey, Appointment.class);
        if (cached != null) return cached;

        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment != null) {
            redisUtil.set(cacheKey, appointment, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return appointment;
    }

    public Appointment add(Appointment appointment) {
        appointment.setStatus(1);
        appointmentMapper.insert(appointment);
        return appointment;
    }

    public Appointment update(Appointment appointment) {
        if (appointmentMapper.selectById(appointment.getId()) == null) {
            throw new BusinessException("预约不存在");
        }
        appointmentMapper.updateById(appointment);
        redisUtil.delete(RedisConstant.APPOINTMENT_PREFIX + appointment.getId());
        return appointment;
    }

    public void delete(Long id) {
        appointmentMapper.deleteById(id);
        redisUtil.delete(RedisConstant.APPOINTMENT_PREFIX + id);
    }

    public void cancel(Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) throw new BusinessException("预约不存在");
        appointment.setStatus(0);
        appointmentMapper.updateById(appointment);
        redisUtil.delete(RedisConstant.APPOINTMENT_PREFIX + id);
    }

    public void confirm(Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) throw new BusinessException("预约不存在");
        appointment.setStatus(2);
        appointmentMapper.updateById(appointment);
        redisUtil.delete(RedisConstant.APPOINTMENT_PREFIX + id);
    }

    public List<Appointment> getByDoctorId(Long doctorId) {
        return appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctorId)
                .eq(Appointment::getAppointDate, LocalDate.now())
                .orderByAsc(Appointment::getStartTime));
    }

    public List<Appointment> getByPatientId(Long patientId) {
        return appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getPatientId, patientId)
                .orderByDesc(Appointment::getCreateTime));
    }
}
