package spring_cloud_gateway.uz.brb;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component("ipPathKeyResolver")
public class IpPathKeyResolver implements KeyResolver {
    @Override
    public Mono<String> resolve(ServerWebExchange exchange) {
        String ip = exchange.getRequest()
                .getRemoteAddress()
                .getAddress()
                .getHostAddress();
        String path = exchange.getRequest()
                .getURI()
                .getPath();
        return Mono.just(ip + ":" + path);
    }
}
