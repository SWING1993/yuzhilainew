package com.sharker.bean.book;

import java.util.ArrayList;

public class BookType {
    private String bookType;
    private ArrayList<Book> bookList;

    public String getBookType() {
        return bookType;
    }

    public void setBookType(String bookType) {
        this.bookType = bookType;
    }

    public ArrayList<Book> getBookList() {
        return bookList;
    }

    public void setBookList(ArrayList<Book> bookList) {
        this.bookList = bookList;
    }
}
