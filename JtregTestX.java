/*
 * Copyright Amazon.com Inc. or its affiliates. All Rights Reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 *
 */

/*
 * @test
 * @library ../lib /test/lib
 * @build Test FuzzerUtils
 * @run driver JtregTest
 */

import java.io.*;
import java.nio.file.*;
import java.util.*;

import jdk.test.lib.process.OutputAnalyzer;
import jdk.test.lib.process.ProcessTools;
import jdk.test.lib.Utils;

public class JtregTest {

    public static void main(String... args) throws Exception {
        String goldenFile = Utils.TEST_SRC + File.separator + "golden.out";
        List<String> expected = Files.readAllLines(new File(goldenFile).toPath());

        String[] modes = new String[]{ 
            "default",
            "c1",
            "c2",
            "default-stress",
            "c1-stress",
            "c2-stress"
        };

        for (String mode : modes) {
            int tries = mode.contains("stress") ? Integer.getInteger("fuzzer.stressTries", 1) : 1;
            for (int t = 0; t < tries; t++) {
                test(mode, t, expected);
            }
        }
    }

    public static void test(String mode, int t, List<String> expected) throws Exception {
        List<String> argList = new ArrayList<>();

        argList.add("-Xmx512m");
        argList.add("-XX:+UnlockDiagnosticVMOptions");
        argList.add("-XX:-UsePerfData");
        argList.add("-Xbatch");
        argList.add("-XX:+LogCompilation");
        argList.add("-XX:LogFile=hotspot-compilation-" + mode + "-" + t + ".log");

        switch (mode) {
            case "c1-stress":
            case "c1": {
                argList.add("-XX:TieredStopAtLevel=1");
                break;
            }
            case "c2-stress":
            case "c2": {
                argList.add("-XX:-TieredCompilation");
                break;
            }
        }

        argList.add("-XX:+IgnoreUnrecognizedVMOptions");

        switch (mode) {
            case "default-stress":
            case "c1-stress":
            case "c2-stress": {
                argList.add("-XX:+IgnoreUnrecognizedVMOptions");
                argList.add("-XX:+StressLCM");
                argList.add("-XX:+StressGCM");
                argList.add("-XX:+StressIGVN");
                argList.add("-XX:+StressCCP");
                argList.add("-XX:+StressLoopPeeling");
                argList.add("-XX:+StressMacroExpansion");
                argList.add("-XX:+StressMacroElimination");
                argList.add("-XX:+StressIncrementalInlining");
                break;
            }
        }

        argList.add("-XX:-ZapUnusedHeapArea");
	argList.add("Test");

        OutputAnalyzer output = ProcessTools.executeTestJava(argList);
	output.shouldHaveExitValue(0);

        List<String> actual = output.asLines();

        if (expected.size() != actual.size()) {
            throw new IllegalStateException(mode + " (" + t + "): expected and actual output length differ: " + expected.size() + " vs " + actual.size());
        }

        for (int c = 0; c < expected.size(); c++) {
            String e = expected.get(c);
            String a = actual.get(c);
            if (!e.equals(a)) {
                throw new IllegalStateException(mode + " (" + t + "): expected and actual output differ at line " + c + ":\n Expected: " + e + "\n Actual: " + a);
            }
	}
    }
}
