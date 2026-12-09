package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 查询全部商品（管理端）
     * 包含已上架和已下架商品
     */
    @GetMapping
    public Result findAll() {
        return Result.success(productService.findAll());
    }

    /**
     * 查询所有上架商品（用户端）
     */
    @GetMapping("/user")
    public Result findAvailableProducts() {
        return Result.success(productService.findAvailableProducts());
    }

    /**
     * 根据ID查询商品详情（用户端）
     * 已下架商品不允许访问
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {

        Product product = productService.findById(id);

        if (product == null) {
            return Result.fail("商品不存在");
        }

        if (product.getStatus() == null || product.getStatus() != 1) {
            return Result.fail("商品已下架");
        }

        return Result.success(product);
    }

    /**
     * 根据ID查询商品（管理端）
     * 包含已下架商品
     */
    @GetMapping("/admin/{id}")
    public Result findByIdForAdmin(@PathVariable Long id) {

        Product product = productService.findById(id);

        if (product == null) {
            return Result.fail("商品不存在");
        }

        return Result.success(product);
    }

    /**
     * 新增商品
     */
    @PostMapping
    public Result insert(@RequestBody Product product) {

        if (product.getName() == null
                || product.getName().trim().isEmpty()) {
            return Result.fail("商品名称不能为空");
        }

        if (product.getOriginalPrice() == null
                || product.getOriginalPrice().doubleValue() <= 0) {
            return Result.fail("商品价格必须大于0");
        }

        if (product.getTotalStock() == null
                || product.getTotalStock() < 0) {
            return Result.fail("商品库存不能小于0");
        }

        // 新商品初始可用库存等于总库存
        product.setAvailableStock(product.getTotalStock());

        // 默认上架
        if (product.getStatus() == null) {
            product.setStatus(1);
        }

        if (product.getStatus() != 0 && product.getStatus() != 1) {
            return Result.fail("商品状态参数错误");
        }

        int result = productService.insert(product);

        if (result > 0) {
            return Result.success("商品创建成功");
        }

        return Result.fail("商品创建失败");
    }

    /**
     * 修改商品基本信息
     * 不修改库存
     */
    @PutMapping("/{id}")
    public Result update(
            @PathVariable Long id,
            @RequestBody Product product
    ) {

        Product existingProduct = productService.findById(id);

        if (existingProduct == null) {
            return Result.fail("商品不存在");
        }

        if (product.getName() == null
                || product.getName().trim().isEmpty()) {
            return Result.fail("商品名称不能为空");
        }

        if (product.getOriginalPrice() == null
                || product.getOriginalPrice().doubleValue() <= 0) {
            return Result.fail("商品价格必须大于0");
        }

        // 防止编辑接口意外改变商品状态
        // 如果前端没有提交 status，则保留原状态
        if (product.getStatus() == null) {
            product.setStatus(existingProduct.getStatus());
        }

        if (product.getStatus() != 0 && product.getStatus() != 1) {
            return Result.fail("商品状态参数错误");
        }

        product.setId(id);

        int result = productService.update(product);

        if (result > 0) {
            return Result.success("商品修改成功");
        }

        return Result.fail("商品修改失败");
    }

    /**
     * 修改商品上架/下架状态
     *
     * status = 1：上架
     * status = 0：下架
     *
     * 只修改 status，不修改库存
     */
    @PutMapping("/{id}/status")
    public Result updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> params
    ) {

        Product product = productService.findById(id);

        if (product == null) {
            return Result.fail("商品不存在");
        }

        if (params == null) {
            return Result.fail("商品状态参数不能为空");
        }

        Integer status = params.get("status");

        if (status == null || (status != 0 && status != 1)) {
            return Result.fail("商品状态参数错误");
        }

        int result = productService.updateStatus(id, status);

        if (result > 0) {
            return Result.success(
                    status == 1 ? "商品上架成功" : "商品下架成功"
            );
        }

        return Result.fail("商品状态修改失败");
    }

    /**
     * 逻辑下架商品
     * 不执行物理删除
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {

        Product product = productService.findById(id);

        if (product == null) {
            return Result.fail("商品不存在");
        }

        int result = productService.updateStatus(id, 0);

        if (result > 0) {
            return Result.success("商品下架成功");
        }

        return Result.fail("商品下架失败");
    }
}