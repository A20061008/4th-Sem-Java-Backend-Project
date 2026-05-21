package controllers;

import dao.ProductDao;
import models.Product;
import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class ProductDetailServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDao();
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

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
            String html = TemplateEngine.render(getServletContext(), "product.html");
            html = html.replace("{{PRODUCT_ID}}", String.valueOf(p.getId()));
            html = html.replace("{{PRODUCT_NAME}}", escapeHtml(p.getName()));
            html = html.replace("{{PRODUCT_DESCRIPTION}}", escapeHtml(p.getDescription()));
            html = html.replace("{{PRODUCT_PRICE}}", money.format(p.getPrice()));
            html = html.replace("{{PRODUCT_QTY}}", String.valueOf(p.getQty()));
            html = html.replace("{{PRODUCT_IMAGE}}", escapeAttr(p.getImageUrl()));
            html = html.replace("{{PRODUCT_CATEGORY}}", escapeHtml(p.getCategoryName()));
            html = html.replace("{{STOCK_STATUS}}", p.isLowStock() ? "Low stock alert" : "Available now");
            html = html.replace("{{RECOMMENDATIONS}}", buildRecommendations(productDao.getRecommendedProducts(p, 4)));
            response.getWriter().write(html);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    private String buildRecommendations(List<Product> products) {
        if (products.isEmpty()) return "<p class='muted'>Recommendations appear after more catalog items are added.</p>";
        StringBuilder html = new StringBuilder();
        for (Product p : products) {
            html.append("<a class='recommend-card' href='product?id=").append(p.getId()).append("'>")
                    .append("<img src='").append(escapeAttr(p.getImageUrl())).append("' alt='").append(escapeAttr(p.getName())).append("' onerror=\"this.src='web/images/ParvaM_Logo.avif'\">")
                    .append("<span>").append(escapeHtml(p.getName())).append("</span>")
                    .append("<strong>&#8377;").append(money.format(p.getPrice())).append("</strong>")
                    .append("</a>");
        }
        return html.toString();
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

    private String escapeAttr(String value) { return escapeHtml(value); }

}
