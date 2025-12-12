package org.example.mylibrary.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.mylibrary.database.DatabaseManager;
import org.example.mylibrary.model.Book;

import java.util.List;

public class BookService {
    private final ObservableList<Book> books = FXCollections.observableArrayList();
    private final DatabaseManager databaseManager;

    public BookService() {
        databaseManager = new DatabaseManager();
        loadBooksFromDatabase();
    }

    private void loadBooksFromDatabase() {
        List<Book> booksFromDB = databaseManager.getAllBooks();
        books.addAll(booksFromDB);
    }

    public ObservableList<Book> getBooks() {
        return books;
    }

    public void addBook(Book book) {
        databaseManager.addBook(book);
        books.add(book);
    }

    public void updateBook(Book book) {
        databaseManager.updateBook(book);

    }

    public void deleteBook(Book book) {
        databaseManager.deleteBook(book.getId());
        books.remove(book);
    }

    public ObservableList<Book> searchBooks(String query) {
        if (query == null || query.isEmpty()) {
            return books;
        }
        
        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();
        String lowerQuery = query.toLowerCase();
        
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                book.getAuthor().toLowerCase().contains(lowerQuery) ||
                book.getGenre().toLowerCase().contains(lowerQuery)) {
                filteredBooks.add(book);
            }
        }
        
        return filteredBooks;
    }

    public int getTotalBooksCount() {
        return books.size();
    }

    public int getReadBooksCount() {
        return (int) books.stream().filter(book -> book.getReadStatus() == Book.ReadStatus.YES).count();
    }

    public int getInProgressBooksCount() {
        return (int) books.stream().filter(book -> book.getReadStatus() == Book.ReadStatus.IN_PROGRESS).count();
    }

    public double getReadPercentage() {
        if (books.isEmpty()) {
            return 0.0;
        }
        return (double) getReadBooksCount() / getTotalBooksCount() * 100;
    }
    
    public void clearAllBooks() {
        databaseManager.clearAllBooks();
        books.clear();
    }
    
    public void close() {
        databaseManager.close();
    }
}