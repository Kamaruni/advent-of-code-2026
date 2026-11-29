package aoc.xlang;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Mezzanine {

    public static void register(Runtime runtime) {
        try {
            var input = Files.readString(Path.of("src/main/xlang/mezzanine.xl"));
            runtime.eval(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
