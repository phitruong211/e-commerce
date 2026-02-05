package ecommerce.ecommerce_ass1.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

    private final MultipartJsonHttpMessageConverter multipartJsonHttpMessageConverter;

    public WebMvcConfig(MultipartJsonHttpMessageConverter multipartJsonHttpMessageConverter) {
        this.multipartJsonHttpMessageConverter = multipartJsonHttpMessageConverter;
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("════════════════════════════════════════════════════");
        log.info("🔧 Registering custom message converters...");

        // Thêm custom converter vào đầu list
        // Để nó được check trước các converters mặc định
        converters.add(0, multipartJsonHttpMessageConverter);

        log.info("✅ MultipartJsonHttpMessageConverter registered at index 0");
        log.info("📊 Total converters: {}", converters.size());
        log.info("════════════════════════════════════════════════════");
    }
}