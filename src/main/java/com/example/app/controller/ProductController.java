package com.example.app.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.app.model.Product;
import com.example.app.repository.ProductRepository;

@Controller
@RequestMapping(path="/app/v1/product/management")
public class ProductController  {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping(path = "/")
    public String findAll(@RequestParam(name = "keyword", required = false) String keyword, Model model){
        List<Product> products;
        if(keyword != null && !keyword.trim().isEmpty()){
            products = this.productRepository.findByNameContainingIgnoreCase(keyword.trim());
            model.addAttribute("keyword", keyword);
        } else {
            products = this.productRepository.findAll();
        }
        model.addAttribute("products", products);
        return "vue";
    }

    @GetMapping(path = "/{id}")
    public String findById(@PathVariable Long id, Model model){
        Optional<Product> opt = this.productRepository.findById(id);
        if(opt.isPresent()){
            model.addAttribute("productFound", true);
            model.addAttribute("product", opt.get());
        } else {
            model.addAttribute("productFound", false);
        }
        return "vue";
    }

    @PostMapping(path = "/")
    public String save(@ModelAttribute Product product){
        this.productRepository.save(product);
        return "redirect:/app/v1/product/management/";
    }

    @PostMapping(path = "/update/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Product product){
        product.setId(id);
        this.productRepository.save(product);
        return "redirect:/app/v1/product/management/" + id;
    }

    @PostMapping(path = "/delete/{id}")
    public String delete(@PathVariable Long id){
        this.productRepository.deleteById(id);
        return "redirect:/app/v1/product/management/";
    }
}
