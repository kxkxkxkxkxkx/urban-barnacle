package com.health.medicine.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.health.common.entity.Prescription;
import com.health.common.exception.BusinessException;
import com.health.medicine.mapper.PrescriptionMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionService {

    private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);

    private final PrescriptionMapper prescriptionMapper;

    public PrescriptionService(PrescriptionMapper prescriptionMapper) {
        this.prescriptionMapper = prescriptionMapper;
    }

    public List<Prescription> listByPatientId(Long patientId) {
        return prescriptionMapper.selectList(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getPatientId, patientId)
                .orderByDesc(Prescription::getCreateTime));
    }

    public Prescription getById(Long id) {
        return prescriptionMapper.selectById(id);
    }

    public Prescription add(Prescription prescription) {
        prescription.setStatus(1);
        prescriptionMapper.insert(prescription);
        return prescription;
    }

    public Prescription update(Prescription prescription) {
        if (prescriptionMapper.selectById(prescription.getId()) == null) {
            throw new BusinessException("处方不存在");
        }
        prescriptionMapper.updateById(prescription);
        return prescription;
    }

    public void delete(Long id) {
        prescriptionMapper.deleteById(id);
    }
}
