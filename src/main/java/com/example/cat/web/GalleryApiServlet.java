package com.example.cat.web;

import com.example.cat.AppContext;
import com.example.cat.service.CatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class GalleryApiServlet extends HttpServlet {
    private final ObjectMapper om = new ObjectMapper();
    private CatService service;

    @Override
    public void init() {
        service = AppContext.catService(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int limit = 12;
        try { limit = Integer.parseInt(req.getParameter("limit")); } catch (Exception ignored) {}

        resp.setContentType("application/json; charset=UTF-8");
        om.writeValue(resp.getWriter(), Map.of("images", service.getRandomCats(limit)));
    }
}
