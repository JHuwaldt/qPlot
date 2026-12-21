<img src="art/qPlot.iconset/icon_256.png" alt="qPlot icon" width="160">

# qPlot

qPlot is a Java desktop application for quickly plotting tabulated data. The emphasis is on "quick and easy", not on making the prettiest plots or having a lot of features. It was originally written to plot the output of the NASA trajectory analysis codes POST and OTIS, but it works with a wide range of data.

- **Open** data files by menu, drag and drop, or from the command line, including gzip compressed files.
- **Plot** any parameter against any other. Overlay several cases that have the same parameters, or several parameters of one case.
- **Define plots** in a plot definitions file, with your own titles, axis labels and unit conversions.
- **Save** plots as PNG or SVG files, print them, or export the data to another format.
- **Reload** a case from its file, to follow data that is still being written.

![qPlot's main and plot windows comparing altitude against time for two runs](art/Screen_Shots/ScreenShot1.png)

See [README.txt](README.txt) for the full revision history. The program's home page is [github.com/JHuwaldt/qPlot](https://github.com/JHuwaldt/qPlot).

## Supported formats

| Format | Extension | Read | Write |
| --- | --- | :---: | :---: |
| Delimited text (tab, comma or space) | `.txt`, `.csv`, `.tab`, `.asc`, `.dat`, `.plot`, `.profila` | ✓ | ✓ |
| MATLAB Level 4 | `.mat` | ✓ | ✓ |
| MATLAB Level 5 (v5, v6 and v7) | `.mat` | ✓ | |
| POST II binary PROFIL | `.prf`, `.profil` | ✓ | |
| OTIS plot file | `.op1` | ✓ | |
| NASA TREETOPS/CLVTOPS ASCII output | `.dat` | ✓ | |

Any of these can also be gzip compressed (`.gz`). The [Sample Data](Sample%20Data) folder has example files for every format except TREETOPS.

### Delimited text files

The first line may name the columns, and a second line may give their units. Use `nd` or `-` for a column with no units. Blank lines, and anything after a `#`, are ignored.

```text
time    alt     mach
sec     ft      nd
0.0     0.0     0.00
1.0     52.5    0.09
```

In a MATLAB Level 4 matrix with more than one column, each **row** is read as a parameter. In a Level 5 matrix, each **column** is.

### Plot definitions files

A plot definitions file lists ready-made plots, one per line, separated by commas or tabs, with no header line. The five columns are the independent parameter name, the dependent parameter name, the two axis labels and the plot title:

```text
time,gdalt,Time (sec),Altitude (ft),Geodetic Altitude vs Time
```

To convert units, give eleven columns. After the title come a range (not used), the independent parameter's units in the file and on the plot, the same for the dependent parameter, and a dot type (not used, but it must not be empty):

```text
time,gdalt,Time (sec),Altitude (m),Geodetic Altitude vs Time,,s,s,ft,m,line
```

Load the file with **Open Plot Definition...** in the File menu, or with `--defs` on the command line.

## Installation

### macOS

The macOS version has its own Java runtime, so you do not need to install Java.

1. Open the qPlot disk image (`.dmg`) file that you downloaded.
2. Drag **qPlot** onto the Applications shortcut. The `Sample Data` folder has example files that you can copy anywhere you like.
3. Eject the disk image.
4. Double-click qPlot in your Applications folder to run it.

macOS may block qPlot the first time you open a downloaded copy, because it does not have an Apple Developer ID signature. If that happens, dismiss the warning and then:

1. Open **System Settings**.
2. Open **Privacy & Security**.
3. Scroll down to **Security**.
4. Find the message saying that qPlot was prevented from running and click **Open Anyway**.

Alternatively, remove the quarantine flag that macOS puts on downloaded files (change the path if you put qPlot somewhere else):

```bash
xattr -dr com.apple.quarantine /Applications/qPlot.app
```

To uninstall qPlot, drag it from your Applications folder to the Trash.

### Windows

You need a Java 11 or later Java Runtime Environment (JRE). If you do not have one, you can get it from [java.com](https://www.java.com), or an open source version from [azul.com](https://www.azul.com).

Uncompress `qPlot_Windows.zip`. It contains a folder with a double-clickable JAR file named `qPlot.jar`, a readme file, license information and a `Sample Data` folder.

To install, drag `qPlot.jar` to a convenient location on your hard drive and double-click it to start it. It should work from anywhere.

### Linux (and many flavors of UNIX)

You need a Java 11 or later JRE installed and on your search path. If you do not have one, you can get it from [java.com](https://www.java.com), or an open source version from [azul.com](https://www.azul.com).

Decompress the archive:

```bash
tar -xvzf qPlot_Linux_and_Others.tgz
```

This gives a folder containing `qPlot.jar`, a readme file, license information and a `Sample Data` folder. The JAR file is double-clickable, or you can run it from the command line as shown below. You may want to create a shell script to do this for you.

## Running

From the command line:

```bash
java -jar qPlot.jar [--defs plotDefsFile] [file ...]
```

| Option | Action |
| --- | --- |
| `file ...` | Open these data files and plot them |
| `--defs <file>` | Use this plot definitions file |
| `-v` | Print the version |
| `-h`, `--help` | Print the command line help |

## Building

You need a Java 11 or later JDK and [Apache Ant](https://ant.apache.org/). The required libraries are in `lib/`.

```bash
ant jar    # build jars/qPlot.jar
ant test   # run the JUnit 5 tests
```

Running `ant` with no target also builds the macOS application in `dist/`. That works only on macOS, and it needs a Java runtime in `../MyJavaLib/universal_jre-main`, which is not part of this repository.

## Project layout

| Folder | Contents |
| --- | --- |
| `src/` | The application (default package) |
| `src/jahuwaldt/` | Data readers, units and Swing code, kept in step with the author's separate `jahuwaldt-java-lib` library |
| `resources/` | User interface text, icon and the list of file formats |
| `test/`, `lib-test/` | Tests and the JUnit launcher |
| `Sample Data/` | Example data and plot definitions files |

To add a file format, write a class that implements [`DataReader`](src/jahuwaldt/js/datareader/DataReader.java) and list it in [`datareader.properties`](resources/datareader.properties).

## License

Copyright © 2011-2026 Joseph A. Huwaldt

qPlot is free software, licensed under the [GNU General Public License](Licenses/GPL_license_3.0.txt), version 3 or (at your option) any later version. It comes with no warranty.

Some source files are instead under the [GNU Lesser General Public License](Licenses/LesserGPL_license_3.0.txt), version 3 or later, or under other terms noted at the top of each file. The bundled third-party libraries have their own licenses; see the [Licenses](Licenses) folder.
