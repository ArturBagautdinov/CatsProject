package com.example.cat;

import com.example.cat.api.CatApiClient;
import com.example.cat.service.CatService;
import freemarker.template.Configuration;
import freemarker.template.Version;
import javax.servlet.ServletContext;

public final class AppContext {
    private static final String KEY_FM = "fmCfg";
    private static final String KEY_SERVICE = "catService";

    private AppContext() {}

    public static Configuration freemarker(ServletContext ctx) {
        synchronized (ctx) {
            Configuration cfg = (Configuration) ctx.getAttribute(KEY_FM);
            if (cfg != null) return cfg;

            cfg = new Configuration(new Version("2.3.33"));
            cfg.setServletContextForTemplateLoading(ctx, "/WEB-INF/templates");
            cfg.setDefaultEncoding("UTF-8");
            cfg.setLogTemplateExceptions(false);
            cfg.setWrapUncheckedExceptions(true);

            ctx.setAttribute(KEY_FM, cfg);
            return cfg;
        }
    }

    public static CatService catService(ServletContext ctx) {
        synchronized (ctx) {
            CatService svc = (CatService) ctx.getAttribute(KEY_SERVICE);
            if (svc != null) return svc;

            String apiKey = "live_K6IG3HZvAmHHOY1B6feqUTetHRMYXxh07Nx4pqErBV90nOVxfDcKjyN9gDB3Ndq9";
            String baseUrl = System.getenv().getOrDefault("CAT_API_BASE_URL", "https://api.thecatapi.com");

            CatApiClient client = new CatApiClient(baseUrl, apiKey);
            svc = new CatService(client);

            ctx.setAttribute(KEY_SERVICE, svc);
            return svc;
        }
    }
}
