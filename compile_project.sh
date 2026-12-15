javac -cp "Frontend/antlr-3.5.3-complete.jar" -d bin Frontend/*.java Backend/Runtime/*.java
find tests -name '*.java' -print0 | xargs -0 javac -cp "bin:Frontend/antlr-3.5.3-complete.jar" -d bin
java -cp "bin:Frontend/antlr-3.5.3-complete.jar" TestRunner