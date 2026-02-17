package com.example

class Book {
    String title
    String author

    static constraints = {
        title blank: false
        author nullable: true
    }
}
