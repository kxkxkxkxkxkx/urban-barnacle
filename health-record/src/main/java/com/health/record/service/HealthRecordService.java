package com.health.record.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.constant.RedisConstant;
import com.health.common.dto.PageResult;
import com.health.common.entity.HealthRecord;
import com.health.common.exception.BusinessException;
import com.health.common.utils.RedisUtil;
import com.health.record.mapper.HealthRecordMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class HealthRecordService {

    private static final Logger log = LoggerFactory.getLogger(HealthRecordService.class);

    private final HealthRecordMapper recordMapper;
    private final RedisUtil redisUtil;

    public HealthRecordService(HealthRecordMapper recordMapper, RedisUtil redisUtil) {
        this.recordMapper = recordMapper;
        this.redisUtil = redisUtil;
    }

    public PageResult<HealthRecord> page(Integer current, Integer size, Long patientId) {
        Page<HealthRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<HealthRecord> wrapper = new LambdaQueryWrapper<>();
        if (patientId != null) {
            wrapper.eq(HealthRecord::getPatientId, patientId);
        }
        wrapper.orderByDesc(HealthRecord::getVisitDate);
        Page<HealthRecord> result = recordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public HealthRecord getById(Long id) {
        String cacheKey = RedisConstant.RECORD_PREFIX + id;
        HealthRecord cached = redisUtil.get(cacheKey, HealthRecord.class);
        if (cached != null) return cached;

        HealthRecord record = recordMapper.selectById(id);
        if (record != null) {
            redisUtil.set(cacheKey, record, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return record;
    }

    public HealthRecord add(HealthRecord record) {
        record.setVisitDate(LocalDate.now());
        recordMapper.insert(record);
        return record;
    }

    public HealthRecord update(HealthRecord record) {
        if (recordMapper.selectById(record.getId()) == null) {
            throw new BusinessException("健康档案不存在");
        }
        recordMapper.updateById(record);
        redisUtil.delete(RedisConstant.RECORD_PREFIX + record.getId());
        return record;
    }

    public void delete(Long id) {
        recordMapper.deleteById(id);
        redisUtil.delete(RedisConstant.RECORD_PREFIX + id);
    }

    public List<HealthRecord> getByPatientId(Long patientId) {
        String cacheKey = RedisConstant.RECORD_PREFIX + "patient:" + patientId;
        @SuppressWarnings("unchecked")
        List<HealthRecord> cached = redisUtil.get(cacheKey, List.class);
        if (cached != null) return cached;

        List<HealthRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<HealthRecord>()
                        .eq(HealthRecord::getPatientId, patientId)
                        .orderByDesc(HealthRecord::getVisitDate));
        if (!records.isEmpty()) {
            redisUtil.set(cacheKey, records, RedisConstant.DEFAULT_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        return records;
    }

    public Map<String, Object> statistics() {
        String cacheKey = RedisConstant.RECORD_PREFIX + "statistics";
        @SuppressWarnings("unchecked")
        Map<String, Object> cached = redisUtil.get(cacheKey, Map.class);
        if (cached != null) return cached;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", recordMapper.selectCount(null));
        stats.put("todayRecords", recordMapper.selectCount(
                new LambdaQueryWrapper<HealthRecord>().eq(HealthRecord::getVisitDate, LocalDate.now())));
        redisUtil.set(cacheKey, stats, 5, TimeUnit.MINUTES);
        return stats;
    }
}
