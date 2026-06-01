package com.example.aicommentor.utils;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.stream.Collectors;

public class HashUtils {

    public static String getMethodHash(ClassOrInterfaceDeclaration clazz,
                                       MethodDeclaration method) {

        String params = method.getParameters()
                .stream()
                .map(p -> p.getType().resolve().describe()) // ✅ FIXED (stable type)
                .collect(Collectors.joining(","));

        String signature = clazz.getFullyQualifiedName().orElse(clazz.getNameAsString())
                + "#"
                + method.getNameAsString()
                + "#"
                + params;

        return DigestUtils.sha256Hex(signature);
    }

    public static String getExpressionHash(String expr) {
        return DigestUtils.sha256Hex(
                expr.replaceAll("\\s+", "").trim()
        );
    }

    public static String getMethodHashFromNode(MethodDeclaration method) {

        String className = method.findAncestor(ClassOrInterfaceDeclaration.class)
                .map(ClassOrInterfaceDeclaration::getNameAsString)
                .orElse("UNKNOWN_CLASS");

        String params = method.getParameters()
                .stream()
                .map(p -> p.getType().asString().replace(" ", ""))
                .reduce((a, b) -> a + "," + b)
                .orElse("");

        String signature = className
                + "#"
                + method.getNameAsString()
                + "#"
                + params;

        return DigestUtils.sha256Hex(signature.trim());
    }
}