package controllers;

import dao.ProductDao;
import models.Product;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class EditStudentServlet extends RegisterStudentServlet {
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
            renderEdit(response, p, "");
        } catch (SQLException e) {
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        Product p = readProductForEdit(request);
        String error = validateProduct(p);
        if (!error.isEmpty()) {
            renderEdit(response, p, error);
            return;
        }

        try {
            productDao.updateProduct(p);
            response.sendRedirect("list");
        } catch (SQLException e) {
            renderEdit(response, p, "Database error: " + e.getMessage());
        }
    }

    private void renderEdit(HttpServletResponse response, Product p, String error) throws IOException {
        String html = TemplateEngine.render(getServletContext(), "edit.html");
        html = fillForm(html, p, "Edit Product", "edit", "Save Changes", error);
        html = html.replace("{{PRODUCT_ID_FIELD}}", "<input type='hidden' name='id' value='" + p.getId() + "'>");
        response.getWriter().write(html);
    }

    private Product readProductForEdit(HttpServletRequest request) {
        Product p = new Product();
        p.setId(parseInt(request.getParameter("id"), 0));
        p.setName(read(request.getParameter("name")));
        p.setDescription(read(request.getParameter("description")));
        p.setPrice(parseDouble(request.getParameter("price"), 0));
        p.setQty(parseInt(request.getParameter("qty"), 0));
        p.setImageUrl(read(request.getParameter("imageUrl")));
        p.setCategoryId(parseInt(request.getParameter("categoryId"), 0));
        return p;
    }

    private String validateProduct(Product p) {
        if (p.getId() <= 0) return "Invalid product id.";
        if (p.getName().length() < 3) return "Product name must be at least 3 characters.";
        if (p.getDescription().length() < 10) return "Description must be at least 10 characters.";
        if (p.getPrice() <= 0) return "Price must be greater than 0.";
        if (p.getQty() < 0) return "Quantity cannot be negative.";
        if (p.getImageUrl().isEmpty()) return "Image URL is required.";
        if (p.getCategoryId() <= 0) return "Please choose a category.";
        return "";
    }
}
