# epdf

Small Java/iText utilities for inspecting PDFs with redactions by:

- Extracting text from page 1
- Saving page 1 to an uncompressed PDF
- Rewriting Flate-compressed streams to a more readable, uncompressed form

## What it does

`PdfReaderApp`:
- Loads `EFTA01150379.pdf`
- Prints text from page 1
- Writes page 1 to `firstpage.pdf` with compression disabled

`PdfUncompressor`:
- Loads `firstpage.pdf`
- Decodes Flate-compressed streams (when possible)
- Removes compression filters and writes `firstpage_readable.pdf`

## Inputs/outputs

- Input: `EFTA01150379.pdf` (not committed to git because it is large)
- Outputs: `firstpage.pdf`, `firstpage_readable.pdf`

## Build and run

Requirements:
- Java 11+
- Maven

Run `PdfReaderApp` (default in `pom.xml`):

```bash
mvn -q exec:java
```

Run `PdfUncompressor`:

```bash
mvn -q exec:java -Dexec.mainClass=com.example.PdfUncompressor
```

## Notes

- If `EFTA01150379.pdf` is not present, `PdfReaderApp` will exit with an error.
- The uncompression step is best-effort; some streams may be skipped if they use non-Flate filters.
