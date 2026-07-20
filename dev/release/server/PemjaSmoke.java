import pemja.core.PythonInterpreter;
import pemja.core.PythonInterpreterConfig;

public final class PemjaSmoke {
  private PemjaSmoke() {}

  public static void main(String[] args) throws Exception {
    if (args.length != 2) {
      throw new IllegalArgumentException("usage: PemjaSmoke <python-exec> <python-path>");
    }

    PythonInterpreterConfig config =
        PythonInterpreterConfig.newBuilder()
            .setPythonExec(args[0])
            .addPythonPaths(args[1])
            .build();
    try (PythonInterpreter interpreter = new PythonInterpreter(config)) {
      interpreter.exec("openspg_smoke_value = 40 + 2");
      Object value = interpreter.get("openspg_smoke_value");
      if (!"42".equals(String.valueOf(value))) {
        throw new IllegalStateException("unexpected Pemja result: " + value);
      }
    }
    System.out.println("Pemja Java bridge ready");
  }
}
