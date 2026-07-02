package com.health.user.feign;

import com.health.common.dto.Result;
import com.health.common.entity.HealthRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 远程调用健康档案服务
 */
@FeignClient(name = "health-record", path = "/record")
public interface RecordFeignClient {

    @GetMapping("/patient/{patientId}")
    Result<List<HealthRecord>> getRecordsByPatientId(@PathVariable("patientId") Long patientId);
}
