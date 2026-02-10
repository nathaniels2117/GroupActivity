package M5GroupProject.model;

public class Book {
    
    private Integer id;
    private String title;
    private String author;
    private boolean isAvailable; 
    
    public Book(Integer id, String title, String author, boolean isAvailable) { 
        this.id = id;
        this.title = title;
        this.author = author;
        this.isAvailable = isAvailable;
    }

    public Book(Integer id, String title, String author) {
        this(id, title, author, true);
    }
    
    public Integer getId() { 
        return id; 
    }
    
    public void setId(Integer id) { 
        this.id = id; 
    }

    public String getTitle() { 
        return title; 
    }
    
    public void setTitle(String title) { 
        this.title = title; 
    }

    public String getAuthor() { 
        return author; 
    }
    
    public void setAuthor(String author) { 
        this.author = author; 
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getStatus() {
        return isAvailable ? "Available" : "Borrowed";
    }
}