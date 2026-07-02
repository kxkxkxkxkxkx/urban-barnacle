package com.health.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.Doctor;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;
import com.health.user.mapper.DoctorMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DoctorService {

    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final DoctorMapper doctorMapper;
    private final RedisUtil redisUtil;

    public DoctorService(DoctorMapper doctorMapper, RedisUtil redisUtil) {
        this.doctorMapper = doctorMapper;
        this.redisUtil = redisUtil;
    }

    public PageResult<Doctor> page(Integer current, Integer size, String name) {
        String cacheKey = RedisConstant.DOCTOR_PREFIX + "page:" + current + ":" + size + ":" + (name != null ? name : "");
        @SuppressWarnings("unchecked")
        PageResult<Doctor> cached = redisUtil.get(cacheKey, PageResult.class);
        if (cached != null) return cached;

        Page<Doctor> page = new Page<>(current, size);
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Doctor::getName, name);
        }
        wrapper.orderByDesc(Doctor::getCreateTime);
        Page<Doctor> result = doctorMapper.selectPage(page, wrapper);

        PageResult<Doctor> pageResult = PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
        redisUtil.set(cacheKey, pageResult, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return pageResult;
    }

    public Doctor getById(Long id) {
        String cacheKey = RedisConstant.DOCTOR_PREFIX + id;
        Doctor cached = redisUtil.get(cacheKey, Doctor.class);
        if (cached != null) return cached;

        Doctor doctor = doctorMapper.selectById(id);
        if (doctor != null) {
            redisUtil.set(cacheKey, doctor, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return doctor;
    }

    public Doctor add(Doctor doctor) {
        doctorMapper.insert(doctor);
        return doctor;
    }

    public Doctor update(Doctor doctor) {
        if (doctorMapper.selectById(doctor.getId()) == null) {
            throw new BusinessException("医生不存在");
        }
        doctorMapper.updateById(doctor);
        redisUtil.delete(RedisConstant.DOCTOR_PREFIX + doctor.getId());
        return doctor;
    }

    public void delete(Long id) {
        doctorMapper.deleteById(id);
        redisUtil.delete(RedisConstant.DOCTOR_PREFIX + id);
    }

    public List<Doctor> listByDepartment(Long departmentId) {
        return doctorMapper.selectList(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getDepartmentId, departmentId));
    }
}
