package com.example.aicommentor.service.file;

import com.example.aicommentor.utils.HashUtils;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.comments.LineComment;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.visitor.ModifierVisitor;
import com.github.javaparser.ast.visitor.Visitable;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CommentAugmentor extends ModifierVisitor<Map<String, String>> {

    private static <T extends Statement> T getUpdatedNode(
            T stmt,
            Map<String, String> commentsMap) {

        Expression expr = null;

        if (stmt instanceof ExpressionStmt s) {
            expr = s.getExpression();
        } else if (stmt instanceof ReturnStmt s) {
            expr = s.getExpression().orElse(null);
        }

        if (expr == null) return stmt;

        String hash = HashUtils.getExpressionHash(expr.toString());

        String rawComment = commentsMap.get(hash);

        if (rawComment != null) {
            String clean = rawComment.replace("//", "").trim();
            stmt.setComment(new LineComment(clean));
        }

        return stmt;
    }

    @Override
    public Visitable visit(ExpressionStmt stmt, Map<String, String> comments) {
        super.visit(stmt, comments);

        String hash = HashUtils.getExpressionHash(stmt.toString());
        String raw = comments.get(hash);

        if (raw != null) {
            stmt.setComment(new com.github.javaparser.ast.comments.LineComment(raw));
        }

        return stmt;
    }
    @Override
    public Visitable visit(ReturnStmt stmt, Map<String, String> comments) {
        super.visit(stmt, comments);
        return getUpdatedNode(stmt, comments);
    }
}