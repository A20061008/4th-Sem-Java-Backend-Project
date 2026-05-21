package controllers;

import dao.CategoryDao;
import dao.ProductDao;
import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@SuppressWarnings("serial")
public class HomeServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        try {
            String html = TemplateEngine.render(getServletContext(), "home.html");
            html = html.replace("{{TOTAL_PRODUCTS}}", String.valueOf(productDao.getProductCount()));
            html = html.replace("{{TOTAL_CATEGORIES}}", String.valueOf(categoryDao.getCategoryCount()));
            html = html.replace("{{LOW_STOCK}}", String.valueOf(productDao.getLowStockCount()));
            html = html.replace("{{INVENTORY_VALUE}}", money.format(productDao.getInventoryValue()));

            StringBuilder labels = new StringBuilder();
            StringBuilder data = new StringBuilder();
            for (Map.Entry<String, Integer> entry : productDao.getCategoryDistribution().entrySet()) {
                if (labels.length() > 0) {
                    labels.append(",");
                    data.append(",");
                }
                labels.append("\"").append(escapeJs(entry.getKey())).append("\"");
                data.append(entry.getValue());
            }
            html = html.replace("{{CATEGORY_LABELS}}", labels.toString());
            html = html.replace("{{CATEGORY_DATA}}", data.toString());
            response.getWriter().write(html);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Database error: " + escapeHtml(e.getMessage()));
        }
    }

    private String escapeJs(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
