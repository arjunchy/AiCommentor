package com.example.aicommentor.service.comment;

import com.example.aicommentor.utils.HashUtils;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CommentExtractor extends VoidVisitorAdapter<Map<String, String>> {

    private static void addCommentsToMap(Statement stmt,
                                         Map<String, String> comments) {

        Expression expr = null;

        if (stmt instanceof ExpressionStmt es) {
            expr = es.getExpression();
        } else if (stmt instanceof ReturnStmt rs) {
            expr = rs.getExpression().orElse(null);
        }

        if (expr == null) return;

        String expression = expr.toString();
        String hash = HashUtils.getExpressionHash(expression);

        /*
         * FIX:
         * AI does NOT generate real AST comments.
         * So we fallback to extracting meaningful text from statement itself.
         */
        String comment = stmt.toString();

        comments.put(hash, comment);
    }

    @Override
    public void visit(ExpressionStmt stmt,
                      Map<String, String> comments) {
        super.visit(stmt, comments);
        addCommentsToMap(stmt, comments);
    }

    @Override
    public void visit(ReturnStmt stmt,
                      Map<String, String> comments) {
        super.visit(stmt, comments);
        addCommentsToMap(stmt, comments);
    }
}