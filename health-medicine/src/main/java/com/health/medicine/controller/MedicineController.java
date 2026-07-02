package com.health.medicine.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.Medicine;
import com.health.medicine.service.MedicineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "药品管理", description = "药品信息CRUD接口")
@RestController
@RequestMapping("/medicine")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @Operation(summary = "分页查询药品列表")
    @GetMapping
    public Result<PageResult<Medicine>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        return Result.ok(medicineService.page(current, size, name, category));
    }

    @Operation(summary = "根据ID查询药品")
    @GetMapping("/{id}")
    public Result<Medicine> detail(@PathVariable Long id) {
        return Result.ok(medicineService.getById(id));
    }

    @Operation(summary = "新增药品")
    @PostMapping
    public Result<Medicine> add(@RequestBody Medicine medicine) {
        return Result.ok(medicineService.add(medicine));
    }

    @Operation(summary = "更新药品信息")
    @PutMapping("/{id}")
    public Result<Medicine> update(@PathVariable Long id, @RequestBody Medicine medicine) {
        medicine.setId(id);
        return Result.ok(medicineService.update(medicine));
    }

    @Operation(summary = "删除药品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        medicineService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "根据分类查询药品")
    @GetMapping("/category/{catId}")
    public Result<List<Medicine>> listByCategory(@PathVariable String catId) {
        return Result.ok(medicineService.listByCategory(catId));
    }
}
