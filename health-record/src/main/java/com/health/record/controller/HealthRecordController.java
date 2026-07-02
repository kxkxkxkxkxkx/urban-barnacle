package com.health.record.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.HealthRecord;
import com.health.record.service.HealthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "健康档案管理", description = "电子健康档案CRUD接口")
@RestController
@RequestMapping("/record")
public class HealthRecordController {

    private final HealthRecordService recordService;

    public HealthRecordController(HealthRecordService recordService) {
        this.recordService = recordService;
    }

    @Operation(summary = "分页查询健康档案")
    @GetMapping
    public Result<PageResult<HealthRecord>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId) {
        return Result.ok(recordService.page(current, size, patientId));
    }

    @Operation(summary = "根据ID查询健康档案详情")
    @GetMapping("/{id}")
    public Result<HealthRecord> detail(@PathVariable Long id) {
        HealthRecord record = recordService.getById(id);
        if (record == null) return Result.fail("档案不存在");
        return Result.ok(record);
    }

    @Operation(summary = "新增健康档案")
    @PostMapping
    public Result<HealthRecord> add(@RequestBody HealthRecord record) {
        return Result.ok(recordService.add(record));
    }

    @Operation(summary = "更新健康档案")
    @PutMapping("/{id}")
    public Result<HealthRecord> update(@PathVariable Long id, @RequestBody HealthRecord record) {
        record.setId(id);
        return Result.ok(recordService.update(record));
    }

    @Operation(summary = "删除健康档案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "根据患者ID查询档案")
    @GetMapping("/patient/{patientId}")
    public Result<List<HealthRecord>> listByPatient(@PathVariable Long patientId) {
        return Result.ok(recordService.getByPatientId(patientId));
    }

    @Operation(summary = "健康档案统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.ok(recordService.statistics());
    }

    @Operation(summary = "新增体检记录")
    @PostMapping("/checkup")
    public Result<HealthRecord> addCheckup(@RequestBody HealthRecord record) {
        return Result.ok(recordService.add(record));
    }

    @Operation(summary = "更新体检记录")
    @PutMapping("/checkup/{id}")
    public Result<HealthRecord> updateCheckup(@PathVariable Long id, @RequestBody HealthRecord record) {
        record.setId(id);
        return Result.ok(recordService.update(record));
    }

    @Operation(summary = "删除体检记录")
    @DeleteMapping("/checkup/{id}")
    public Result<Void> deleteCheckup(@PathVariable Long id) {
        recordService.delete(id);
        return Result.ok();
    }
}
