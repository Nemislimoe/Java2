package ua.edu.spring.model;

/**
 * Модель цитати — звичайний Java клас (POJO).
 * Spring не вимагає жодних анотацій для моделей.
 */
public class Quote {

    private final String text;
    private final String author;
    private final String authorInfo;   // коротка біографія автора
    private final String category;

    public Quote(String text, String author, String authorInfo, String category) {
        this.text       = text;
        this.author     = author;
        this.authorInfo = authorInfo;
        this.category   = category;
    }

    public String getText()       { return text; }
    public String getAuthor()     { return author; }
    public String getAuthorInfo() { return authorInfo; }
    public String getCategory()   { return category; }
}
