package controllers;

import dao.CategoryDao;
import dao.ProductDao;
import models.Category;
import models.Product;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class RegisterStudentServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDao();
    private final CategoryDao categoryDao = new CategoryDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        renderForm(response, new Product(), "");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        Product p = readProduct(request);
        String error = validate(p);
        if (!error.isEmpty()) {
            renderForm(response, p, error);
            return;
        }

        try {
            productDao.addProduct(p);
            response.sendRedirect("list");
        } catch (SQLException e) {
            renderForm(response, p, "Database error: " + e.getMessage());
        }
    }

    private void renderForm(HttpServletResponse response, Product p, String error) throws IOException {
        String html = TemplateEngine.render(getServletContext(), "register.html");
        html = fillForm(html, p, "Add Product", "register", "Create Product", error);
        html = html.replace("{{PRODUCT_ID_FIELD}}", "");
        response.getWriter().write(html);
    }

    private Product readProduct(HttpServletRequest request) {
        Product p = new Product();
        p.setName(read(request.getParameter("name")));
        p.setDescription(read(request.getParameter("description")));
        p.setPrice(parseDouble(request.getParameter("price"), 0));
        p.setQty(parseInt(request.getParameter("qty"), 0));
        p.setImageUrl(read(request.getParameter("imageUrl")));
        p.setCategoryId(parseInt(request.getParameter("categoryId"), 0));
        return p;
    }

    private String validate(Product p) {
        if (p.getName().length() < 3) return "Product name must be at least 3 characters.";
        if (p.getDescription().length() < 10) return "Description must be at least 10 characters.";
        if (p.getPrice() <= 0) return "Price must be greater than 0.";
        if (p.getQty() < 0) return "Quantity cannot be negative.";
        if (p.getImageUrl().isEmpty()) return "Image URL is required.";
        if (p.getCategoryId() <= 0) return "Please choose a category.";
        return "";
    }

    protected String fillForm(String html, Product p, String title, String action, String button, String error) throws IOException {
        html = html.replace("{{FORM_TITLE}}", title)
                .replace("{{FORM_ACTION}}", action)
                .replace("{{BUTTON_TEXT}}", button)
                .replace("{{PRODUCT_NAME}}", escapeAttr(p.getName()))
                .replace("{{PRODUCT_DESCRIPTION}}", escapeHtml(p.getDescription()))
                .replace("{{PRODUCT_PRICE}}", p.getPrice() > 0 ? String.valueOf(p.getPrice()) : "")
                .replace("{{PRODUCT_QTY}}", String.valueOf(p.getQty()))
                .replace("{{PRODUCT_IMAGE}}", escapeAttr(p.getImageUrl()))
                .replace("{{CATEGORY_OPTIONS}}", categoryOptions(p.getCategoryId()));
        String alert = error == null || error.isEmpty() ? "" : "<div class='alert-box alert-danger'><i class='fa-solid fa-triangle-exclamation'></i> " + escapeHtml(error) + "</div>";
        return html.replace("{{ERROR_MESSAGE}}", alert);
    }

    protected String categoryOptions(int selectedId) {
        StringBuilder html = new StringBuilder("<option value=''>Select category</option>");
        try {
            for (Category c : categoryDao.getAllCategories()) {
                String selected = c.getId() == selectedId ? " selected" : "";
                html.append("<option value='").append(c.getId()).append("'").append(selected).append(">")
                        .append(escapeHtml(c.getName())).append("</option>");
            }
        } catch (SQLException e) {
            html.append("<option disabled>Unable to load categories</option>");
        }
        return html.toString();
    }

    protected int parseInt(String value, int fallback) {
        try { return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    protected double parseDouble(String value, double fallback) {
        try { return value == null || value.trim().isEmpty() ? fallback : Double.parseDouble(value.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    protected String read(String value) { return value == null ? "" : value.trim(); }

    protected String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    protected String escapeAttr(String value) { return escapeHtml(value); }
}
