package controllers;

import dao.CategoryDao;
import dao.ProductDao;
import models.Category;
import models.Product;
import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class StudentListServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String search = read(request.getParameter("search"));
        int categoryId = parseInt(request.getParameter("category"), 0);
        double minPrice = parseDouble(request.getParameter("minPrice"), -1);
        double maxPrice = parseDouble(request.getParameter("maxPrice"), 0);
        SmartQuery smartQuery = parseSmartQuery(search, maxPrice);
        String catalogSearch = smartQuery.search;
        maxPrice = smartQuery.maxPrice;

        try {
            List<Product> products = productDao.getProducts(catalogSearch, categoryId, minPrice, maxPrice);
            String html = TemplateEngine.render(getServletContext(), "list.html");
            html = html.replace("{{PRODUCT_CARDS}}", buildCards(products));
            html = html.replace("{{CATEGORY_OPTIONS}}", buildCategoryOptions(categoryId));
            html = html.replace("{{SEARCH_QUERY}}", escapeHtml(search));
            html = html.replace("{{MIN_PRICE}}", minPrice >= 0 ? String.valueOf((int) minPrice) : "0");
            html = html.replace("{{MAX_PRICE}}", maxPrice > 0 ? String.valueOf((int) maxPrice) : "200000");
            html = html.replace("{{RESULT_COUNT}}", String.valueOf(products.size()));
            response.getWriter().write(html);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    private String buildCards(List<Product> products) {
        if (products.isEmpty()) {
            return "<div class='empty-state'><i class='fa-regular fa-folder-open'></i><h3>No products found</h3><p>Try a different search, category, or price range.</p></div>";
        }
        StringBuilder html = new StringBuilder();
        for (Product p : products) {
            html.append("<article class='product-card'>")
                    .append("<a class='product-image-wrap' href='product?id=").append(p.getId()).append("'>")
                    .append("<img class='product-image' src='").append(escapeAttr(p.getImageUrl())).append("' alt='").append(escapeAttr(p.getName())).append("' onerror=\"this.src='web/images/ParvaM_Logo.avif'\">")
                    .append("</a><div class='product-card-body'>")
                    .append("<div class='product-meta'><span>").append(escapeHtml(p.getCategoryName())).append("</span>");
            if (p.isLowStock()) html.append("<span class='stock-alert'>Low stock</span>");
            html.append("</div><h3>").append(escapeHtml(p.getName())).append("</h3>")
                    .append("<p>").append(escapeHtml(shortText(p.getDescription(), 112))).append("</p>")
                    .append("<div class='product-footer'><strong>&#8377;").append(money.format(p.getPrice())).append("</strong><span>").append(p.getQty()).append(" in stock</span></div>")
                    .append("<div class='card-actions'>")
                    .append("<a class='btn btn-secondary' href='product?id=").append(p.getId()).append("'><i class='fa-solid fa-eye'></i> View</a>")
                    .append("<button class='btn btn-primary' type='button' data-name='").append(escapeAttr(p.getName())).append("' onclick='addToCart(").append(p.getId()).append(", this.dataset.name)'><i class='fa-solid fa-cart-plus'></i> Add</button>")
                    .append("</div></div></article>");
        }
        return html.toString();
    }

    private String buildCategoryOptions(int selectedId) throws SQLException {
        StringBuilder html = new StringBuilder("<option value='0'>All categories</option>");
        for (Category c : categoryDao.getAllCategories()) {
            String selected = c.getId() == selectedId ? " selected" : "";
            html.append("<option value='").append(c.getId()).append("'").append(selected).append(">")
                    .append(escapeHtml(c.getName())).append("</option>");
        }
        return html.toString();
    }

    private int parseInt(String value, int fallback) {
        try { return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    private double parseDouble(String value, double fallback) {
        try { return value == null || value.trim().isEmpty() ? fallback : Double.parseDouble(value.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    private String read(String value) { return value == null ? "" : value.trim(); }

    private SmartQuery parseSmartQuery(String search, double currentMaxPrice) {
        String cleaned = search == null ? "" : search.trim();
        double inferredMax = currentMaxPrice;
        Matcher matcher = Pattern.compile("(?i)(under|below|less than)\\s*(rs\\.?|inr|₹)?\\s*([0-9,]+)").matcher(cleaned);
        if (matcher.find()) {
            inferredMax = parseDouble(matcher.group(3).replace(",", ""), currentMaxPrice);
        }
        cleaned = cleaned.replaceAll("(?i)(under|below|less than)\\s*(rs\\.?|inr|₹)?\\s*[0-9,]+", " ");
        cleaned = cleaned.replaceAll("(?i)\\b(affordable|best|top|cheap|budget|trending|related|products?)\\b", " ");
        cleaned = cleaned.replaceAll("(?i)\\blaptops\\b", "laptop");
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        return new SmartQuery(cleaned, inferredMax);
    }

    private String shortText(String value, int limit) {
        if (value == null) return "";
        return value.length() <= limit ? value : value.substring(0, limit - 3) + "...";
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String escapeAttr(String value) { return escapeHtml(value); }

    private static class SmartQuery {
        private final String search;
        private final double maxPrice;

        private SmartQuery(String search, double maxPrice) {
            this.search = search;
            this.maxPrice = maxPrice;
        }
    }
}
