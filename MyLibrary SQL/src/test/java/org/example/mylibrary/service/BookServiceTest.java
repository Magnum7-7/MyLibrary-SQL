package org.example.mylibrary.service;

import javafx.collections.ObservableList;
import org.example.mylibrary.model.Book;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private BookService bookService;
    private static final String TEST_DB = "library.db";

    @BeforeEach
    void setUp() {
        bookService = new BookService();

        bookService.clearAllBooks();
    }

    @AfterEach
    void tearDown() {

        if (bookService != null) {
            bookService.close();
        }
        

        File dbFile = new File(TEST_DB);
        if (dbFile.exists()) {
            dbFile.delete();
        }
    }

    @Test
    void testGetBooks() {
        ObservableList<Book> books = bookService.getBooks();
        assertNotNull(books);

        assertEquals(0, books.size());
    }

    @Test
    void testAddBook() {
        int initialSize = bookService.getBooks().size();
        Book book = new Book(0, "Тестовая книга", "Тестовый автор", 2025, "Тест", Book.ReadStatus.NO);
        bookService.addBook(book);
        
        assertEquals(initialSize + 1, bookService.getBooks().size());
        assertTrue(bookService.getBooks().contains(book));

        assertNotEquals(0, book.getId());
    }

    @Test
    void testDeleteBook() {

        Book book = new Book(0, "Тестовая книга для удаления", "Тестовый автор", 2025, "Тест", Book.ReadStatus.NO);
        bookService.addBook(book);
        
        int initialSize = bookService.getBooks().size();
        bookService.deleteBook(book);
        
        assertEquals(initialSize - 1, bookService.getBooks().size());
        assertFalse(bookService.getBooks().contains(book));
    }

    @Test
    void testSearchBooks() {
        Book book1 = new Book(0, "Война и мир", "Лев Толстой", 1869, "Роман", Book.ReadStatus.YES);
        Book book2 = new Book(0, "Преступление и наказание", "Федор Достоевский", 1866, "Роман", Book.ReadStatus.NO);
        bookService.addBook(book1);
        bookService.addBook(book2);
        

        ObservableList<Book> results1 = bookService.searchBooks("Война");
        assertEquals(1, results1.size());
        assertEquals("Война и мир", results1.get(0).getTitle());
        

        ObservableList<Book> results2 = bookService.searchBooks("Достоевский");
        assertEquals(1, results2.size());
        assertEquals("Преступление и наказание", results2.get(0).getTitle());
        

        ObservableList<Book> results3 = bookService.searchBooks("Роман");
        assertEquals(2, results3.size());
        

        ObservableList<Book> results4 = bookService.searchBooks("Не существующая книга");
        assertEquals(0, results4.size());
        

        ObservableList<Book> results5 = bookService.searchBooks("");
        assertEquals(2, results5.size());
    }

    @Test
    void testStatistics() {
        Book book1 = new Book(0, "Война и мир", "Лев Толстой", 1869, "Роман", Book.ReadStatus.YES);
        Book book2 = new Book(0, "Преступление и наказание", "Федор Достоевский", 1866, "Роман", Book.ReadStatus.NO);
        Book book3 = new Book(0, "Мастер и Маргарита", "Михаил Булгаков", 1967, "Роман", Book.ReadStatus.YES);
        bookService.addBook(book1);
        bookService.addBook(book2);
        bookService.addBook(book3);
        
        assertEquals(3, bookService.getTotalBooksCount());
        assertEquals(2, bookService.getReadBooksCount());
        assertEquals(1, bookService.getTotalBooksCount() - bookService.getReadBooksCount()); // 1 непрочитанная
        assertEquals(66.7, bookService.getReadPercentage(), 0.1);
    }
}