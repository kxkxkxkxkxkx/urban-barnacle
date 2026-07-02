package com.health.medicine.controller;

import com.health.common.dto.Result;
import com.health.common.entity.Prescription;
import com.health.medicine.service.PrescriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "处方管理", description = "处方CRUD接口")
@RestController
@RequestMapping("/prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @Operation(summary = "新增处方")
    @PostMapping
    public Result<Prescription> add(@RequestBody Prescription prescription) {
        return Result.ok(prescriptionService.add(prescription));
    }

    @Operation(summary = "根据ID查询处方")
    @GetMapping("/{id}")
    public Result<Prescription> detail(@PathVariable Long id) {
        return Result.ok(prescriptionService.getById(id));
    }

    @Operation(summary = "更新处方")
    @PutMapping("/{id}")
    public Result<Prescription> update(@PathVariable Long id, @RequestBody Prescription prescription) {
        prescription.setId(id);
        return Result.ok(prescriptionService.update(prescription));
    }

    @Operation(summary = "删除处方")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        prescriptionService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "根据患者查询处方")
    @GetMapping("/patient/{patientId}")
    public Result<List<Prescription>> listByPatient(@PathVariable Long patientId) {
        return Result.ok(prescriptionService.listByPatientId(patientId));
    }
}
