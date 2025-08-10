package spring_cloud_gateway.uz.brb.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimiterInterceptor implements GlobalFilter, Ordered {

    public Map<String, Bucket> bucketCache = new ConcurrentHashMap<>();
    protected Map<String, Bucket> bucketCache2 = new ConcurrentHashMap<>();
    private final List<String> whiteList = List.of("192.168.1.101");
    private final List<String> blackList = List.of("192.168.1.100");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = getClientIp(exchange);
        String path = exchange.getRequest().getURI().getPath();
        log.info("{} : {}", ip, path);
        if (blackList.contains(ip)) {
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.NOT_ACCEPTABLE);
            response.getHeaders().setContentType(MediaType.TEXT_PLAIN);

            String errorMessage = "Sizning Ip manzilingiz BLACKLIST da joylashgan";
            byte[] bytes = errorMessage.getBytes(StandardCharsets.UTF_8);
            DataBuffer dataBuffer = response.bufferFactory().wrap(bytes);

            return response.writeWith(Mono.just(dataBuffer))
                    .onErrorResume(error -> {
                                response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
                                return response.setComplete();
                            }
                    );
        }
        Bucket bucket = bucketCache.computeIfAbsent(ip, this::newBucket);
        if (bucket.tryConsume(1)) {
            return chain.filter(exchange);
        } else {
            ServerHttpResponse response = exchange.getResponse();
            if (response.isCommitted()) {
                return Mono.error(new IllegalStateException("Response already committed"));
            }
            response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            response.getHeaders().setContentType(MediaType.TEXT_PLAIN);
            String errorMessage = ip + " => limitdan oshdi, iltimos keyinroq urinib ko‘ring.";
            byte[] bytes = errorMessage.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);

            return response.writeWith(Mono.just(buffer))
                    .onErrorResume(error -> {
                        response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
                        return response.setComplete();
                    });
        }
    }

    private String getClientIp(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();

        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip != null && !ip.isEmpty()) {
            return ip.split(",")[0].trim();
        }

        return Optional.ofNullable(request.getRemoteAddress())
                .map(addr -> addr.getAddress().getHostAddress())
                .orElse("unknown");
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private Bucket newBucket(String ip) {
        if (ip != null && whiteList.contains(ip.trim())) {
            Refill refill = Refill.greedy(8, Duration.ofSeconds(1));
            Bandwidth limit = Bandwidth.classic(10, refill);
            return Bucket.builder().addLimit(limit).build();
        } else {
            Refill refill = Refill.greedy(4, Duration.ofSeconds(1));
            Bandwidth limit = Bandwidth.classic(6, refill);
            return Bucket.builder().addLimit(limit).build();
        }
    }
}
