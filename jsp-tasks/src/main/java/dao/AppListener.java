package dao;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Ініціалізує QuoteRepository один раз при старті додатку
 * і зберігає його в application scope.
 */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute("quoteRepo", new QuoteRepository());
        System.out.println("✅ QuoteRepository ініціалізовано.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("🔌 Додаток зупинено.");
    }
}
