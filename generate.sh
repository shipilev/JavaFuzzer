#!/bin/bash
set -u

# Number of tests to generate in the bundle
NUM_TESTS=500000

PARALLEL=32

# Output directory
OUTDIR=tests/scratch

OUTDIR_JDK_X=tests/jdkX
OUTDIR_JDK_21=tests/jdk21
OUTDIR_JDK_17=tests/jdk17
OUTDIR_JDK_11=tests/jdk11
OUTDIR_JDK_8=tests/jdk8

R=`pwd`

rm -rf $OUTDIR
mkdir -p $OUTDIR/lib
cp $R/rb/FuzzerUtils.java $OUTDIR/lib
cd $OUTDIR/lib
javac --release 8 FuzzerUtils.java
cd ../../../

seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "mkdir -p $OUTDIR/TESTID; cd $OUTDIR/TESTID; $R/generate-one.sh $R"

rm $OUTDIR/*.java
rm $OUTDIR/*.class

rm -rf $OUTDIR_JDK_X  &
rm -rf $OUTDIR_JDK_21 &
rm -rf $OUTDIR_JDK_17 &
rm -rf $OUTDIR_JDK_11 &
rm -rf $OUTDIR_JDK_8  &

wait

cp -rT $OUTDIR $OUTDIR_JDK_X  &
cp -rT $OUTDIR $OUTDIR_JDK_21 &
cp -rT $OUTDIR $OUTDIR_JDK_17 &
cp -rT $OUTDIR $OUTDIR_JDK_11 &
cp -rT $OUTDIR $OUTDIR_JDK_8  &

wait

seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "cp $R/JtregTestX.java  $OUTDIR_JDK_X/TESTID/JtregTest.java"
seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "cp $R/JtregTest21.java $OUTDIR_JDK_21/TESTID/JtregTest.java"
seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "cp $R/JtregTest17.java $OUTDIR_JDK_17/TESTID/JtregTest.java"
seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "cp $R/JtregTest11.java $OUTDIR_JDK_11/TESTID/JtregTest.java"
seq -w 1 $NUM_TESTS | xargs -P $PARALLEL -I TESTID bash -c "cp $R/JtregTest8.java  $OUTDIR_JDK_8/TESTID/JtregTest.java"

#seq -w 1 $NUM_TESTS | xargs -n 1 -P $PARALLEL -I TESTID bash -c "cp $R/rb/FuzzerUtils.java $OUTDIR_JDK_X/TESTID/"
#seq -w 1 $NUM_TESTS | xargs -n 1 -P $PARALLEL -I TESTID bash -c "cp $R/rb/FuzzerUtils.java $OUTDIR_JDK_21/TESTID/"
#seq -w 1 $NUM_TESTS | xargs -n 1 -P $PARALLEL -I TESTID bash -c "cp $R/rb/FuzzerUtils.java $OUTDIR_JDK_17/TESTID/"
#seq -w 1 $NUM_TESTS | xargs -n 1 -P $PARALLEL -I TESTID bash -c "cp $R/rb/FuzzerUtils.java $OUTDIR_JDK_11/TESTID/"
#seq -w 1 $NUM_TESTS | xargs -n 1 -P $PARALLEL -I TESTID bash -c "cp $R/rb/FuzzerUtils.java $OUTDIR_JDK_8/TESTID/"

echo
. package.sh
