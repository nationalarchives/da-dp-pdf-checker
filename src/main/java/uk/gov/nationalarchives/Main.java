package uk.gov.nationalarchives;

import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger(Main.class.getName());
        Logger.getLogger("org.apache").setLevel(java.util.logging.Level.SEVERE);
        new Checker().checkAllFiles(args[0])
                .filter(Result::isError)
                .forEach(r -> logger.info(r.toString()));
    }
}
