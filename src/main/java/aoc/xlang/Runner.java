import aoc.xlang.Runtime;

void main(String[] args) throws IOException {
    var runtime = new Runtime();
    var input = Files.readString(Path.of(args[0]));
    runtime.eval(input);
}
