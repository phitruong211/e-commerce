package ecommerce.ecommerce_ass1.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class MultipartJsonHttpMessageConverter extends AbstractHttpMessageConverter<Object> {

    private final ObjectMapper objectMapper;

    public MultipartJsonHttpMessageConverter(ObjectMapper objectMapper) {
        super(MediaType.APPLICATION_OCTET_STREAM);
        this.objectMapper = objectMapper;
        log.info("✅ MultipartJsonHttpMessageConverter initialized");
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        // Hỗ trợ tất cả các class (sẽ dùng ObjectMapper để parse)
        return true;
    }

    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage)
            throws IOException, HttpMessageNotReadableException {
        try {
            Object result = objectMapper.readValue(inputMessage.getBody(), clazz);
            log.debug("Successfully parsed {} from octet-stream", clazz.getSimpleName());
            return result;
        } catch (IOException e) {
            log.error("Failed to parse JSON from octet-stream: {}", e.getMessage());
            throw new HttpMessageNotReadableException(
                    "Could not read JSON: " + e.getMessage(),
                    e,
                    inputMessage
            );
        }
    }

    @Override
    protected void writeInternal(Object object, HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {
        // Không cần implement write vì converter này chỉ dùng cho READ
        throw new UnsupportedOperationException(
                "MultipartJsonHttpMessageConverter does not support write operations"
        );
    }

    @Override
    public boolean canWrite(Class<?> clazz, MediaType mediaType) {
        // Không support write
        return false;
    }
}