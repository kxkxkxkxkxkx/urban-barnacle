package com.health.user.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.Patient;
import com.health.user.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "患者管理", description = "患者信息CRUD接口")
@RestController
@RequestMapping("/user/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @Operation(summary = "分页查询患者列表")
    @GetMapping
    public Result<PageResult<Patient>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        return Result.ok(patientService.page(current, size, name));
    }

    @Operation(summary = "查询全部患者")
    @GetMapping("/all")
    public Result<List<Patient>> all() {
        return Result.ok(patientService.listAll());
    }

    @Operation(summary = "根据ID查询患者详情")
    @GetMapping("/{id}")
    public Result<Patient> detail(@PathVariable Long id) {
        Patient patient = patientService.getById(id);
        if (patient == null) return Result.fail("患者不存在");
        return Result.ok(patient);
    }

    @Operation(summary = "新增患者")
    @PostMapping
    public Result<Patient> add(@RequestBody Patient patient) {
        return Result.ok(patientService.add(patient));
    }

    @Operation(summary = "更新患者信息")
    @PutMapping("/{id}")
    public Result<Patient> update(@PathVariable Long id, @RequestBody Patient patient) {
        patient.setId(id);
        return Result.ok(patientService.update(patient));
    }

    @Operation(summary = "删除患者")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        patientService.delete(id);
        return Result.ok();
    }
}
