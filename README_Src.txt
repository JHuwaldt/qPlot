qPlot Source Code README
09-DEC-2023

Most of the source code for qPlot is protected either by the General Public License (GPL) or by the Lesser General Public License (LGPL), version 3 or later.  The program as a whole is distributed under the GPL, version 3 or later.  Copies of both licenses are provided along with the source code and the header of each source file indicates its legal status (GPL, LGPL, public domain, or not written by me).

The qPlot source code is 100% pure Java.  It uses a number of open source libraries all of which are included in the source distribution.

qPlot is set up to use the Apache ant build system (http://ant.apache.org/).  To build qPlot from the DOS or Unix command line, cd into the qPlot project directory, edit the "build.xml" file for your platform's needs (possibly to remove the MacOS specific build if you are not interested in that), and execute the "ant" command ("ant jar" should work on any platform).  This will compile the program, place a double-clickable JAR file in the "dist" directory, and, if run on MacOS, create a MacOS application bundle in the "dist" directory.

To execute the program, you would execute the following command under Windows (at the DOS prompt) or the Unix command line:

java -jar dist/qPlot.jar

Or double-click on the JAR file found at that location.

On a Mac, you can just double-click on the application found under "dist".

That's all I can think of right now.  If you have any other problems with the source code, don't be afraid to contact me.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
