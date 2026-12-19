# JVM Report

## JDK vs JRE vs JVM
- **JVM** – abstract machine that loads, verifies and executes bytecode.
- **JRE** – JVM + core class libraries needed to *run* Java programs.
- **JDK** – JRE + development tools (`javac`, `javadoc`, `jar`, `jdb`).

## 1. Class Loader Subsystem
Loads `.class` files into memory in three phases:
1. **Loading** – finds the bytecode and creates a `Class` object. Loaders follow the *parent-delegation model*:
   - Bootstrap loader (core `java.*` classes),
   - Platform (extension) loader,
   - Application (system) loader (classpath, e.g. `com.airtribe.meditrack.*`).
2. **Linking** – *verification* (bytecode is safe), *preparation* (static fields get default values), *resolution* (symbolic refs → direct refs).
3. **Initialization** – static initializers and `static {}` blocks run (e.g. `Constants` sets `APP_NAME` in a static block; `IdGenerator`'s eager singleton is created here).

## 2. Runtime Data Areas
| Area | Shared? | Contents |
|------|---------|----------|
| **Heap** | All threads | Every object and array (`Doctor`, `ArrayList`, …). Managed by the Garbage Collector (young/old generations). |
| **Stack** (JVM stack) | Per thread | One frame per method call: local variables, operand stack, return address. `StackOverflowError` when too deep. |
| **Method Area** (Metaspace since Java 8) | All threads | Class metadata, runtime constant pool, static variables, method bytecode. |
| **PC Register** | Per thread | Address of the bytecode instruction currently executing. |
| **Native Method Stack** | Per thread | Frames for native (C/C++) methods. |

## 3. Execution Engine
Runs the bytecode, made up of:
- **Interpreter** – executes bytecode one instruction at a time.
- **JIT Compiler** – compiles hot code to native machine code.
- **Garbage Collector** – reclaims unreachable heap objects (G1 is the default collector).
- **JNI** – bridge to native libraries.

## 4. JIT Compiler vs Interpreter
| | Interpreter | JIT |
|-|-------------|-----|
| Startup | Fast, no compile step | Slower at first (compilation cost) |
| Steady-state speed | Slow, re-interprets each time | Fast, native code is cached |
| Optimizations | None | Inlining, escape analysis, loop unrolling, dead-code elimination |

HotSpot uses **tiered compilation**: code starts in the interpreter, profiling finds "hot" methods, then C1 (quick) and later C2 (heavily optimized) compile them.

## 5. "Write Once, Run Anywhere"
`javac` compiles source into platform-neutral **bytecode** (`.class`). Any OS/CPU with a compatible JVM can run the same bytecode; the JVM handles the translation to native instructions. The MediTrack `out/` folder built on Windows runs unchanged on Linux or macOS.
