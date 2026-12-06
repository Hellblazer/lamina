// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.sun.source.tree.ArrayAccessTree;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.CompoundAssignmentTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.UnaryTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * RDR-094 Step 2: the ListParse* tests split by one rule, applied here in code. A test stays legacy-only if
 * its code
 * <ol>
 *   <li>reads W or M through any accessor ({@code w()}, {@code m()}, {@code weight}, {@code memory(j, i)} of
 *       {@link ListParseMaskingField}),</li>
 *   <li>writes state into the legacy arrays (an element store, {@code System.arraycopy} destination or
 *       {@code Arrays.fill} target that is an {@code x()}, {@code y()}, {@code c()}, {@code w()} or {@code m()}
 *       array of a legacy class, directly or through a local that holds one),</li>
 *   <li>calls {@link ListParseSerialRecall} or {@link ListParseMotorMemory} (any member), or</li>
 *   <li>calls anything outside the subject surface ({@link ListParseSubject}): a legacy member other than
 *       circuit construction (a field or working memory is construction only as an argument of
 *       {@code new ListParseCircuit}), circuit {@code step}/{@code reset}, the population reads, the
 *       description values and the parameters.</li>
 * </ol>
 * "Its code" is the test method and, transitively, every method or constructor it calls that is declared in
 * these sources, and the initializers of and assignments to every variable it reads. Every other test moves,
 * provided the legacy run leaves W and M bit-identical ({@link ListParseSubject.WeightsUnchanged}, checked
 * after each moved test). A test whose legacy run moves a weight stays legacy-only; {@link #HARNESS_KEPT} lists
 * them and {@link #harnessKeptRunsMoveTheWeights} shows the weights move.
 *
 * <p>A moved test is one that takes an {@link Impl}; its code must reach no legacy or recall member. A
 * legacy-only test must trip a rule or be harness-kept. The per-class counts must equal those in each class's
 * javadoc and in the RDR's Step 2 table, and the total moved must be positive.
 */
class ListParseSplitTest {

    static final Path DIR = Path.of("src/test/java/com/hellblazer/lamina/dynamics");
    static final Path RDR = Path.of("docs/rdr/RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md");
    static final List<String> CLASSES = List.of("ListParseCircuitTest", "ListParseClosedLoopTest",
                                                "ListParseExperimentSmokeTest", "ListParseFigure13Test",
                                                "ListParseMaskingFieldSolverTest", "ListParseMotorMemorySolverTest",
                                                "ListParseNormalizationProbeTest", "ListParseSelectivityTest",
                                                "ListParseSerialRecallSolverTest");

    /** Legacy-only because the legacy run moves W or M; each is run in {@link #harnessKeptRunsMoveTheWeights}. */
    static final Set<String> HARNESS_KEPT = Set.of("ListParseFigure13Test#selfExclusion_pinned");

    enum Reason { READS_WEIGHTS, WRITES_STATE, CALLS_RECALL, OUTSIDE_SURFACE }

    record Verdict(String cls, String method, boolean moved, EnumSet<Reason> reasons, Set<String> evidence) {
        String key() { return cls + "#" + method; }
    }

    private static final String PKG = "com.hellblazer.lamina.dynamics.";
    private static final String CIRCUIT = PKG + "ListParseCircuit";
    private static final String MEMORY = PKG + "ListParseWorkingMemory";
    private static final String FIELD = PKG + "ListParseMaskingField";
    private static final String PARAMS = FIELD + ".Params";
    private static final Set<String> LEGACY = Set.of(CIRCUIT, MEMORY, FIELD, PARAMS);
    private static final Set<String> RECALL = Set.of(PKG + "ListParseSerialRecall", PKG + "ListParseMotorMemory");
    private static final Set<String> ARRAYS = Set.of("x", "y", "c", "w", "m");
    private static final Map<String, Set<String>> SURFACE =
        Map.of(CIRCUIT, Set.of("<init>", "of", "prefixes", "step", "reset", "memory", "field", "topDownFeedback"),
               MEMORY, Set.of("x", "y", "reset", "getCapacity", "getE", "getF", "getB"),
               FIELD, Set.of("c", "reset", "chunkSize", "overlap", "denominator", "params", "getChunkCount",
                             "getItemCount"),
               // what ListParseParams can say: no learning, all-items surround, f2 rectification or split W/M init
               PARAMS, Set.of("published", "withSelfInhibition", "withInputFromLayer6", "decay", "excitationGain",
                              "normalizer", "selfExcitation", "inhibitionGain", "f1Half", "wInit", "mInit",
                              "rectifyF1", "selfInhibition", "inputFromLayer6"));
    /** Project code a moved test may call without its source being parsed: the subject and the kit. */
    private static final List<String> UNPARSED_ALLOWED = List.of(PKG + "ListParseSubject",
                                                                 "com.hellblazer.lamina.cortical.listparse.");
    private static final Pattern COUNTS = Pattern.compile(
        "Tests moved to \\{@link ListParseSubject}: (\\d+); legacy-only: (\\d+)\\.");

    private static Map<String, Verdict> verdicts;
    private static Set<String> extended;

    @BeforeAll
    static void classify() throws IOException {
        var files = new ArrayList<Path>();
        for (String c : CLASSES) files.add(DIR.resolve(c + ".java"));
        var classifier = new Classifier();
        verdicts = classifier.run(files);
        extended = classifier.extended;
    }

    /**
     * Each rule fires on a fixture written to trip it, by each route a reader could miss (element stores, a
     * list, arraycopy, fill, ++); a moved test's legacy reach is seen through a lambda, a method reference, a
     * field initializer, a field or list set in {@code @BeforeEach}, a static import and an overload; a moved
     * test that ignores its {@link Impl} or calls unparsed project code is caught; surface-only code trips nothing.
     */
    @Test
    void eachRuleFiresOnItsFixture(@TempDir Path tmp) throws IOException {
        Path src = tmp.resolve("ListParseSplitFixture.java");
        Files.copy(Path.of("src/test/resources/com/hellblazer/lamina/dynamics/ListParseSplitFixture.java.txt"), src);
        var classifier = new Classifier();
        var v = classifier.run(List.of(src));
        String f = "ListParseSplitFixture#";
        assertEquals(23, v.size(), v.keySet().toString());
        var expected = new LinkedHashMap<String, EnumSet<Reason>>();
        expected.put("readsWeights", EnumSet.of(Reason.READS_WEIGHTS));
        expected.put("callsRecall", EnumSet.of(Reason.CALLS_RECALL));
        expected.put("stepsAFieldAlone", EnumSet.of(Reason.OUTSIDE_SURFACE));
        expected.put("usesALegacyOnlyOption", EnumSet.of(Reason.OUTSIDE_SURFACE));
        for (String w : List.of("writesStateThroughALocal", "writesStateByArraycopy", "writesStateByFill",
                                "writesStateByIncrement", "writesStateThroughAnElementStore",
                                "writesStateThroughAList")) {
            expected.put(w, EnumSet.of(Reason.WRITES_STATE));
        }
        expected.put("onTheSurface", EnumSet.noneOf(Reason.class));
        for (var e : expected.entrySet()) {
            assertFalse(v.get(f + e.getKey()).moved(), e.getKey());
            assertEquals(e.getValue(), v.get(f + e.getKey()).reasons(), e.getKey() + " " + v.get(f + e.getKey()));
        }
        for (String m : List.of("movedButReachesLegacy", "movedReachesLegacyInALambda",
                                "movedReachesLegacyByAMethodReference", "movedReadsAFieldInitializer",
                                "movedReadsAFieldSetInBeforeEach", "movedReadsAListFilledInBeforeEach",
                                "movedReachesLegacyByStaticImport", "movedCallsTheLegacyOverload",
                                "movedIgnoresItsImpl", "movedCallsAnUnparsedProjectClass")) {
            assertTrue(v.get(f + m).moved(), m);
            assertFalse(v.get(f + m).evidence().isEmpty(), m + " reaches nothing the classifier sees");
        }
        assertTrue(v.get(f + "movedIgnoresItsImpl").evidence().contains("Impl parameter unread"));
        assertTrue(v.get(f + "movedCallsAnUnparsedProjectClass").evidence().stream()
                    .anyMatch(e -> e.startsWith("unparsed ")), v.get(f + "movedCallsAnUnparsedProjectClass").toString());
        for (String m : List.of("movedClean", "movedCallsTheCleanOverload")) {
            assertTrue(v.get(f + m).moved(), m);
            assertEquals(Set.of(), v.get(f + m).evidence(), m);
        }
        assertFalse(classifier.extended.contains("ListParseSplitFixture"), "the fixture carries no @ExtendWith");
    }

    @Test
    void everyTestIsClassified() {
        assertEquals(83, verdicts.size(), "ListParse* test methods");
        var bad = new ArrayList<String>();
        for (Verdict v : verdicts.values()) {
            System.out.println(String.format("%-60s %-12s %s %s", v.key(), v.moved() ? "moved" : "legacy-only",
                                             v.reasons(), v.evidence()));
            if (v.moved() && !v.evidence().isEmpty()) {
                bad.add(v.key() + " moved but reaches " + v.evidence());
            }
            if (!v.moved() && v.reasons().isEmpty() && !HARNESS_KEPT.contains(v.key())) {
                bad.add(v.key() + " trips no rule: it moves");
            }
            if (HARNESS_KEPT.contains(v.key()) && (v.moved() || !v.reasons().isEmpty())) {
                bad.add(v.key() + " is listed as harness-kept but is " + (v.moved() ? "moved" : v.reasons()));
            }
        }
        for (String k : HARNESS_KEPT) {
            if (!verdicts.containsKey(k)) bad.add(k + " is listed as harness-kept but does not exist");
        }
        for (Verdict v : verdicts.values()) {
            if (v.moved() && !extended.contains(v.cls())) {
                bad.add(v.cls() + " has moved tests but no @ExtendWith(ListParseSubject.WeightsUnchanged.class)");
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test
    void countsMatchTheClassJavadocAndTheRdr() throws IOException {
        String rdr = Files.readString(RDR);
        int total = 0;
        var bad = new ArrayList<String>();
        for (String cls : CLASSES) {
            long moved = verdicts.values().stream().filter(v -> v.cls().equals(cls) && v.moved()).count();
            long kept = verdicts.values().stream().filter(v -> v.cls().equals(cls) && !v.moved()).count();
            total += (int) moved;
            var m = COUNTS.matcher(Files.readString(DIR.resolve(cls + ".java")));
            if (!m.find() || Long.parseLong(m.group(1)) != moved || Long.parseLong(m.group(2)) != kept) {
                bad.add(cls + " javadoc: expected \"Tests moved to {@link ListParseSubject}: " + moved
                        + "; legacy-only: " + kept + ".\"");
            }
            if (!rdr.contains("| " + cls + " | " + moved + " | " + kept + " |")) {
                bad.add("RDR Step 2 table: expected row | " + cls + " | " + moved + " | " + kept + " |");
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
        assertTrue(total > 0, "no test moved");
    }

    /** Each harness-kept test's legacy run, as the test runs it, moves W or M. */
    @Test
    void harnessKeptRunsMoveTheWeights() {
        Map<String, java.util.function.Supplier<ListParseSubject.Legacy>> runs = Map.of(
            "ListParseFigure13Test#selfExclusion_pinned", () -> {
                var s = (ListParseSubject.Legacy) Impl.LEGACY.prefixes(
                    ListParseFigure13Test.N, ListParseParams.B, ListParseParams.published().withSelfInhibition(false));
                ListParseFigure13Test.simulate(s, ListParseFigure13Test.DT, ListParseFigure13Test.STEPS_PER_STU);
                return s;
            });
        assertEquals(HARNESS_KEPT, runs.keySet(), "every harness-kept test has its run here");
        for (var e : runs.entrySet()) {
            assertFalse(e.getValue().get().weightsUnchanged(), e.getKey() + ": the legacy run leaves W and M unchanged");
        }
    }

    /** Parses and attributes the sources, then follows each test's code. */
    static final class Classifier {
        private final Map<ExecutableElement, TreePath> methods = new HashMap<>();
        private final Map<VariableElement, List<TreePath>> writes = new HashMap<>();
        /** Qualified names of the top-level types parsed. */
        private final Set<String> parsed = new HashSet<>();
        /** Simple names of the parsed classes annotated {@code @ExtendWith(ListParseSubject.WeightsUnchanged.class)}. */
        final Set<String> extended = new HashSet<>();
        private Trees trees;

        Map<String, Verdict> run(List<Path> files) throws IOException {
            var javac = ToolProvider.getSystemJavaCompiler();
            var diagnostics = new DiagnosticCollector<JavaFileObject>();
            try (var fm = javac.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
                var cp = new ArrayList<File>();
                for (String e : System.getProperty("java.class.path").split(File.pathSeparator)) cp.add(new File(e));
                for (Class<?> c : List.of(ListParseCircuit.class, ListParseSplitTest.class, Test.class,
                                          org.junit.jupiter.params.ParameterizedTest.class, ListParseParams.class)) {
                    cp.add(new File(c.getProtectionDomain().getCodeSource().getLocation().getPath()));
                }
                fm.setLocation(StandardLocation.CLASS_PATH, cp);
                var task = (JavacTask) javac.getTask(null, fm, diagnostics, List.of("-proc:none"), null,
                                                     fm.getJavaFileObjectsFromPaths(files));
                Iterable<? extends CompilationUnitTree> units = task.parse();
                task.analyze();
                for (Diagnostic<?> d : diagnostics.getDiagnostics()) {
                    if (d.getKind() == Diagnostic.Kind.ERROR) fail("attribution: " + d);
                }
                trees = Trees.instance(task);
                for (CompilationUnitTree u : units) {
                    index(u);
                    for (Tree type : u.getTypeDecls()) {
                        if (type instanceof ClassTree c && trees.getElement(new TreePath(new TreePath(u), c))
                                                               instanceof TypeElement te) {
                            parsed.add(te.getQualifiedName().toString());
                            boolean ext = c.getModifiers().getAnnotations().stream()
                                           .anyMatch(a -> simple(a).equals("ExtendWith")
                                                          && a.getArguments().toString().contains("WeightsUnchanged"));
                            if (ext) extended.add(c.getSimpleName().toString());
                        }
                    }
                }
                var out = new LinkedHashMap<String, Verdict>();
                for (CompilationUnitTree u : units) {
                    String cls = u.getSourceFile().getName().replaceAll(".*/(\\w+)\\.java$", "$1");
                    new TreePathScanner<Void, Void>() {
                        @Override
                        public Void visitMethod(MethodTree m, Void p) {
                            if (isTest(m)) out.put(cls + "#" + m.getName(), verdict(cls, getCurrentPath()));
                            return super.visitMethod(m, p);
                        }
                    }.scan(u, null);
                }
                return out;
            }
        }

        private static boolean isTest(MethodTree m) {
            return m.getModifiers().getAnnotations().stream().map(Classifier::simple)
                    .anyMatch(n -> Set.of("Test", "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate")
                                      .contains(n));
        }

        /** An annotation's simple name, written qualified or not. */
        private static String simple(AnnotationTree a) {
            return a.getAnnotationType().toString().replaceAll(".*\\.", "");
        }

        /** Every method body, and every write (initializer or assignment) to each variable. */
        private void index(CompilationUnitTree u) {
            new TreePathScanner<Void, Void>() {
                @Override
                public Void visitMethod(MethodTree m, Void p) {
                    if (trees.getElement(getCurrentPath()) instanceof ExecutableElement e) {
                        methods.put(e, getCurrentPath());
                    }
                    return super.visitMethod(m, p);
                }

                @Override
                public Void visitVariable(VariableTree v, Void p) {
                    if (v.getInitializer() != null && trees.getElement(getCurrentPath()) instanceof VariableElement e) {
                        writes.computeIfAbsent(e, k -> new ArrayList<>())
                              .add(new TreePath(getCurrentPath(), v.getInitializer()));
                    }
                    return super.visitVariable(v, p);
                }

                /** {@code v = e} and {@code v[i]...[k] = e} both write e into v. */
                @Override
                public Void visitAssignment(AssignmentTree a, Void p) {
                    ExpressionTree target = a.getVariable();
                    while (target instanceof ArrayAccessTree aa) target = aa.getExpression();
                    if (trees.getElement(new TreePath(getCurrentPath(), target)) instanceof VariableElement e) {
                        writes.computeIfAbsent(e, k -> new ArrayList<>())
                              .add(new TreePath(getCurrentPath(), a.getExpression()));
                    }
                    return super.visitAssignment(a, p);
                }

                /**
                 * {@code v.add(e)}, {@code v.put(k, e)}, any call on a variable declared in these sources: its
                 * arguments may land in v. (A library variable such as {@code System.out} is not a container a
                 * test reads back.)
                 */
                @Override
                public Void visitMethodInvocation(MethodInvocationTree m, Void p) {
                    if (m.getMethodSelect() instanceof MemberSelectTree s
                        && trees.getElement(new TreePath(new TreePath(getCurrentPath(), s), s.getExpression()))
                           instanceof VariableElement e && trees.getPath(e) != null) {
                        for (ExpressionTree arg : m.getArguments()) {
                            writes.computeIfAbsent(e, k -> new ArrayList<>()).add(new TreePath(getCurrentPath(), arg));
                        }
                    }
                    return super.visitMethodInvocation(m, p);
                }
            }.scan(u, null);
        }

        private Verdict verdict(String cls, TreePath test) {
            var method = (MethodTree) test.getLeaf();
            Element impl = null;
            for (VariableTree param : method.getParameters()) {
                Element e = trees.getElement(new TreePath(test, param));
                if (e != null && e.asType().toString().equals(PKG + "ListParseSubject.Impl")) impl = e;
            }
            final Element implParam = impl;
            boolean moved = impl != null;
            boolean[] readsImpl = {false};
            var reasons = EnumSet.noneOf(Reason.class);
            var evidence = new TreeSet<String>();
            var seen = new HashSet<Tree>();
            var work = new ArrayDeque<TreePath>();
            work.add(test);
            while (!work.isEmpty()) {
                TreePath path = work.poll();
                if (!seen.add(path.getLeaf())) continue;
                new TreePathScanner<Void, Void>() {
                    @Override
                    public Void visitMethodInvocation(MethodInvocationTree t, Void p) {
                        member(getCurrentPath());
                        String name = trees.getElement(getCurrentPath()) instanceof ExecutableElement e
                                      ? owner(e) + "." + e.getSimpleName() : "";
                        if (name.equals("java.lang.System.arraycopy")) store(t.getArguments().get(2), getCurrentPath());
                        if (name.equals("java.util.Arrays.fill")) store(t.getArguments().get(0), getCurrentPath());
                        return super.visitMethodInvocation(t, p);
                    }

                    @Override
                    public Void visitNewClass(NewClassTree t, Void p) {
                        member(getCurrentPath());
                        return super.visitNewClass(t, p);
                    }

                    @Override
                    public Void visitMemberReference(MemberReferenceTree t, Void p) {
                        member(getCurrentPath());
                        return super.visitMemberReference(t, p);
                    }

                    @Override
                    public Void visitIdentifier(IdentifierTree t, Void p) {
                        variable(getCurrentPath());
                        if (implParam != null && implParam.equals(trees.getElement(getCurrentPath()))) readsImpl[0] = true;
                        if (moved && trees.getElement(getCurrentPath()) instanceof Element e && isLegacy(e)) {
                            evidence.add(e.toString());
                        }
                        return super.visitIdentifier(t, p);
                    }

                    @Override
                    public Void visitMemberSelect(MemberSelectTree t, Void p) {
                        variable(getCurrentPath());
                        if (moved && trees.getElement(getCurrentPath()) instanceof Element e && isLegacy(e)) {
                            evidence.add(owner(e) + "." + e.getSimpleName());
                        }
                        return super.visitMemberSelect(t, p);
                    }

                    @Override
                    public Void visitAssignment(AssignmentTree t, Void p) {
                        store(t.getVariable(), getCurrentPath());
                        return super.visitAssignment(t, p);
                    }

                    @Override
                    public Void visitCompoundAssignment(CompoundAssignmentTree t, Void p) {
                        store(t.getVariable(), getCurrentPath());
                        return super.visitCompoundAssignment(t, p);
                    }

                    @Override
                    public Void visitUnary(UnaryTree t, Void p) {
                        switch (t.getKind()) {
                            case PREFIX_INCREMENT, PREFIX_DECREMENT, POSTFIX_INCREMENT, POSTFIX_DECREMENT ->
                                store(t.getExpression(), getCurrentPath());
                            default -> { }
                        }
                        return super.visitUnary(t, p);
                    }

                    /** A call, construction or method reference: follow it if declared here; apply rules 1, 3, 4. */
                    private void member(TreePath at) {
                        if (!(trees.getElement(at) instanceof ExecutableElement e)) return;
                        TreePath body = methods.get(e);
                        if (body != null) work.add(body);
                        String owner = owner(e), name = e.getSimpleName().toString();
                        if (moved) {
                            if (isLegacy(e)) {
                                evidence.add(owner + "." + name);
                            } else if (body == null && owner.startsWith("com.hellblazer.lamina.")
                                       && parsed.stream().noneMatch(t -> owner.equals(t) || owner.startsWith(t + "."))
                                       && UNPARSED_ALLOWED.stream().noneMatch(owner::startsWith)) {
                                evidence.add("unparsed " + owner + "." + name);
                            }
                            return;
                        }
                        if (RECALL.contains(owner)) {
                            reasons.add(Reason.CALLS_RECALL);
                            evidence.add(owner + "." + name);
                        } else if (owner.equals(FIELD) && Set.of("w", "m", "weight", "memory").contains(name)) {
                            reasons.add(Reason.READS_WEIGHTS);
                            evidence.add("ListParseMaskingField." + name);
                        } else if (LEGACY.contains(owner) && !onSurface(owner, name, at)) {
                            reasons.add(Reason.OUTSIDE_SURFACE);
                            evidence.add(owner.substring(PKG.length()) + "." + name);
                        }
                    }

                    /** A read of a variable declared here: follow its initializers and assignments. */
                    private void variable(TreePath at) {
                        if (trees.getElement(at) instanceof VariableElement v) {
                            for (TreePath w : writes.getOrDefault(v, List.of())) work.add(w);
                        }
                    }

                    /** Rule 2: a store into an element of a legacy population or weight array. */
                    private void store(ExpressionTree target, TreePath at) {
                        if (moved) return;
                        ExpressionTree array = target instanceof ArrayAccessTree a ? a.getExpression() : target;
                        boolean element = target instanceof ArrayAccessTree || at.getLeaf() instanceof MethodInvocationTree;
                        if (element && legacyArray(new TreePath(at, array), 0)) {
                            reasons.add(Reason.WRITES_STATE);
                            evidence.add("store into " + array);
                        }
                    }
                }.scan(path, null);
            }
            if (moved && !readsImpl[0]) evidence.add("Impl parameter unread");
            return new Verdict(cls, method.getName().toString(), moved, reasons, evidence);
        }

        /** An {@code x()/y()/c()/w()/m()} array of a legacy class, or a local or field holding one. */
        private boolean legacyArray(TreePath at, int depth) {
            if (depth > 6) return false;
            Tree t = at.getLeaf();
            if (t instanceof ArrayAccessTree a) return legacyArray(new TreePath(at, a.getExpression()), depth + 1);
            if (t instanceof MethodInvocationTree m && trees.getElement(at) instanceof ExecutableElement e) {
                if (LEGACY.contains(owner(e))) return ARRAYS.contains(e.getSimpleName().toString());
                // list.get(0) and the like: what was put into the receiver
                return m.getMethodSelect() instanceof MemberSelectTree s
                       && legacyArray(new TreePath(new TreePath(at, s), s.getExpression()), depth + 1);
            }
            if ((t instanceof IdentifierTree || t instanceof MemberSelectTree)
                && trees.getElement(at) instanceof VariableElement v) {
                for (TreePath w : writes.getOrDefault(v, List.of())) {
                    if (legacyArray(w, depth + 1)) return true;
                }
            }
            return false;
        }

        /** Construction of a field or working memory counts only as an argument of {@code new ListParseCircuit}. */
        private boolean onSurface(String owner, String name, TreePath at) {
            if (owner.equals(CIRCUIT)) return SURFACE.get(CIRCUIT).contains(name);
            if (name.equals("<init>") || (owner.equals(FIELD) && name.equals("prefixes"))) {
                Tree parent = at.getParentPath().getLeaf();
                return parent instanceof NewClassTree n && n.getArguments().contains(at.getLeaf())
                       && trees.getElement(at.getParentPath()) instanceof ExecutableElement c
                       && owner(c).equals(CIRCUIT);
            }
            return SURFACE.get(owner).contains(name);
        }

        private static boolean isLegacy(Element e) {
            String o = e instanceof TypeElement t ? t.getQualifiedName().toString() : owner(e);
            return LEGACY.contains(o) || RECALL.contains(o)
                   || RECALL.stream().anyMatch(r -> o.startsWith(r + "."));
        }

        private static String owner(Element e) {
            Element o = e.getEnclosingElement();
            while (o != null && !(o instanceof TypeElement)) o = o.getEnclosingElement();
            return o == null ? "" : ((TypeElement) o).getQualifiedName().toString();
        }
    }
}
