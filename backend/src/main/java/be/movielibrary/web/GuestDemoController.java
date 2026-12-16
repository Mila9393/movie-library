package be.movielibrary.web;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnProperty(name = "movie.demo.enabled", havingValue = "true")
class GuestDemoController {
    private final Resource page = new ClassPathResource("demo/index.html");

    @GetMapping(path = "/demo", produces = MediaType.TEXT_HTML_VALUE)
    Resource show() {
        return page;
    }
}
