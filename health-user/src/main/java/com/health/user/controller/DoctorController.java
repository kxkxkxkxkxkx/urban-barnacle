package com.health.user.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.Doctor;
import com.health.user.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "医生管理", description = "医生信息CRUD接口")
@RestController
@RequestMapping("/user/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @Operation(summary = "分页查询医生列表")
    @GetMapping
    public Result<PageResult<Doctor>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        return Result.ok(doctorService.page(current, size, name));
    }

    @Operation(summary = "根据ID查询医生详情")
    @GetMapping("/{id}")
    public Result<Doctor> detail(@PathVariable Long id) {
        Doctor doctor = doctorService.getById(id);
        if (doctor == null) return Result.fail("医生不存在");
        return Result.ok(doctor);
    }

    @Operation(summary = "新增医生")
    @PostMapping
    public Result<Doctor> add(@RequestBody Doctor doctor) {
        return Result.ok(doctorService.add(doctor));
    }

    @Operation(summary = "更新医生信息")
    @PutMapping("/{id}")
    public Result<Doctor> update(@PathVariable Long id, @RequestBody Doctor doctor) {
        doctor.setId(id);
        return Result.ok(doctorService.update(doctor));
    }

    @Operation(summary = "删除医生")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "根据科室查询医生")
    @GetMapping("/department/{deptId}")
    public Result<List<Doctor>> listByDepartment(@PathVariable Long deptId) {
        return Result.ok(doctorService.listByDepartment(deptId));
    }
}
