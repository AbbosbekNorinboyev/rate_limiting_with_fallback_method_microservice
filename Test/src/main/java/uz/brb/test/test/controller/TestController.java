package uz.brb.test.test.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class TestController {

    @GetMapping("/api/tests")
    public String get() {
        return "Successfully found";
    }
}
