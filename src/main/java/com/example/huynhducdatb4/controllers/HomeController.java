package com.example.huynhducdatb4.controllers;

import com.example.huynhducdatb4.services.BookService;
import com.example.huynhducdatb4.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {
    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping
    public String home(Model model) {
        // Lấy tất cả sách cho featured section
        model.addAttribute("books", bookService.getAllBooks(0, 100, "id"));
        
        // Lấy sách theo từng danh mục (5 sách/danh mục)
        model.addAttribute("booksByCategory", categoryService.getCategoriesWithBooks(5));
        
        return "home/index";
    }
}
