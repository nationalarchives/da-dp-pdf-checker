# PDF Checker

A Java utility for batch-checking PDF files in a directory. It uses [PDFBox](https://pdfbox.apache.org/) to parse and render PDFs, 
reporting any errors it finds along the way.

## What does it do?

* Walks through all files in a given directory (and its subdirectories).
* For each file, tries to:
    * Parse the PDF strictly.
    * Render each page to an image (to make sure rendering works).
* Reports any errors (parse errors, render errors, or page count mismatches).

## How do I use it?

With Maven and Java:
```bash
mvn clean package
java -jar pdf-checker.jar /path/to/your/pdfs
```

With Docker:
```bash
docker build -t pdf-checker .
docker run -v /path/to/your/pdfs:/checks pdf-checker
```

## Output

You’ll see a log message for of any files that fail checks. Files that pass all checks are quietly ignored.
The logging is done using [Java Logging](https://docs.oracle.com/en/java/javase/21/core/java-logging-overview.html) and can be configured separately.


```bash
-Djava.util.logging.config.file=/full/path/to/logging.properties
```

## Requirements

Java 24 or later (to use `Gatherers.mapConcurrent`) or docker.
