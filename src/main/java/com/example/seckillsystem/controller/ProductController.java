package com.example.seckillsystem.controller;

import com.example.seckillsystem.common.Result;
import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result findAll() {
        return Result.success(productService.findAll());
    }

    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        Product product = productService.findById(id);

        if (product == null) {
            return Result.fail("商品不存在");
        }

        return Result.success(product);
    }

    @PostMapping
    public Result insert(@RequestBody Product product) {
        int rows = productService.insert(product);

        if (rows > 0) {
            return Result.success("商品新增成功");
        }

        return Result.fail("商品新增失败");
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id,
            @RequestBody Product product) {
        product.setId(id);
        int rows = productService.update(product);

        if (rows > 0) {
            return Result.success("商品修改成功");
        }

        return Result.fail("商品修改失败");
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        int rows = productService.deleteById(id);

        if (rows > 0) {
            return Result.success("商品删除成功");
        }

        return Result.fail("商品删除失败");
    }
}
