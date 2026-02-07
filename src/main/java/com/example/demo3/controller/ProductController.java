package com.example.demo3.controller;

import com.example.demo3.model.Product;
import com.example.demo3.model.Category;
import com.example.demo3.service.CategoryService;
import com.example.demo3.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    // Hiển thị danh sách sản phẩm
    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products"; // Trả về file templates/product/products.html
    }

    // 

    // Form thêm mới
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    // Xử lý thêm mới
    @PostMapping("/create")
    public String create(@Valid Product newProduct, 
                         BindingResult result,
                         @RequestParam("imageProduct") MultipartFile imageProduct, 
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create"; // Nếu lỗi thì ở lại trang create
        }

        if (newProduct.getCategory() != null) {
            Category fullCategory = categoryService.get(newProduct.getCategory().getId());
            newProduct.setCategory(fullCategory);
        }
        
        productService.updateImage(newProduct, imageProduct);
        productService.add(newProduct);
        return "redirect:/products";
    }
    
    // Form sửa (Edit)
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Product product = productService.get(id);
        if(product == null) {
            return "redirect:/products";
        }

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }
    
    // Xử lý sửa (Update)
    @PostMapping("/edit")
    public String edit(@Valid Product editProduct, 
                       BindingResult result,
                       @RequestParam("imageProduct") MultipartFile imageProduct,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        
        if (editProduct.getCategory() != null) {
            Category fullCategory = categoryService.get(editProduct.getCategory().getId());
            editProduct.setCategory(fullCategory);
        }

        productService.updateImage(editProduct, imageProduct);
        productService.update(editProduct);
        return "redirect:/products";
    }

    // Xóa sản phẩm
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        productService.delete(id);
        return "redirect:/products";
    }
}