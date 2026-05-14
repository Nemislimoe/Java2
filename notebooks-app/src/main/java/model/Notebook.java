package model;

public class Notebook {
    private int id;
    private String brand;       // Назва фірми виробника
    private String name;        // Назва блокнота
    private int pages;          // Кількість сторінок
    private String coverType;   // Тип обкладинки: тверда / м'яка
    private String country;     // Країна виробник
    private String pageStyle;   // Зовнішній вигляд: клітинка / лінійка / порожньо

    public Notebook() {}

    public Notebook(int id, String brand, String name, int pages,
                    String coverType, String country, String pageStyle) {
        this.id        = id;
        this.brand     = brand;
        this.name      = name;
        this.pages     = pages;
        this.coverType = coverType;
        this.country   = country;
        this.pageStyle = pageStyle;
    }

    public Notebook(String brand, String name, int pages,
                    String coverType, String country, String pageStyle) {
        this(0, brand, name, pages, coverType, country, pageStyle);
    }

    // ── Getters ─────────────────────────────────────────────────────
    public int    getId()        { return id; }
    public String getBrand()     { return brand; }
    public String getName()      { return name; }
    public int    getPages()     { return pages; }
    public String getCoverType() { return coverType; }
    public String getCountry()   { return country; }
    public String getPageStyle() { return pageStyle; }

    // ── Setters ─────────────────────────────────────────────────────
    public void setId(int id)               { this.id        = id; }
    public void setBrand(String brand)      { this.brand     = brand; }
    public void setName(String name)        { this.name      = name; }
    public void setPages(int pages)         { this.pages     = pages; }
    public void setCoverType(String t)      { this.coverType = t; }
    public void setCountry(String country)  { this.country   = country; }
    public void setPageStyle(String style)  { this.pageStyle = style; }

    @Override
    public String toString() {
        return String.format("%-4d│ %-14s│ %-20s│ %5d│ %-8s│ %-12s│ %s",
                id, brand, name, pages, coverType, country, pageStyle);
    }
}
