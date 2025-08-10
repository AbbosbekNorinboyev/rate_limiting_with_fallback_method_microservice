package uz.brb.test.test.cron;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Slf4j
@Component
public class CronConfig {
    private final RestTemplate restTemplate;

    public CronConfig(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Scheduled(fixedRate = 300)
    public void search() {
        try {
            log.info(String.valueOf(LocalDateTime.now()));
//            String url = "http://192.168.1.100:9876/api/search";
            String url = "http://localhost:2211/api/tests";
            restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            log.error(e.getLocalizedMessage());
        }
    }
}
