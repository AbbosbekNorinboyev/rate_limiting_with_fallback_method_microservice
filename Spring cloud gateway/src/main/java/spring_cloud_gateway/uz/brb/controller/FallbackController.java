package spring_cloud_gateway.uz.brb.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FallbackController {
    @GetMapping("/fallback/tests")
    public Mono<String> usersFallback() {
        return Mono.just("❌ Test serviceda tamirlash ishlari olib borilmoqda. Iltimos keyinroq urinib ko‘ring.");
    }

    @GetMapping("/fallback/demo")
    public Mono<String> demoFallback() {
        return Mono.just("❌ Demo serviceda tamirlash ishlari olib borilmoqda. Iltimos keyinroq urinib ko‘ring.");
    }
}
