package com.example.huynhducdatb4.controllers;

import com.example.huynhducdatb4.daos.Item;
import com.example.huynhducdatb4.entities.Book;
import com.example.huynhducdatb4.services.BookService;
import com.example.huynhducdatb4.services.CartService;
import com.example.huynhducdatb4.services.CategoryService;
import com.example.huynhducdatb4.services.FileUploadService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final FileUploadService fileUploadService;

    @GetMapping
    public String showAllBooks(
            @NotNull Model model,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        
        // Lấy tất cả danh mục
        var categories = categoryService.getAllCategories();
        
        // Lấy sách theo từng danh mục
        var booksByCategory = new java.util.LinkedHashMap<String, java.util.List<Book>>();
        for (var category : categories) {
            var books = bookService.getBooksByCategory(category);
            if (!books.isEmpty()) {
                booksByCategory.put(category.getName(), books);
            }
        }
        
        model.addAttribute("books", bookService.getAllBooks(pageNo, pageSize, sortBy));
        model.addAttribute("categories", categories);
        model.addAttribute("booksByCategory", booksByCategory);
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", Math.max(0, bookService.getAllBooks(pageNo, pageSize, sortBy).size() / pageSize));
        return "book/list";
    }

    @GetMapping("/add")
    public String addBookForm(@NotNull Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(
            @Valid @ModelAttribute("book") Book book,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @NotNull BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }
        
        // Handle image upload
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = fileUploadService.uploadFile(imageFile);
            if (imageUrl != null) {
                book.setImageUrl(imageUrl);
            }
        }
        
        bookService.addBook(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(@NotNull Model model, @PathVariable long id) {
        var book = bookService.getBookById(id);
        model.addAttribute("book", book.orElseThrow(() -> new IllegalArgumentException("Book not found")));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    @PostMapping("/edit")
    public String editBook(
            @Valid @ModelAttribute("book") Book book,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @NotNull BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }
        
        // Handle image upload
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = fileUploadService.uploadFile(imageFile);
            if (imageUrl != null) {
                // Delete old image if exists
                if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
                    fileUploadService.deleteFile(book.getImageUrl());
                }
                book.setImageUrl(imageUrl);
            }
        }
        
        bookService.updateBook(book);
        return "redirect:/books";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable long id) {
        bookService.getBookById(id)
                .ifPresentOrElse(
                        book -> {
                            // Delete associated image if exists
                            if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
                                fileUploadService.deleteFile(book.getImageUrl());
                            }
                            bookService.deleteBookById(id);
                        },
                        () -> { throw new IllegalArgumentException("Book not found"); });
        return "redirect:/books";
    }

    @GetMapping("/search")
    public String searchBook(
            @NotNull Model model,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy) {
        var searchResults = bookService.searchBook(keyword);
        
        // Lấy tất cả danh mục
        var categories = categoryService.getAllCategories();
        
        // Nhóm kết quả tìm kiếm theo danh mục
        var booksByCategory = new java.util.LinkedHashMap<String, java.util.List<Book>>();
        for (var category : categories) {
            var filtered = new java.util.ArrayList<Book>();
            for (var b : searchResults) {
                if (b.getCategory() != null && b.getCategory().getId().equals(category.getId())) {
                    filtered.add(b);
                }
            }
            if (!filtered.isEmpty()) {
                booksByCategory.put(category.getName(), filtered);
            }
        }
        
        // Nếu không có danh mục khớp nhưng vẫn có kết quả tìm kiếm,
        // đặt chúng vào một nhóm tạm để template hiển thị.
        if (booksByCategory.isEmpty() && searchResults != null && !searchResults.isEmpty()) {
            booksByCategory.put("Kết quả tìm kiếm", new java.util.ArrayList<>(searchResults));
        }
        
        model.addAttribute("books", searchResults);
        model.addAttribute("categories", categories);
        model.addAttribute("booksByCategory", booksByCategory);
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", searchResults.isEmpty() ? 0 : searchResults.size() / pageSize);
        return "book/list";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(HttpSession session,
                            @RequestParam long id,
                            @RequestParam String name,
                            @RequestParam double price,
                            @RequestParam(defaultValue = "1") int quantity) {
        var cart = cartService.getCart(session);
        cart.addItems(new Item(id, name, price, quantity));
        cartService.updateCart(session, cart);
        return "redirect:/books";
    }

    // Quick JSON endpoint for debugging / verification
    @GetMapping("/api")
    @ResponseBody
    public java.util.List<Book> apiBooks(@RequestParam(defaultValue = "0") Integer pageNo,
                                        @RequestParam(defaultValue = "20") Integer pageSize,
                                        @RequestParam(defaultValue = "id") String sortBy) {
        return bookService.getAllBooks(pageNo, pageSize, sortBy);
    }

    // REST API - Get all books as JSON
    @GetMapping("/api/all")
    @ResponseBody
    public java.util.List<Book> getAllBooksApi() {
        return bookService.getAllBooks(0, 1000, "id");
    }

    // REST API - Get single book by ID as JSON
    @GetMapping("/api/{id}")
    @ResponseBody
    public java.util.Map<String, Object> getBookApi(@PathVariable long id) {
        try {
            return bookService.getBookById(id)
                    .map(book -> java.util.Map.of("success", true, "data", book))
                    .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        } catch (Exception e) {
            return java.util.Map.of("success", false, "message", e.getMessage());
        }
    }

    // REST API - Delete book (for admin users)
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public java.util.Map<String, Object> deleteBookApi(@PathVariable long id) {
        try {
            bookService.getBookById(id)
                    .ifPresentOrElse(
                            book -> bookService.deleteBookById(id),
                            () -> { throw new IllegalArgumentException("Book not found"); });
            return java.util.Map.of("success", true, "message", "Book deleted successfully");
        } catch (Exception e) {
            return java.util.Map.of("success", false, "message", e.getMessage());
        }
    }
}

