package M5GroupProject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        log.info("Starting Library Application");
        LibraryApplication libraryApplication = new LibraryApplication();
        libraryApplication.start();
    }
}