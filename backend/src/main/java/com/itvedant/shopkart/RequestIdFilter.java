package com.itvedant.shopkart;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gives every request a short id and puts it on every log line of that request
 * (MDC key "requestId", printed by logging.pattern.level). The same id goes back
 * in the X-Request-Id header, so one request can be found in the logs.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

	public static final String HEADER = "X-Request-Id";
	private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String id = request.getHeader(HEADER);
		// use the caller's id only if it is short and plain, otherwise make a new one
		if (id == null || !id.matches("[A-Za-z0-9-]{1,64}")) {
			id = UUID.randomUUID().toString().substring(0, 8);
		}
		MDC.put("requestId", id);
		response.setHeader(HEADER, id);
		long start = System.currentTimeMillis();
		try {
			chain.doFilter(request, response);
		} finally {
			log.info("{} {} -> {} in {} ms", request.getMethod(), request.getRequestURI(), response.getStatus(),
					System.currentTimeMillis() - start);
			MDC.remove("requestId");
		}
	}
}
