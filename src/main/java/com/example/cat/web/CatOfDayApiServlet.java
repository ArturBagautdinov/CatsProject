package com.example.cat.web;

import com.example.cat.AppContext;
import com.example.cat.service.CatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

public class CatOfDayApiServlet extends HttpServlet {
    private final ObjectMapper om = new ObjectMapper();
    private CatService service;
    private static final Logger log = LoggerFactory.getLogger(CatOfDayApiServlet.class);

    @Override
    public void init() {
        service = AppContext.catService(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.info("cat_of_day ts={}", Instant.now());
        resp.setContentType("application/json; charset=UTF-8");
        om.writeValue(resp.getWriter(), Map.of("url", service.getCatOfTheDayUrl()));
    }
}
