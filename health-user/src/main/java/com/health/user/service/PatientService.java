package com.health.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.Patient;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;
import com.health.user.mapper.PatientMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientMapper patientMapper;
    private final RedisUtil redisUtil;

    public PatientService(PatientMapper patientMapper, RedisUtil redisUtil) {
        this.patientMapper = patientMapper;
        this.redisUtil = redisUtil;
    }

    public PageResult<Patient> page(Integer current, Integer size, String name) {
        String cacheKey = RedisConstant.PATIENT_PREFIX + "page:" + current + ":" + size + ":" + (name != null ? name : "");
        @SuppressWarnings("unchecked")
        PageResult<Patient> cached = redisUtil.get(cacheKey, PageResult.class);
        if (cached != null) return cached;

        Page<Patient> page = new Page<>(current, size);
        LambdaQueryWrapper<Patient> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Patient::getName, name);
        }
        wrapper.orderByDesc(Patient::getCreateTime);
        Page<Patient> result = patientMapper.selectPage(page, wrapper);

        PageResult<Patient> pageResult = PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
        redisUtil.set(cacheKey, pageResult, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return pageResult;
    }

    public Patient getById(Long id) {
        String cacheKey = RedisConstant.PATIENT_PREFIX + id;
        Patient cached = redisUtil.get(cacheKey, Patient.class);
        if (cached != null) return cached;

        Patient patient = patientMapper.selectById(id);
        if (patient != null) {
            redisUtil.set(cacheKey, patient, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return patient;
    }

    public Patient add(Patient patient) {
        patientMapper.insert(patient);
        return patient;
    }

    public Patient update(Patient patient) {
        if (patientMapper.selectById(patient.getId()) == null) {
            throw new BusinessException("患者不存在");
        }
        patientMapper.updateById(patient);
        redisUtil.delete(RedisConstant.PATIENT_PREFIX + patient.getId());
        return patient;
    }

    public void delete(Long id) {
        patientMapper.deleteById(id);
        redisUtil.delete(RedisConstant.PATIENT_PREFIX + id);
    }

    public List<Patient> listAll() {
        return patientMapper.selectList(null);
    }
}
