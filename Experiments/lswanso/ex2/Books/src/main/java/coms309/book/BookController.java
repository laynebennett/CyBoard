package coms309.book;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class BookController {

    // Note that there is only ONE instance of BookController in
    // Springboot system.
    HashMap<String, Book> bookList = new HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the books in the list and returns it in JSON format
    // This controller takes no input.
    // Springboot automatically converts the list to JSON format
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/books")
    public HashMap<String, Book> getAllBooks() {
        return bookList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a book object and
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/books")
    public String createBook(@RequestBody Book book) {
        System.out.println(book);
        bookList.put(book.getTitle(), book);
        String s = "New book " + book.getTitle() + " Saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createBook(@RequestBody Book book) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the book from the HashMap.
    // springboot automatically converts Book to JSON format when we return it
    // Note: To READ we use GET method
    @GetMapping("/books/{title}")
    public Book getBook(@PathVariable String title) {
        Book b = bookList.get(title);
        return b;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "search"
    // returns all books that contains value passed to the key "search"
    @GetMapping("/books/contains")
    public List<Book> getBookByParam(@RequestParam("search") String search) {
        List<Book> res = new ArrayList<>();
        for (Book b : bookList.values()) {
            if (b.getTitle().contains(search) || b.getAuthor().contains(search) || b.getGenre().contains(search))
                res.add(b);
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the book from the HashMap and modify it.
    // Springboot automatically converts the Book to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/books/{title}")
    public Book updateBook(@PathVariable String title, @RequestBody Book b) {
        bookList.replace(title, b);
        return bookList.get(title);
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    @DeleteMapping("/books/{title}")
    public HashMap<String, Book> deleteBook(@PathVariable String title) {
        bookList.remove(title);
        return bookList;
    }


    @PatchMapping("/books/{title}/popularity")
    public Book updateBookPopularity(@PathVariable String title, @RequestParam("score") int newScore) {
        Book existingBook = bookList.get(title);
        if (existingBook != null) {
            existingBook.setPopularityScore(newScore);
            bookList.put(title, existingBook);
            return existingBook;
        }
        return null;
    }

} // end of book controller
