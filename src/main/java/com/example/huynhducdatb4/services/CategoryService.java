package com.example.huynhducdatb4.services;

import com.example.huynhducdatb4.entities.Book;
import com.example.huynhducdatb4.entities.Category;
import com.example.huynhducdatb4.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final ICategoryRepository categoryRepository;
    private final BookService bookService;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Map<Category, List<Book>> getCategoriesWithBooks(int booksPerCategory) {
        Map<Category, List<Book>> result = new LinkedHashMap<>();
        List<Category> categories = getAllCategories();
        
        for (Category category : categories) {
            List<Book> books = bookService.getBooksByCategoryLimit(category, booksPerCategory);
            if (!books.isEmpty()) {
                result.put(category, books);
            }
        }
        
        return result;
    }
}
