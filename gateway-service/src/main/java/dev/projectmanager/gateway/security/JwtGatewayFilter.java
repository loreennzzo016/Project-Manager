package dev.projectmanager.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {
  private final byte[] secret;
  private final Map<String, Window> requestWindows = new ConcurrentHashMap<>();

  public JwtGatewayFilter(@Value("${security.jwt.secret}") String secret) {
    this.secret = secret.getBytes(StandardCharsets.UTF_8);
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    var request = exchange.getRequest();
    if (isRateLimited(request)) {
      exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
      return exchange.getResponse().setComplete();
    }
    if (isPublic(request)) {
      return chain.filter(exchange);
    }

    var header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (header == null || !header.startsWith("Bearer ")) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }

    try {
      var claims = Jwts.parser()
          .verifyWith(Keys.hmacShaKeyFor(secret))
          .build()
          .parseSignedClaims(header.substring(7))
          .getPayload();
      var decorated = exchange.mutate()
          .request(request.mutate()
              .header("X-User-Id", claims.getSubject())
              .header("X-User-Email", String.valueOf(claims.get("email")))
              .header("X-User-Roles", String.valueOf(claims.get("roles")))
              .build())
          .build();
      return chain.filter(decorated);
    } catch (RuntimeException ex) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }
  }

  @Override
  public int getOrder() {
    return -1;
  }

  private boolean isPublic(ServerHttpRequest request) {
    var path = request.getURI().getPath();
    return request.getMethod() == HttpMethod.OPTIONS
        || path.startsWith("/api/auth/login")
        || path.startsWith("/api/auth/register")
        || path.startsWith("/api/auth/refresh")
        || path.startsWith("/api/ws")
        || path.startsWith("/actuator");
  }

  private boolean isRateLimited(ServerHttpRequest request) {
    var ip = request.getRemoteAddress() == null ? "unknown" : request.getRemoteAddress().getAddress().getHostAddress();
    var now = Instant.now().getEpochSecond();
    var window = requestWindows.compute(ip, (key, current) -> {
      if (current == null || now - current.startedAt > 60) {
        return new Window(now, new AtomicInteger(1));
      }
      current.counter.incrementAndGet();
      return current;
    });
    return window.counter.get() > 120;
  }

  private record Window(long startedAt, AtomicInteger counter) {}
}
