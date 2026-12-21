/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.lang.model.element.Modifier;
import javax.tools.ToolProvider;
import java.nio.file.*;
import java.util.*;

/** Locate changed Java declarations for human Guide review. Presence alone cannot establish documentation quality. */
public final class GuideInventory {
    /** Use JDK parsing only. No annotation processors, class generation or execution of the inspected sources. */
    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        try (var files = compiler.getStandardFileManager(null, Locale.ROOT, null)) {
            var paths = Files.readAllLines(Path.of(args[0]));
            var task = (JavacTask) compiler.getTask(null, files, null, List.of("-proc:none"), null,
                    files.getJavaFileObjectsFromStrings(paths));
            var docs = DocTrees.instance(task);
            System.out.println("Source,Line,Declaration,Name,ExplicitJavadoc,Override");
            for (var unit : task.parse()) {
                new TreePathScanner<Void, Void>() {
                    private void emit(Tree node, String name, boolean override) {
                        long position = docs.getSourcePositions().getStartPosition(unit, node);
                        System.out.printf("%s,%d,%s,%s,%s,%s%n", unit.getSourceFile().getName(),
                                unit.getLineMap().getLineNumber(position), node.getKind(), name,
                                docs.getDocCommentTree(getCurrentPath()) != null, override);
                    }

                    @Override public Void visitClass(ClassTree node, Void unused) {
                        if (!node.getSimpleName().isEmpty()) {
                            emit(node, node.getSimpleName().toString(), false);
                        }
                        return super.visitClass(node, unused);
                    }

                    @Override public Void visitMethod(MethodTree node, Void unused) {
                        var flags = node.getModifiers().getFlags();
                        if (flags.contains(Modifier.PUBLIC) || flags.contains(Modifier.PROTECTED)
                                || getCurrentPath().getParentPath().getLeaf().getKind() == Tree.Kind.INTERFACE
                                && !flags.contains(Modifier.PRIVATE)) {
                            emit(node, node.getName().toString(), node.getModifiers().getAnnotations().stream()
                                    .anyMatch(annotation -> annotation.getAnnotationType().toString().equals("Override")));
                        }
                        return super.visitMethod(node, unused);
                    }
                }.scan(unit, null);
            }
        }
    }
}
