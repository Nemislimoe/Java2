package model;

import java.io.Serializable;

public class Quote implements Serializable {
    private int id;
    private String text;
    private String author;
    private String category;
    private boolean userAdded;  // true — додана користувачем

    public Quote(int id, String text, String author, String category, boolean userAdded) {
        this.id        = id;
        this.text      = text;
        this.author    = author;
        this.category  = category;
        this.userAdded = userAdded;
    }

    public int     getId()        { return id; }
    public String  getText()      { return text; }
    public String  getAuthor()    { return author; }
    public String  getCategory()  { return category; }
    public boolean isUserAdded()  { return userAdded; }

    public void setId(int id)              { this.id = id; }
    public void setText(String text)       { this.text = text; }
    public void setAuthor(String author)   { this.author = author; }
    public void setCategory(String cat)    { this.category = cat; }
    public void setUserAdded(boolean v)    { this.userAdded = v; }
}
