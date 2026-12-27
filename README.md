# <span style="color:hsl(132,80%,58%)">learning-code</span>

<a id="table-of-contents"></a>
## <span style="color:hsl(270,80%,58%)"><a name="h-00-table-of-contents"><img src="images/icons/heading/README/00-table-of-contents.svg" height="36" align="middle" alt="Table of contents"></a></span>

1. 📖 [Overview](#overview)
2. 🚀 [Build and run](#build-and-run)
    - 2.1 [Prerequisites](#prerequisites)
    - 2.2 [Running the tests](#running-the-tests)
    - 2.3 [Continuous integration](#continuous-integration)
3. 📊 [Test reports](#test-reports)
    - 3.1 [Test knowledge graph](#test-knowledge-graph)
    - 3.2 [Allure report](#allure-report)
4. 🗂️ [Project layout](#project-layout)
5. 🧱 [DTOs](#dtos)
6. 🌊 [Streams API](#streams-api)
    - 6.1 [ProblemStreamInt — numeric stream exercises](#problem-stream-int)
    - 6.2 [ProblemStreamString — string and collection stream exercises](#problem-stream-string)
    - 6.3 [Other stream and concurrency programs](#other-stream-programs)
7. 🧩 [Interview problems](#interview-problems)
    - 7.1 [Standalone problems](#standalone-problems)
    - 7.2 [CompetitiveProblems — Blind-75-style collection](#competitive-problems)
8. 🏗️ [Design patterns](#design-patterns)
9. 📝 [Scratch pad](#scratch-pad)

<a id="overview"></a>
## <span style="color:hsl(47,80%,50%)">1. 📖 <a name="h-01-overview"><img src="images/icons/heading/README/01-overview.svg" height="36" align="middle" alt="Overview"></a></span>

A practice project for Java coding problems: Streams API exercises, interview problems (including most
of the well-known "Blind 75" list), two singletons and a deadlock demo.

Every exercise is a JUnit test. It solves one problem in a few lines and asserts the answer, so you can
read the solution, change it, and see at once whether it still works. That is also why all the code is
in `src/test/java`. The [`learning`](https://github.com/himnay/learning) notes explain the topics and
link here for running code.

<img src="images/tables/README/overview.webp" width="700" alt="Table: Overview (Java, Tests, Helpers, Reports)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Overview -->
| Concern | Choice                                                                                              |
|---------|-----------------------------------------------------------------------------------------------------|
| Java    | 27, inherited from the `super-pom` 1.2.2 parent's `java.version`, so `maven.compiler.release` is 27 |
| Tests   | JUnit 6 and AssertJ, from `spring-boot-starter-test` (Spring Boot 4.1.2)                            |
| Helpers | Lombok 1.18.48 (provided) and `commons-lang3`                                                       |
| Reports | Allure 2 and a test knowledge graph: see [Test reports](#test-reports)                              |

</details>

<a id="build-and-run"></a>
## <span style="color:hsl(185,80%,58%)">2. 🚀 <a name="h-02-build-and-run"><img src="images/icons/heading/README/02-build-and-run.svg" height="36" align="middle" alt="Build and run"></a></span>

<a id="prerequisites"></a>
### <span style="color:hsl(322,80%,58%)">2.1 Prerequisites</span>

JDK 27 and Maven 3.9+. The parent POM `com.org.llm:super-pom` and the `learning-bom` it imports are not on Maven Central, so install both once from their own repositories:

```bash
git clone https://github.com/himnay/learning-bom && (cd learning-bom && mvn -N install)
git clone https://github.com/himnay/super-pom && (cd super-pom && mvn -N install)
```

<a id="running-the-tests"></a>
### <span style="color:hsl(100,80%,58%)">2.2 Running the tests</span>

```bash
mvn test                                       # every exercise, from the repo root
mvn test -Dtest=CompetitiveProblems            # one class
mvn test -Dtest='CompetitiveProblems#twoSum'   # one test method
```

The exercises are named after the problem they solve (`Problem*`, `CompetitiveProblems`), not
`*Test`, so the pom adds those names to Surefire's includes. Without that, Surefire's default
patterns would skip them. From the IDE, they run like any other JUnit test. Every exercise asserts
its result, so a broken solution fails the build. `mvn verify` is what CI runs.

Two classes have a `main()` instead of tests: `ProgramDeadLock` ([6.3](#other-stream-programs)) and
`ScrapPad` ([9](#scratch-pad)). The build compiles them, and you run them from the IDE.

<a id="continuous-integration"></a>
### <span style="color:hsl(237,80%,58%)">2.3 Continuous integration</span>

[GitHub Actions](.github/workflows/ci.yml) runs on every push and pull request to `main`:

1. It checks out `learning-bom` and `super-pom` and installs them, since they are not on Maven
   Central.
2. It runs `mvn verify` on Azul Zulu 27.
3. It builds the Allure report and uploads it, with the knowledge graph, as the run's `test-reports`
   artifact. This step runs even when a test fails.

<a id="test-reports"></a>
## <span style="color:hsl(15,80%,58%)">3. 📊 <a name="h-03-test-reports"><img src="images/icons/heading/README/03-test-reports.svg" height="36" align="middle" alt="Test reports"></a></span>

Every test run feeds two reports. Each is a single self-contained HTML file that opens straight from
the file system, and CI uploads both as the `test-reports` artifact of every run.

<img src="images/tables/README/test-reports.webp" width="700" alt="Table: Test reports (Test knowledge graph, Allure report)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Test reports -->
| Report               | Produced by                              | Open                                         |
|----------------------|------------------------------------------|----------------------------------------------|
| Test knowledge graph | `mvn test`, or any test run from the IDE | `target/test-graph/index.html`               |
| Allure report        | `mvn test`, then `mvn allure:report`     | `target/site/allure-maven-plugin/index.html` |

</details>

<a id="test-knowledge-graph"></a>
### <span style="color:hsl(152,80%,58%)">3.1 Test knowledge graph</span>

A graph of packages → classes → tests, plus the classes each test class uses (the DTOs). Each package
has its own colour, which its classes share. A test's circle shows its last result instead: green
passed, red failed, amber skipped, grey not run. Clicking a node opens a panel:

- ***test***: its description (the `@DisplayName`), its result with the duration (and the stack trace
  of a failure), and its source code;
- ***class***: a table of its tests with descriptions and results, the classes it uses or is used by,
  and its source;
- ***package*** and ***project***: counts, with the failed tests listed first.

The legend chips are the packages: clicking one shows or hides that package with its classes and
tests. Search matches descriptions, method names and class names. Every test and class links to its
source on GitHub and in VS Code.

[`KnowledgeGraphListener`](src/test/java/com/org/learning/report/KnowledgeGraphListener.java) writes the
page. It is a JUnit Platform `TestExecutionListener`, registered in
[`META-INF/services`](src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener)
the same way the Allure adapter hooks in, so no test needs extra code. A test without `@DisplayName`
is described by the comment above it, or else by its method name. `-Dtest.graph.enabled=false` turns
the page off.

Open `target/test-graph/index.html`, for example from the `[test-graph] file:///…` line that
`mvn test` prints. `src/test/resources/test-graph/template.html` is only the empty template the
listener fills in.

<a id="allure-report"></a>
### <span style="color:hsl(290,80%,58%)">3.2 Allure report</span>

The report is [Allure 2](https://github.com/allure-framework/allure2). The `allure-jupiter` adapter
(allure-java 3.0.0) records every test into `target/allure-results`, and the `allure-maven` plugin
(3.1.0, set to report version 2.46.1) builds the report from those results:

```bash
mvn test            # runs the tests and writes target/allure-results
mvn allure:report   # builds target/site/allure-maven-plugin/index.html (a single file)
mvn allure:serve    # builds the report into a temporary folder and opens it in the browser
```

Each test's `@DisplayName` becomes its name in the report. On first use the plugin downloads the Allure
2 command line into `.allure/`, which git ignores.

<a id="project-layout"></a>
## <span style="color:hsl(67,80%,50%)">4. 🗂️ <a name="h-04-project-layout"><img src="images/icons/heading/README/04-project-layout.svg" height="36" align="middle" alt="Project layout"></a></span>

```
src/test/java/
├── ScrapPad.java                          # scratch area for quick experiments
└── com/org/learning/
    ├── core/stream/                       # Java Streams API practice
    │   └── thread/singleton/              # singleton design-pattern variants
    ├── dto/                               # shared records/enums used by exercises
    ├── problems/                          # interview & competitive problems
    └── report/                            # test knowledge graph (a JUnit Platform listener)
src/test/resources/
├── META-INF/services/                     # registers the knowledge graph listener
├── allure.properties                      # where Allure writes its results
└── test-graph/template.html               # the knowledge graph page
```

<a id="dtos"></a>
## <span style="color:hsl(205,80%,58%)">5. 🧱 <a name="h-05-dtos"><img src="images/icons/heading/README/05-dtos.svg" height="36" align="middle" alt="DTOs"></a></span>

**Package:** [`com/org/learning/dto`](src/test/java/com/org/learning/dto)

<img src="images/tables/README/dtos.webp" width="700" alt="Table: DTOs (Employee, Student, City)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: DTOs -->
| Type                                                           | Description                                                                                           |
|----------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|
| [`Employee`](src/test/java/com/org/learning/dto/Employee.java) | Record with compact-constructor validation (name/age/salary) plus delegating convenience constructors |
| [`Student`](src/test/java/com/org/learning/dto/Student.java)   | Simple record of `name` + `City`                                                                      |
| [`City`](src/test/java/com/org/learning/dto/City.java)         | Enum: DUBLIN, GALWAY, LIMERICK, CORK                                                                  |

</details>

[`EmployeeTest`](src/test/java/com/org/learning/dto/EmployeeTest.java) covers the record's validation and its convenience constructors.

<a id="streams-api"></a>
## <span style="color:hsl(342,80%,58%)">6. 🌊 <a name="h-06-streams-api"><img src="images/icons/heading/README/06-streams-api.svg" height="36" align="middle" alt="Streams API"></a></span>

**Package:** [`com/org/learning/core/stream`](src/test/java/com/org/learning/core/stream)

<a id="problem-stream-int"></a>
### <span style="color:hsl(120,80%,58%)">6.1 ProblemStreamInt — numeric stream exercises</span>

**Class:** [`ProblemStreamInt`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java)

<img src="images/tables/README/problemstreamint-numeric-stream-exercises.webp" width="700" alt="Table: ProblemStreamInt — numeric stream exercises (Double the even numbers, Min / max of a list, Min / max via reduce, Sum of numbers, Find duplicates, Find missing number in a list, Generate even / odd numbers, …)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: ProblemStreamInt — numeric stream exercises -->
| Exercise                                   | Test                                                                                                    |
|--------------------------------------------|---------------------------------------------------------------------------------------------------------|
| Double the even numbers                    | [`evenNumber`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L17)                    |
| Min / max of a list                        | [`minMaxNumber`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L29)                  |
| Min / max via `reduce`                     | [`minMaxNumberUsingReduce`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L47)       |
| Sum of numbers                             | [`sumNumber`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L66)                     |
| Find duplicates                            | [`findDuplicateNumbers`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L99)          |
| Find missing number in a list              | [`findMissingNoInAList`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L112)         |
| Generate even / odd numbers                | [`generateEvenOddNumbers`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L132)       |
| Second smallest / largest                  | [`secondSmallestLargest`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L151)        |
| Reverse a list, sort it                    | [`reverseArrayOfInt`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L172)            |
| Longest / shortest word                    | [`longAndShortWord`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L187)             |
| Count even vs odd                          | [`countEvenOddNumbers`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L203)          |
| Flatten nested lists, top 3 distinct, desc | [`flattenAndDistinctDescending`](src/test/java/com/org/learning/core/stream/ProblemStreamInt.java#L221) |

</details>

<a id="problem-stream-string"></a>
### <span style="color:hsl(257,80%,58%)">6.2 ProblemStreamString — string and collection stream exercises</span>

**Class:** [`ProblemStreamString`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java)

<img src="images/tables/README/problemstreamstring-string-and-collection-stream-e.webp" width="671" alt="Table: ProblemStreamString — string and collection stream exercises (Character occurrence count, Filter out null and blank, Map to upper case, Remove duplicates, Merge lists and de-duplicate, Longest word in a list, …)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: ProblemStreamString — string and collection stream exercises -->
| Exercise                                        | Test                                                                                                                    |
|-------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------|
| Character occurrence count                      | [`occurrenceNumber`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L22)                           |
| Filter out null and blank                       | [`filterNonNullString`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L32)                        |
| Map to upper case                               | [`upperCase`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L43)                                  |
| Remove duplicates                               | [`removeDup`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L54)                                  |
| Merge lists and de-duplicate                    | [`mergeListAndDeDup`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L65)                          |
| Longest word in a list                          | [`longestWord`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L86)                                |
| Reverse then sort strings                       | [`reverseAndSortString`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L98)                       |
| Append the 1s of a list                         | [`mergeList`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L111)                                 |
| Move all 1s to the end                          | [`moveAllOneToEnd`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L126)                           |
| Reverse a string                                | [`stringReverse`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L136)                             |
| Sort strings (asc / desc)                       | [`sortStrings`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L147)                               |
| Word occurrence count                           | [`occurrenceOfWord`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L171)                          |
| Common words between lists                      | [`commonWord`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L181)                                |
| Extract digits from alphanumeric string and sum | [`filterNumbersFromAlphaNumericStringAndSum`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L195) |
| Character with minimum occurrence               | [`countMinOccurrence`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L208)                        |
| Find longest string                             | [`findLongestString`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L223)                         |
| Length of last word in a sentence               | [`lengthOfLastWordInASentence`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L240)               |
| Split a string                                  | [`stringSplit`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L252)                               |
| Does a word repeat a letter?                    | [`uniqueCharacters`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L262)                          |
| Second highest salary                           | [`secondHighestSalary`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L290)                       |
| Partition into odd / even                       | [`partitionOddEven`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L310)                          |
| Students of one city, sorted                    | [`findEmployeeBasedOnLocation`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L321)               |
| Count and sort by frequency                     | [`countSortFrequency`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L352)                        |
| Names per city, comma-joine                     | [`groupSeparateAndSort`](src/test/java/com/org/learning/core/stream/ProblemStreamString.java#L372)                      |

</details>

<a id="other-stream-programs"></a>
### <span style="color:hsl(35,80%,58%)">6.3 Other stream and concurrency programs</span>

<img src="images/tables/README/other-stream-and-concurrency-programs.webp" width="700" alt="Table: Other stream and concurrency programs (ProblemStreamBOFA, ProblemStreamFindNonRepeat, ProgramDeadLock)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Other stream and concurrency programs -->
| Class                                                                                                      | Description                                                                                                                                                                    |
|------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| [`ProblemStreamBOFA`](src/test/java/com/org/learning/core/stream/ProblemStreamBOFA.java)                   | Employee-dataset exercise (interview style): lowest and highest salary overall and per department, total and average per department in parallel, and a split at a salary limit |
| [`ProblemStreamFindNonRepeat`](src/test/java/com/org/learning/core/stream/ProblemStreamFindNonRepeat.java) | First non-repeating character using `groupingBy` into a `LinkedHashMap`, which keeps the order of first appearance                                                             |
| [`ProgramDeadLock`](src/test/java/com/org/learning/core/stream/ProgramDeadLock.java)                       | Demo with `main()`: two threads take two `ReentrantLock`s in opposite order, and `tryLock` with a time limit keeps them from waiting forever                                   |

</details>

<a id="interview-problems"></a>
## <span style="color:hsl(172,80%,58%)">7. 🧩 <a name="h-07-interview-problems"><img src="images/icons/heading/README/07-interview-problems.svg" height="36" align="middle" alt="Interview problems"></a></span>

**Package:** [`com/org/learning/problems`](src/test/java/com/org/learning/problems)

<a id="standalone-problems"></a>
### <span style="color:hsl(310,80%,58%)">7.1 Standalone problems</span>

<img src="images/tables/README/standalone-problems.webp" width="700" alt="Table: Standalone problems (String rotation check (is s2 a rotation of s1?), Best time to buy/sell stock)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Standalone problems -->
| Problem                                             | Test                                                                                                                |
|-----------------------------------------------------|---------------------------------------------------------------------------------------------------------------------|
| String rotation check (is `s2` a rotation of `s1`?) | [`ProblemRotationCheck.stringRotationCheck`](src/test/java/com/org/learning/problems/ProblemRotationCheck.java#L11) |
| Best time to buy/sell stock                         | [`ProblemBuySellStock.buySellStock`](src/test/java/com/org/learning/problems/ProblemBuySellStock.java#L14)          |

</details>

<a id="competitive-problems"></a>
### <span style="color:hsl(87,80%,58%)">7.2 CompetitiveProblems — Blind-75-style collection</span>

**Class:** [`CompetitiveProblems`](src/test/java/com/org/learning/problems/CompetitiveProblems.java)

One JUnit test per problem, organized below by category. Helper data structures defined at the top of the class: [`ListNode`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L12), [`TreeNode`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L21), [`GraphNode`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L31), [`Trie`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L45), [`WordDictionary`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L73), [`MedianFinder`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L98), [`Codec`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L115).

**Categories:** [Array](#cp-array) · [Binary / bit manipulation](#cp-binary) · [Dynamic programming](#cp-dynamic-programming) · [Graph](#cp-graph) · [Interval](#cp-interval) · [Linked list](#cp-linked-list) · [Matrix](#cp-matrix) · [String](#cp-string) · [Tree](#cp-tree) · [Heap](#cp-heap) · [Misc](#cp-misc)

<a id="cp-array"></a>
#### <span style="color:hsl(225,80%,58%)">Array</span>

<img src="images/tables/README/array.webp" width="700" alt="Table: Array (Two Sum, Best Time to Buy and Sell Stock, Contains Duplicate, Product of Array Except Self, Maximum Subarray, Maximum Product Subarray, Find Minimum in Rotated Sorted Array, Search in Rotated Sorted …)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Array -->
| Problem                              | Test                                                                                                       |
|--------------------------------------|------------------------------------------------------------------------------------------------------------|
| Two Sum                              | [`twoSum`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L154)                          |
| Best Time to Buy and Sell Stock      | [`bestTimeToBuyAndSellStock`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L172)       |
| Contains Duplicate                   | [`containsDuplicate`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L185)               |
| Product of Array Except Self         | [`productOfArrayExceptSelf`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L199)        |
| Maximum Subarray                     | [`maximumSubarray`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L217)                 |
| Maximum Product Subarray             | [`maximumProductSubarray`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L230)          |
| Find Minimum in Rotated Sorted Array | [`findMinimumInRotatedSortedArray`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L244) |
| Search in Rotated Sorted Array       | [`searchInRotatedSortedArray`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L262)      |
| 3Sum                                 | [`threeSum`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L284)                        |
| Container With Most Water            | [`containerWithMostWater`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L307)          |

</details>

<a id="cp-binary"></a>
#### <span style="color:hsl(2,80%,58%)">Binary / bit manipulation</span>

<img src="images/tables/README/binary-bit-manipulation.webp" width="700" alt="Table: Binary / bit manipulation (Sum of Two Integers (no +), Number of 1 Bits, Counting Bits, Missing Number, Reverse Bits)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Binary / bit manipulation -->
| Problem                      | Test                                                                                        |
|------------------------------|---------------------------------------------------------------------------------------------|
| Sum of Two Integers (no `+`) | [`sumOfTwoIntegers`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L320) |
| Number of 1 Bits             | [`numberOf1Bits`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L332)    |
| Counting Bits                | [`countingBits`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L343)     |
| Missing Number               | [`missingNumber`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L356)    |
| Reverse Bits                 | [`reverseBits`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L365)      |

</details>

<a id="cp-dynamic-programming"></a>
#### <span style="color:hsl(140,80%,58%)">Dynamic programming</span>

<img src="images/tables/README/dynamic-programming.webp" width="700" alt="Table: Dynamic programming (Climbing Stairs, Coin Change, Longest Increasing Subsequence, Longest Common Subsequence, Word Break, Combination Sum, House Robber, House Robber II, Decode Ways, Unique Paths, Jump Game)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Dynamic programming -->
| Problem                        | Test                                                                                                    |
|--------------------------------|---------------------------------------------------------------------------------------------------------|
| Climbing Stairs                | [`climbingStairs`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L378)               |
| Coin Change                    | [`coinChange`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L391)                   |
| Longest Increasing Subsequence | [`longestIncreasingSubsequence`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L405) |
| Longest Common Subsequence     | [`longestCommonSubsequence`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L426)     |
| Word Break                     | [`wordBreak`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L440)                    |
| Combination Sum                | [`combinationSum`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L458)               |
| House Robber                   | [`houseRobber`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L480)                  |
| House Robber II                | [`houseRobberII`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L493)                |
| Decode Ways                    | [`decodeWays`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L512)                   |
| Unique Paths                   | [`uniquePaths`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L527)                  |
| Jump Game                      | [`jumpGame`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L542)                     |

</details>

<a id="cp-graph"></a>
#### <span style="color:hsl(277,80%,58%)">Graph</span>

<img src="images/tables/README/graph.webp" width="700" alt="Table: Graph (Clone Graph, Course Schedule, Pacific Atlantic Water Flow, Number of Islands, Longest Consecutive Sequence, Alien Dictionary, Graph Valid Tree, Number of Connected Components)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Graph -->
| Problem                        | Test                                                                                                   |
|--------------------------------|--------------------------------------------------------------------------------------------------------|
| Clone Graph                    | [`cloneGraph`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L551)                  |
| Course Schedule                | [`courseSchedule`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L574)              |
| Pacific Atlantic Water Flow    | [`pacificAtlanticWaterFlow`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L599)    |
| Number of Islands              | [`numberOfIslands`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L627)             |
| Longest Consecutive Sequence   | [`longestConsecutiveSequence`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L652)  |
| Alien Dictionary               | [`alienDictionary`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L669)             |
| Graph Valid Tree               | [`graphValidTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L707)              |
| Number of Connected Components | [`numberOfConnectedComponents`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L737) |

</details>

<a id="cp-interval"></a>
#### <span style="color:hsl(55,80%,50%)">Interval</span>

<img src="images/tables/README/interval.webp" width="700" alt="Table: Interval (Insert Interval, Merge Intervals, Non-overlapping Intervals, Meeting Rooms, Meeting Rooms II)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Interval -->
| Problem                   | Test                                                                                               |
|---------------------------|----------------------------------------------------------------------------------------------------|
| Insert Interval           | [`insertInterval`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L764)          |
| Merge Intervals           | [`mergeIntervals`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L782)          |
| Non-overlapping Intervals | [`nonOverlappingIntervals`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L800) |
| Meeting Rooms             | [`meetingRooms`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L813)            |
| Meeting Rooms II          | [`meetingRoomsII`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L823)          |

</details>

<a id="cp-linked-list"></a>
#### <span style="color:hsl(192,80%,58%)">Linked list</span>

<img src="images/tables/README/linked-list.webp" width="700" alt="Table: Linked list (Reverse a Linked List, Detect Cycle in a Linked List, Merge Two Sorted Lists, Merge K Sorted Lists, Remove Nth Node From End of List, Reorder List)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Linked list -->
| Problem                          | Test                                                                                                  |
|----------------------------------|-------------------------------------------------------------------------------------------------------|
| Reverse a Linked List            | [`reverseALinkedList`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L836)         |
| Detect Cycle in a Linked List    | [`detectCycleInALinkedList`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L850)   |
| Merge Two Sorted Lists           | [`mergeTwoSortedLists`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L871)        |
| Merge K Sorted Lists             | [`mergeKSortedLists`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L893)          |
| Remove Nth Node From End of List | [`removeNthNodeFromEndOfList`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L906) |
| Reorder List                     | [`reorderList`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L922)                |

</details>

<a id="cp-matrix"></a>
#### <span style="color:hsl(330,80%,58%)">Matrix</span>

<img src="images/tables/README/matrix.webp" width="700" alt="Table: Matrix (Set Matrix Zeroes, Spiral Matrix, Rotate Image, Word Search)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Matrix -->
| Problem           | Test                                                                                       |
|-------------------|--------------------------------------------------------------------------------------------|
| Set Matrix Zeroes | [`setMatrixZeroes`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L952) |
| Spiral Matrix     | [`spiralMatrix`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L978)    |
| Rotate Image      | [`rotateImage`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L998)     |
| Word Search       | [`wordSearch`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1020)     |

</details>

<a id="cp-string"></a>
#### <span style="color:hsl(107,80%,58%)">String</span>

<img src="images/tables/README/string.webp" width="700" alt="Table: String (Longest Substring Without Repeating Characters, Longest Repeating Character Replacement, Minimum Window Substring, Valid Anagram, Group Anagrams, Valid Parentheses, Valid Palindrome, Longest …)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: String -->
| Problem                                        | Test                                                                                                                   |
|------------------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| Longest Substring Without Repeating Characters | [`longestSubstringWithoutRepeatingCharacters`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1043) |
| Longest Repeating Character Replacement        | [`longestRepeatingCharacterReplacement`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1057)       |
| Minimum Window Substring                       | [`minimumWindowSubstring`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1072)                     |
| Valid Anagram                                  | [`validAnagram`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1100)                               |
| Group Anagrams                                 | [`groupAnagrams`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1112)                              |
| Valid Parentheses                              | [`validParentheses`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1126)                           |
| Valid Palindrome                               | [`validPalindrome`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1140)                            |
| Longest Palindromic Substring                  | [`longestPalindromicSubstring`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1159)                |
| Palindromic Substrings                         | [`palindromicSubstrings`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1181)                      |
| Encode and Decode Strings                      | [`encodeAndDecodeStrings`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1203)                     |

</details>

<a id="cp-tree"></a>
#### <span style="color:hsl(245,80%,58%)">Tree</span>

<img src="images/tables/README/tree.webp" width="860" alt="Table: Tree (Maximum Depth of Binary Tree, Same Tree, Invert / Flip Binary Tree, Binary Tree Maximum Path Sum, Binary Tree Level Order Traversal, Serialize and Deserialize Binary Tree, Subtree of Another Tree, …)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Tree -->
| Problem                                         | Test                                                                                                                           |
|-------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------|
| Maximum Depth of Binary Tree                    | [`maximumDepthOfBinaryTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1211)                           |
| Same Tree                                       | [`sameTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1227)                                           |
| Invert / Flip Binary Tree                       | [`invertFlipBinaryTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1245)                               |
| Binary Tree Maximum Path Sum                    | [`binaryTreeMaximumPathSum`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1268)                           |
| Binary Tree Level Order Traversal               | [`binaryTreeLevelOrderTraversal`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1289)                      |
| Serialize and Deserialize Binary Tree           | [`serializeAndDeserializeBinaryTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1314)                  |
| Subtree of Another Tree                         | [`subtreeOfAnotherTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1369)                               |
| Construct Binary Tree from Preorder and Inorder | [`constructBinaryTreeFromPreorderAndInorderTraversal`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1390) |
| Validate Binary Search Tree                     | [`validateBinarySearchTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1415)                           |
| Kth Smallest Element in a BST                   | [`kthSmallestElementInABST`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1430)                           |
| Lowest Common Ancestor of BST                   | [`lowestCommonAncestorOfBST`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1452)                          |
| Implement Trie (Prefix Tree)                    | [`implementTriePrefixTree`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1470)                            |
| Add and Search Word                             | [`addAndSearchWord`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1480)                                   |
| Word Search II                                  | [`wordSearchII`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1493)                                       |

</details>

<a id="cp-heap"></a>
#### <span style="color:hsl(22,80%,58%)">Heap</span>

<img src="images/tables/README/heap.webp" width="700" alt="Table: Heap (Merge K Sorted Lists (heap), Top K Frequent Elements, Find Median from Data Stream, Find Kth Largest Element)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Heap -->
| Problem                      | Test                                                                                                   |
|------------------------------|--------------------------------------------------------------------------------------------------------|
| Merge K Sorted Lists (heap)  | [`mergeKSortedListsUsingHeap`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1525) |
| Top K Frequent Elements      | [`topKFrequentElements`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1541)       |
| Find Median from Data Stream | [`findMedianFromDataStream`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1557)   |
| Find Kth Largest Element     | [`findKthLargestElement`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1568)      |

</details>

<a id="cp-misc"></a>
#### <span style="color:hsl(160,80%,58%)">Misc</span>

<img src="images/tables/README/misc.webp" width="700" alt="Table: Misc (Swap Two Numbers (multiple approaches), String Anagrams, Two Sum (variant), Rotate Array)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Misc -->
| Problem                                | Test                                                                                       |
|----------------------------------------|--------------------------------------------------------------------------------------------|
| Swap Two Numbers (multiple approaches) | [`swapTwoNumbers`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1585) |
| String Anagrams                        | [`stringAnagrams`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1637) |
| Two Sum (variant)                      | [`twoSumProblem`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1648)  |
| Rotate Array                           | [`rotateArray`](src/test/java/com/org/learning/problems/CompetitiveProblems.java#L1690)    |

</details>

<a id="design-patterns"></a>
## <span style="color:hsl(297,80%,58%)">8. 🏗️ <a name="h-08-design-patterns"><img src="images/icons/heading/README/08-design-patterns.svg" height="36" align="middle" alt="Design patterns"></a></span>

**Package:** [`com/org/learning/core/stream/thread/singleton`](src/test/java/com/org/learning/core/stream/thread/singleton)

<img src="images/tables/README/design-patterns.webp" width="700" alt="Table: Design patterns (ProblemSingleton, ProblemSingletonEnum)">

<details><summary>Table as text (to search, copy and use the links)</summary>

<!-- title: Design patterns -->
| Class                                                                                                           | Description                                                                                                                                        |
|-----------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| [`ProblemSingleton`](src/test/java/com/org/learning/core/stream/thread/singleton/ProblemSingleton.java)         | Lazy singleton with double-checked locking. It refuses cloning, returns itself on deserialization, and refuses reflection once the instance exists |
| [`ProblemSingletonEnum`](src/test/java/com/org/learning/core/stream/thread/singleton/ProblemSingletonEnum.java) | Enum-based singleton (the one *Effective Java* recommends). The JVM itself rules out a second instance, so it needs none of that code              |

</details>

[`ProblemSingletonTest`](src/test/java/com/org/learning/core/stream/thread/singleton/ProblemSingletonTest.java) checks both.

<a id="scratch-pad"></a>
## <span style="color:hsl(75,80%,50%)">9. 📝 <a name="h-09-scratch-pad"><img src="images/icons/heading/README/09-scratch-pad.svg" height="36" align="middle" alt="Scratch pad"></a></span>

[`ScrapPad`](src/test/java/ScrapPad.java) (default package) — quick experiments with a `main()`: average, upper case, odd numbers, duplicates, filtering and sorting.

---
*The links above point to line numbers. They were correct when this was written, and move when a file is edited.*
