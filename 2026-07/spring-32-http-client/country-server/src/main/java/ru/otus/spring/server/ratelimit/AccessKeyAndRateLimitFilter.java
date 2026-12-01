package ru.otus.spring.server.ratelimit;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import ru.otus.spring.server.dto.ApiError;

/**
 * Проверяет наличие access_key и ограничивает частоту запросов:
 * не более одного запроса за интервал (по умолчанию 1 секунда) на каждый access_key.
 */
@Slf4j
@Component
public class AccessKeyAndRateLimitFilter extends OncePerRequestFilter {

	private final long intervalMillis;

	private final ObjectMapper objectMapper;

	/** access_key -> время последнего пропущенного запроса */
	private final Map<String, AtomicLong> lastRequest = new ConcurrentHashMap<>();

	public AccessKeyAndRateLimitFilter(@Value("${rate-limit.interval-millis:1000}") long intervalMillis,
									   ObjectMapper objectMapper) {
		this.intervalMillis = intervalMillis;
		this.objectMapper = objectMapper;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getRequestURI().startsWith("/v2/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String key = request.getParameter("access_key");
		if (!StringUtils.hasText(key)) {
			writeError(response, HttpStatus.UNAUTHORIZED, ApiError.of("missing_access_key",
					"You have not supplied an API Access Key. [Required format: access_key=YOUR_ACCESS_KEY]"));
			return;
		}
		if (!tryAcquire(key)) {
			log.warn("Rate limit exceeded for key {}", key);
			response.setHeader("Retry-After", String.valueOf(Math.max(1, intervalMillis / 1000)));
			writeError(response, HttpStatus.TOO_MANY_REQUESTS, ApiError.of("rate_limit_reached",
					"You have exceeded the maximum rate limitation allowed on your subscription plan: "
							+ "1 request per second"));
			return;
		}
		chain.doFilter(request, response);
	}

	private boolean tryAcquire(String key) {
		AtomicLong last = lastRequest.computeIfAbsent(key, k -> new AtomicLong(0));
		long now = System.currentTimeMillis();
		long prev = last.get();
		return now - prev >= intervalMillis && last.compareAndSet(prev, now);
	}

	private void writeError(HttpServletResponse response, HttpStatus status, ApiError error) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		objectMapper.writeValue(response.getOutputStream(), error);
	}
}
