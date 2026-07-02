package com.health.medicine.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.Medicine;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;
import com.health.medicine.mapper.MedicineMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class MedicineService {

    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineMapper medicineMapper;
    private final RedisUtil redisUtil;

    public MedicineService(MedicineMapper medicineMapper, RedisUtil redisUtil) {
        this.medicineMapper = medicineMapper;
        this.redisUtil = redisUtil;
    }

    public PageResult<Medicine> page(Integer current, Integer size, String name, String category) {
        String cacheKey = RedisConstant.MEDICINE_PREFIX + "page:" + current + ":" + size;
        @SuppressWarnings("unchecked")
        PageResult<Medicine> cached = redisUtil.get(cacheKey, PageResult.class);
        if (cached != null && name == null && category == null) return cached;

        Page<Medicine> page = new Page<>(current, size);
        LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
        if (name != null) wrapper.like(Medicine::getName, name);
        if (category != null) wrapper.eq(Medicine::getCategory, category);
        wrapper.orderByDesc(Medicine::getCreateTime);
        Page<Medicine> result = medicineMapper.selectPage(page, wrapper);

        PageResult<Medicine> pr = PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
        if (name == null && category == null) {
            redisUtil.set(cacheKey, pr, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return pr;
    }

    public Medicine getById(Long id) {
        String cacheKey = RedisConstant.MEDICINE_PREFIX + id;
        Medicine cached = redisUtil.get(cacheKey, Medicine.class);
        if (cached != null) return cached;

        Medicine medicine = medicineMapper.selectById(id);
        if (medicine != null) {
            redisUtil.set(cacheKey, medicine, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return medicine;
    }

    public Medicine add(Medicine medicine) {
        medicineMapper.insert(medicine);
        return medicine;
    }

    public Medicine update(Medicine medicine) {
        if (medicineMapper.selectById(medicine.getId()) == null) {
            throw new BusinessException("药品不存在");
        }
        medicineMapper.updateById(medicine);
        redisUtil.delete(RedisConstant.MEDICINE_PREFIX + medicine.getId());
        return medicine;
    }

    public void delete(Long id) {
        medicineMapper.deleteById(id);
        redisUtil.delete(RedisConstant.MEDICINE_PREFIX + id);
    }

    public List<Medicine> listByCategory(String category) {
        return medicineMapper.selectList(new LambdaQueryWrapper<Medicine>()
                .eq(Medicine::getCategory, category));
    }
}
