# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

qPlot is a Java 11 Swing desktop app that reads tabulated data (delimited text, POST, OTIS, MATLAB V4/V5, TREETOPS; optionally gzipped) and makes quick interactive XY plots with JFreeChart. It was written for NASA trajectory code output. The goal is "quick and easy", not feature-rich or publication-quality plots.

## Build and run

```bash
env -u LD -u CC -u CXX ant jar       # compile (bin/) and build the fat jar jars/qPlot.jar
env -u LD -u CC -u CXX ant install   # also build dist/qPlot.app (macOS) and copy the jar to dist/
java -jar jars/qPlot.jar "Sample Data/post3d.dat.gz" --defs "Sample Data/post3d_plotdef.dat"
```

- Plain `ant` runs `install`.
- **`ant clean` deletes `dist/qPlot.app` and `dist/*.jar`**, which are not in git. Don't run it just to force a rebuild; pass `-Dbin=<dir> -Djars=<dir>` with empty scratch directories instead.
- `install` needs a JRE at `../MyJavaLib/universal_jre-main/universal-11.jre` (override with `-Djre_src=...`). It copies it into the app bundle and ad-hoc signs the app.
- `build.xml` refers to `Resources` while the folder is `resources`, so it relies on a case-insensitive file system.
- The app's `Info.plist` points `JAVA_HOME` at the bundled JRE, but a `JAVA_HOME` in the launching shell overrides it. To test the bundled one from a terminal: `env -u JAVA_HOME open -n dist/qPlot.app`.
- NetBeans uses `nbbuild.xml` and `nbproject/` (output in `build/` and `nbdist/`), separately from `build.xml`. A new jar in `lib/` is picked up by Ant but must also be added to `nbproject/project.properties`.

## Tests

```bash
env -u LD -u CC -u CXX ant test
```

This compiles and runs the JUnit 5 tests in `test/` (in the default package) against `bin/` and the `.properties` files. The console launcher jar is in `lib-test/` and is not merged into `qPlot.jar`. There is no linter.

- `ant test` always runs the whole suite. To run one class, run the launcher jar directly with `--select-class` and the same class path as the `test` target in `build.xml`.
- `SampleFileTest` reads every data file in `Sample Data/` and saves it through each writable format, so add new sample files to its list. There is no TREETOPS sample, so that reader is untested.
- `AppTest` opens real windows and is skipped when there is no display.
- Run the tests after touching a reader.

## Architecture

**Application layer** (`src/*.java`, default package). `qPlot` is the entry point: it parses arguments, registers the `sec` unit alias and creates `AppGUI` (an `MDIApplication`). `MainWindow` holds one `DataSet` and its list of loaded cases, and handles opening, reloading and exporting. Plotting opens `PlotWindow`, or `PlotDefPlotWindow` once a plot definitions file is loaded; both build on `AbstractPlotWindow` (image/SVG export and printing). Several selected cases share one window only if their array parameters match (`PlotWindow.checkForMultiCaseCompatibility`).

- Menu items and buttons are bound to handler methods **by name** (`AppUtilities.buildMenu`, `getActionListenerForMethod`), so renaming a `handle*` method fails only at run time.
- UI strings are in `resources/appStrings.properties`; library strings are in `.properties` files beside the classes in `src/jahuwaldt/`.
- A plot definitions file is comma or tab separated with no header or comments: 5 columns (independent name, dependent name, two axis labels, title) or 11, which adds range and unit conversions (`PlotDefinitionList`).

**Data model** (`jahuwaldt.js.datareader`). `DataSet` is a list of `DataCase` (one run), which is a list of `DataParam`: `ArrayParam`, `ScalarParam` or `TextParam`. Values carry JSR-275 units. Only array parameters are plotted.

**Readers are plug-ins.** Each implements `DataReader` and is listed in `resources/datareader.properties`; `DataReaderFactory` instantiates them all. The File > Export menu lists those whose `canWriteData()` is true. To pick a reader, the factory calls `canReadData` on every one and asks the user if more than one says `MAYBE`.

- `canReadData` must only peek at the start of the stream (`mark`, read a little, `reset`). Parsing the whole file there breaks large files, and an exception from any one reader aborts detection for all of them.
- A MAT V4 matrix with several columns is read with each **row** as a parameter (the layout qPlot 1.3.5 and earlier wrote); the V5 reader splits by **column**. This difference is deliberate.
- In delimited text files, a units row entry of `nd` or `-` means non-dimensional.

## Shared library

`src/jahuwaldt/` is a subset of the author's shared library at `../jahuwaldt-java-lib/jahuwaldt` (a separate git repo with its own `CLAUDE.md`). A fix to any file under `src/jahuwaldt/` normally belongs in both; compare the two copies before copying one over the other. The `synch-java-lib` skill does a full sync (in this project the source root is `src/`, and verification is an Ant build).

## Releases and licensing

- The version is set in three places: `build.xml`, `resources/appStrings.properties` (`appVersion`) and `README.txt`, which also holds the revision history.
- `buildDistributions.sh` packages releases; its source archive comes from `git archive HEAD`, and it also needs files from `../MyJavaLib`.
- The program is GPL v3 or later; the code under `src/jahuwaldt/` is mostly LGPL v3 or later. Each source file's header states its own license, so keep it.
