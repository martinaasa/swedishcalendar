# 2. Java 25 baseline and publication

Accepted for the first candidate, 15 December 2026.

Expose one JPMS module exporting one package. The binary requires only
`java.base`. A later generally available Java LTS becomes the baseline of a
new major release after toolchain verification. Preview features, internal
JDK APIs and annotation processing in the library would impair portability.

The Apache Maven Wrapper 3.3.4 scripts select Maven 3.9.12. The ZIP digest
matches [Apache's published wrapper configuration](https://lists.apache.org/thread/dcc7lmpqp06gpoob81oyg17qxp3mqnsh).
The scripts retain their own [licence](../../.mvn/wrapper/LICENSE) and
[notice](../../.mvn/wrapper/NOTICE). The compiler plugin initially failed
when transforming the Java 25 module descriptor (class file major 69).
Use ASM 9.9 in the compiler and JAR plugins. It has no production scope.

Use strict javac lint, Javadoc doclint, SpotBugs, Spotless and Enforcer.
The optional Error Prone integration would require compiler-internal access.
The build uses the public JDK toolchain and SpotBugs instead. Use japicmp
once a previous stable binary exists. The first release has no such baseline.

Keep the next development version in the POM with a `-SNAPSHOT` suffix.
Remove the suffix only in clean release exports. Compare unsigned JARs
and inspect sources, documentation, SBOM and
checksums. The maintainer signs locally and publishes manually through
the Central Portal as described in the [release procedure](../releasing.md). An SBOM of the published library has one root and
no dependencies. Kotlin, JMH and the test and build tools have separate scope.
