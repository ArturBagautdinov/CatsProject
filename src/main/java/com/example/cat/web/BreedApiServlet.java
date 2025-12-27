package com.example.cat.web;

import com.example.cat.AppContext;
import com.example.cat.service.CatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

public class BreedApiServlet extends HttpServlet {
    private static final Logger log = LoggerFactory.getLogger(BreedApiServlet.class);

    private final ObjectMapper om = new ObjectMapper();
    private CatService service;

    @Override
    public void init() {
        service = AppContext.catService(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");
        resp.setContentType("application/json; charset=UTF-8");

        try {
            Map<String, Object> payload = service.getBreedDetails(id);

            log.info("breed_view id={} ts={}", id, Instant.now());

            om.writeValue(resp.getWriter(), payload);
        } catch (IllegalArgumentException e) {
            log.warn("breed_api_bad_request id={} ts={} msg={}", id, Instant.now(), e.getMessage());
            resp.setStatus(400);
            om.writeValue(resp.getWriter(), Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("breed_api_error id={} ts={} msg={}", id, Instant.now(), e.toString(), e);
            resp.setStatus(502);
            om.writeValue(resp.getWriter(), Map.of("error", "Upstream API error"));
        }
    }
}
