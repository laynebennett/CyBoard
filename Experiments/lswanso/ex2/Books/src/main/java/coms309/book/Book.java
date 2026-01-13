package coms309.book;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * Provides the Definition/Structure for the books row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie title -> getTitle)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class Book {
    private String title;
    private String author;
    private String genre;
    private int pages;
    private int popularityScore;

    //    public Book(){
//
//    }
    public Book(String title, String author, String genre, int pages){
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.pages = pages;
        this.popularityScore = 0;
    }

    public Book(String title, String author, String genre, int pages, int popularityScore){
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.pages = pages;
        this.popularityScore = popularityScore;
    }

    /**
     * Getter and Setters below are technically redundant and can be removed.
     * They will be generated from the @Getter and @Setter tags above class
     */
    public String getTitle() {
        return this.title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getAuthor() {
        return this.author;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public String getGenre() {
        return this.genre;
    }
    public void setGenre(String genre) {
        this.genre = genre;
    }
    public int getPages() {
        return this.pages;
    }
    public void setPages(int pages) {
        this.pages = pages;
    }

    public int getPopularityScore() {
        return this.popularityScore;
    }
    public void setPopularityScore(int popularityScore) {
        this.popularityScore = popularityScore;
    }

    @Override
    public String toString() {
        return title + " by "
                + author + " ("
                + genre + ", "
                + pages + " pages, popularity: " + popularityScore + ")";
    }
}
