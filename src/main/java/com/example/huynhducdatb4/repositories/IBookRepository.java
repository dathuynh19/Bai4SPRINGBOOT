package com.example.huynhducdatb4.repositories;

import com.example.huynhducdatb4.entities.Book;
import com.example.huynhducdatb4.entities.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IBookRepository extends PagingAndSortingRepository<Book, Long>, JpaRepository<Book, Long> {
    default List<Book> findAllBooks(Integer pageNo,
                                    Integer pageSize,
                                    String sortBy) {
        return findAll(PageRequest.of(pageNo,
                pageSize,
                Sort.by(sortBy)))
                .getContent();
    }

    @Query("""
            SELECT b FROM Book b
            WHERE b.title LIKE %?1%
            OR b.author LIKE %?1%
            OR b.category.name LIKE %?1%
            """)
    List<Book> searchBook(String keyword);

    // JPQL does not support LIMIT; use pageable query instead
    Page<Book> findByCategory(Category category, Pageable pageable);

    // Wrapper for backwards compatibility with default limit
    default List<Book> findByCategorySimple(Category category) {
        return findByCategory(category, PageRequest.of(0, Integer.MAX_VALUE)).getContent();
    }

    default List<Book> findByCategoryLimit(Category category, int limit) {
        return findByCategory(category, PageRequest.of(0, limit, Sort.by("id"))).getContent();
    }
}

