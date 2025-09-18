package uk.gov.nationalarchives;

import java.nio.file.Path;

public interface Result {
    Path path();
    boolean isError();
}

record Failure(Path path, String errorMessage) implements Result {
    @Override
    public String toString() {
        return "Failed: " + path + ": " +  errorMessage;
    }
    @Override
    public boolean isError() {
        return true;
    }
}
record Success(Path path) implements Result {
    @Override
    public String toString() {
        return "Success: " + path;
    }

    @Override
    public boolean isError() {
        return false;
    }
}
