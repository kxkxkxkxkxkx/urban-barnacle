package com.health.appointment.controller;

import com.health.appointment.service.AppointmentService;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.Appointment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "预约管理", description = "挂号预约CRUD接口")
@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Operation(summary = "分页查询预约列表")
    @GetMapping
    public Result<PageResult<Appointment>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long patientId) {
        return Result.ok(appointmentService.page(current, size, patientId));
    }

    @Operation(summary = "根据ID查询预约")
    @GetMapping("/{id}")
    public Result<Appointment> detail(@PathVariable Long id) {
        return Result.ok(appointmentService.getById(id));
    }

    @Operation(summary = "新增预约")
    @PostMapping
    public Result<Appointment> add(@RequestBody Appointment appointment) {
        return Result.ok(appointmentService.add(appointment));
    }

    @Operation(summary = "更新预约")
    @PutMapping("/{id}")
    public Result<Appointment> update(@PathVariable Long id, @RequestBody Appointment appointment) {
        appointment.setId(id);
        return Result.ok(appointmentService.update(appointment));
    }

    @Operation(summary = "删除预约")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "取消预约")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return Result.ok();
    }

    @Operation(summary = "确认签到")
    @PutMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.ok();
    }

    @Operation(summary = "根据医生查询今日预约")
    @GetMapping("/doctor/{doctorId}")
    public Result<List<Appointment>> listByDoctor(@PathVariable Long doctorId) {
        return Result.ok(appointmentService.getByDoctorId(doctorId));
    }

    @Operation(summary = "根据患者查询预约")
    @GetMapping("/patient/{patientId}")
    public Result<List<Appointment>> listByPatient(@PathVariable Long patientId) {
        return Result.ok(appointmentService.getByPatientId(patientId));
    }

    @Operation(summary = "获取排班信息")
    @GetMapping("/schedule")
    public Result<String> schedule(@RequestParam Long doctorId, @RequestParam String date) {
        return Result.ok("排班信息查询成功");
    }
}
