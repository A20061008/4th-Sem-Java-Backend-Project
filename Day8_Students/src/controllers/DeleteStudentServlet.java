package controllers;

import dao.ProductDao;
import models.Product;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class DeleteStudentServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        int id = parseInt(request.getParameter("id"), 0);
        if (id <= 0) {
            response.sendRedirect("list");
            return;
        }
        try {
            Product p = productDao.getProductById(id);
            if (p == null) {
                response.sendRedirect("list");
                return;
            }
            String html = TemplateEngine.render(getServletContext(), "delete_confirm.html")
                    .replace("{{PRODUCT_ID}}", String.valueOf(p.getId()))
                    .replace("{{PRODUCT_NAME}}", escapeHtml(p.getName()))
                    .replace("{{PRODUCT_CATEGORY}}", escapeHtml(p.getCategoryName()));
            response.getWriter().write(html);
        } catch (SQLException e) {
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseInt(request.getParameter("id"), 0);
        try {
            if (id > 0) productDao.deleteProduct(id);
            response.sendRedirect("list");
        } catch (SQLException e) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    private int parseInt(String value, int fallback) {
        try { return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
