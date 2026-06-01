package com.example.aicommentor.utils;

import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.printer.DefaultPrettyPrinter;
import com.github.javaparser.printer.configuration.PrettyPrinterConfiguration;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class JavaParseUtils {

    static {
        setParseConfig();
    }

    public static void setParseConfig() {
        ParserConfiguration configuration = new ParserConfiguration();
        configuration.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        StaticJavaParser.setConfiguration(configuration);
    }

    public static CompilationUnit parseJavaFile(Path filePath) throws IOException {
        return StaticJavaParser.parse(filePath);
    }

    public static List<ClassOrInterfaceDeclaration> getClassOrInterfaceList(CompilationUnit cu) {
        return cu.findAll(ClassOrInterfaceDeclaration.class);
    }

    public static List<MethodDeclaration> getMethodList(ClassOrInterfaceDeclaration clazz) {
        return clazz.findAll(MethodDeclaration.class);
    }

    public static String getMethodBody(String rawCode) {
        MethodDeclaration md = StaticJavaParser.parseMethodDeclaration(rawCode);
        return md.getBody()
                .map(Object::toString)
                .orElse("");
    }

    public static MethodDeclaration parseMethod(String methodCode) {
        return StaticJavaParser.parseMethodDeclaration(methodCode);
    }

    // ✅ FIXED VERSION
    public static String getUpdatedCode(CompilationUnit cu) {

        PrettyPrinterConfiguration configuration =
                new PrettyPrinterConfiguration();

        configuration.setPrintComments(true);

        DefaultPrettyPrinter printer =
                new DefaultPrettyPrinter(configuration);

        return printer.print(cu);
    }
}