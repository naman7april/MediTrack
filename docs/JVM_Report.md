# JVM Report

This report explains how the Java Virtual Machine (JVM) runs a Java program, using MediTrack as the running example.

## 1. From source to running program

```
Main.java ──javac──▶ Main.class (bytecode) ──▶ JVM ──▶ native machine code ──▶ CPU
                                              │
                      Class Loader ─▶ Runtime Data Areas ─▶ Execution Engine
```

1. `javac` compiles each `.java` file into platform-independent **bytecode** stored in a `.class` file.
2. The `java` launcher starts a JVM process.
3. The JVM's **class loader** loads the needed classes, the **runtime data areas** hold the program's state, 
and the **execution engine** runs the bytecode.

Java's three layers:

| Term     | Meaning | Contains |
|------    |---------|----------|
| **JVM** | Abstract machine that executes bytecode | Class loader, runtime data areas, execution engine |
| **JRE** | What you need to *run* Java | JVM + standard class library |
| **JDK** | What you need to *develop* Java | JRE + `javac`, `javadoc`, `jar`, debugger, etc. |

## 2. Class Loader

The class loader subsystem finds `.class` files and loads them into memory **lazily** – a class is loaded the first
time it is needed, not at startup. For MediTrack, `Main` loads first; `PatientService` loads when `Main` creates 
one; `IdGenerator` loads the first time `IdGenerator.getInstance()` is called.

### Three phases

1. **Loading** – read the bytecode and create a `Class` object.
2. **Linking**
   - *Verification* – check the bytecode is valid and safe (type-correct, no stack corruption).
   - *Preparation* – allocate memory for static fields and give them default values (`0`, `null`, `false`).
   - *Resolution* – replace symbolic references (like `"com/airtribe/meditrack/entity/Patient"`) with direct references.
3. **Initialization** – run static initialisers and assign real values to static fields. In MediTrack, `
Constants.TAX_RATE` takes its value `0.05` here, and `IdGenerator`'s static `instance` field starts as `null`
until first use.

### Built-in class loaders (delegation hierarchy)

| Loader | Loads |
|--------|-------|
| **Bootstrap** | Core Java classes (`java.lang.*`, `java.util.*`) – written in native code |
| **Platform** (formerly Extension) | Other Java platform modules |
| **Application** (System) | Classes on the application classpath – all `com.airtribe.meditrack.*` classes |

**Parent delegation:** a loader first asks its parent to load a class, and only loads it itself if the parent 
can't. This stops application code from replacing core classes like `java.lang.String`.

## 3. Runtime Data Areas

Memory the JVM manages while the program runs.

| Area | Shared by threads? | Holds |
|------|--------------------|-------|
| **Heap** | Yes | All objects and arrays |
| **Method Area** (Metaspace) | Yes | Class metadata, static variables, method bytecode, the runtime constant pool |
| **Java Stack** | No – one per thread | A *frame* per method call: local variables, operand stack, return address |
| **PC Register** | No – one per thread | Address of the bytecode instruction currently executing |
| **Native Method Stack** | No – one per thread | Frames for native (non-Java) methods |

### Where MediTrack's data lives

```java
Patient patient = new Patient("Rahul", 25);
```

- The `Patient` object (its `id`, `name`, `age` fields) is allocated on the **heap**.
- The variable `patient` is a *reference* stored in the current method's frame on the **stack**.
- The `Patient` class's metadata and the static `IdGenerator.instance` live in the **method area**.
- The `ArrayList<Patient>` inside `PatientService` is on the heap and holds references to the `Patient` objects.

Because `getAllPatients()` returns `new ArrayList<>(patients)`, the caller gets a new list object on the heap that points at the *same* `Patient` objects – a shallow copy.

### Stack frames and the PC register

Each call – `main()` → `bookAppointment()` → `hasConflict()` – pushes a frame. Returning pops it. Each frame holds local variables (e.g. `newAppointment`) and an operand stack for intermediate values. The PC register tells the thread which bytecode instruction comes next. Deep recursion can exhaust the stack and throw `StackOverflowError`; an exhausted heap throws `OutOfMemoryError`.

### Garbage collection

The heap is managed automatically by the **garbage collector**. An object is eligible for collection when no live reference reaches it. When MediTrack cancels an appointment and nothing references a temporary object any more, the GC reclaims it. Most objects are short-lived, so the heap is split into a **young generation** (new objects, collected often) and an **old generation** (long-lived objects, collected less often).

## 4. Execution Engine

The execution engine runs the bytecode loaded in the method area. It has three main parts:

- **Interpreter** – reads bytecode instruction by instruction and executes it.
- **JIT (Just-In-Time) compiler** – compiles frequently run bytecode into native machine code.
- **Garbage collector** – reclaims unused heap memory (see above).

It also uses the **Java Native Interface (JNI)** and native libraries when Java code calls native methods.

## 5. JIT Compiler vs Interpreter

| | Interpreter | JIT compiler |
|---|-------------|--------------|
| How it works | Translates and executes one bytecode instruction at a time | Compiles whole methods or hot loops to native machine code, then runs that |
| Startup | Fast – no compile delay | Slower – compilation takes time |
| Peak speed | Slow – repeated translation | Fast – near native, with optimisations |
| Used for | Code that runs rarely, and the first runs of everything | "Hot" code that runs many times |

The HotSpot JVM combines both:

1. Every method starts out **interpreted**.
2. The JVM counts how often each method is called and how often loops repeat.
3. When a method becomes **hot** (crosses a threshold), the JIT compiles it. HotSpot uses tiered compilation: the **C1** compiler quickly produces lightly optimised code, then the **C2** compiler produces heavily optimised code for the hottest methods.
4. The compiled code is cached, and later calls run the native version.

The JIT optimises using runtime information – for example **inlining** small getters like `getId()`, and removing checks that profiling shows never fail. In MediTrack, `hasConflict()` loops over every appointment, so it would be JIT-compiled once the appointment list is large and the method runs repeatedly.

This is why Java programs often seem slower for the first moments and then speed up – the **warm-up** effect.

## 6. "Write Once, Run Anywhere" (WORA)

Compiled languages like C produce machine code for one specific CPU and operating system. Java instead compiles to **bytecode**, a format for the abstract JVM rather than for any real processor.

```
              ┌──────────────┐   ┌─────────────────────┐
              │ JVM – Windows│──▶│ x86-64 machine code │
Main.class ──▶├──────────────┤   ├─────────────────────┤
 (bytecode)   │ JVM – macOS  │──▶│ ARM64 machine code  │
              ├──────────────┤   ├─────────────────────┤
              │ JVM – Linux  │──▶│ x86-64 / ARM code   │
              └──────────────┘   └─────────────────────┘
```

- The same `.class` files run on any operating system that has a JVM – MediTrack compiled on Windows runs unchanged on Linux or macOS.
- Each platform has its own JVM implementation that hides the OS differences.
- The language fixes the size of its primitive types (`int` is always 32 bits), so behaviour doesn't change between platforms.
- The standard library gives portable APIs. MediTrack uses `java.nio.file.Path` and `Files` for file I/O, and `LocalDate` for dates, so it doesn't depend on the OS.

**Limits:** WORA only holds if the JVM exists on the target machine, and code can break portability by using OS-specific paths, native libraries, or platform-dependent behaviour (such as hardcoded `\` path separators). That's why MediTrack builds paths with `Paths.get(...)` rather than string-joining them with a separator.

## 7. Summary

| Component | Role | Example in MediTrack |
|-----------|------|----------------------|
| Class Loader | Loads classes on demand, verifies and initialises them | `IdGenerator` loaded on first `getInstance()` call |
| Heap | Stores objects | `Patient`, `Doctor`, `Appointment`, and the `ArrayList`s |
| Method Area | Class metadata and static data | `Constants.TAX_RATE`, `IdGenerator.instance` |
| Stack | Per-call frames, locals | Locals in `bookAppointment()` |
| PC Register | Next instruction per thread | Tracks execution through the menu loop |
| Interpreter | Runs bytecode immediately | First runs of every method |
| JIT | Compiles hot code to native | `hasConflict()` on large appointment lists |
| GC | Frees unreachable objects | Discarded temporary lists and objects |


