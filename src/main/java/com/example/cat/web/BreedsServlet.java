package com.example.cat.web;

import com.example.cat.AppContext;
import com.example.cat.model.Breed;
import com.example.cat.service.CatService;
import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Writer;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BreedsServlet extends HttpServlet {
    private Configuration cfg;
    private CatService service;
    private static final Logger log = LoggerFactory.getLogger(BreedsServlet.class);

    @Override
    public void init() {
        cfg = AppContext.freemarker(getServletContext());
        service = AppContext.catService(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("breeds_page_open ts={}", Instant.now());
        boolean hypo = "1".equals(req.getParameter("hypo"));
        List<Breed> breeds = service.getBreeds(hypo);

        Map<String, Object> model = new HashMap<>();
        model.put("breeds", breeds);
        model.put("hypo", hypo);
        model.put("contextPath", req.getContextPath());
        model.put("BASE", req.getContextPath());
        model.put("catOfDayUrl", service.getCatOfTheDayUrl());

        resp.setContentType("text/html; charset=UTF-8");
        try (Writer w = resp.getWriter()) {
            cfg.getTemplate("breeds.ftl").process(model, w);
        } catch (TemplateException e) {
            throw new RuntimeException(e);
        }
    }
}
