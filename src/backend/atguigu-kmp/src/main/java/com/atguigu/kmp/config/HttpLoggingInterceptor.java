package com.atguigu.kmp.config;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

/**
 * RestClient 出入站日志拦截器。
 *
 * <p>输出到独立 logger {@code kmp.http}，默认关闭；把 logback 里该 logger 调成 debug 即可看到
 * 完整的请求行、请求头、请求体、响应行、响应头、响应体和耗时。</p>
 *
 * <p>关闭状态下（非 DEBUG）直接放行，不做任何字符串拼接和响应体缓冲，零额外开销。</p>
 *
 * <p>注意：Spring 自带的 {@code org.springframework.web.client} DEBUG 只会打印 URL 和状态码，
 * 不含报文内容，所以想看 body 必须用本拦截器。</p>
 */
public class HttpLoggingInterceptor implements ClientHttpRequestInterceptor
{
    /** 独立 logger，便于在 logback 里单独开关，不影响 com.atguigu 全局级别 */
    private static final Logger log = LoggerFactory.getLogger("kmp.http");

    /** 单次打印 body 的最大字符数，超出截断，避免日志被大报文冲爆 */
    private static final int MAX_CHARS = 2000;

    /** 响应体超过该字节数不做缓冲，直接返回原始流 */
    private static final long MAX_CACHE_BYTES = 1024 * 1024L;

    /** 缩进前缀，方便肉眼区分方向 */
    private static final String INDENT = "    ";

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException
    {
        if (!log.isDebugEnabled())
        {
            return execution.execute(request, body);
        }

        long start = System.nanoTime();

        log.debug("--> {} {}", request.getMethod(), request.getURI());
        logHeaders(request.getHeaders());
        // 拦截器拿到的 body 已经是完整读出的字节数组，无需额外缓冲
        logPayload(body, request.getHeaders().getContentType());

        ClientHttpResponse response = execution.execute(request, body);
        long costMs = (System.nanoTime() - start) / 1_000_000L;

        log.debug("<-- {} {} ({} ms)", response.getStatusCode().value(), request.getURI().getPath(), costMs);
        logHeaders(response.getHeaders());

        return bufferResponseBody(response);
    }

    /**
     * 把响应体读出来打印，再包装成可重复读的响应交回业务代码。
     * <p>不包装的话业务侧拿到的流已被消费，会读不到数据。</p>
     */
    private static ClientHttpResponse bufferResponseBody(ClientHttpResponse response) throws IOException
    {
        MediaType contentType = response.getHeaders().getContentType();
        long declaredLength = response.getHeaders().getContentLength();

        if (!isTextLike(contentType))
        {
            log.debug("{}[body skipped: binary content-type={}, declaredLength={}]", INDENT, contentType, declaredLength);
            return response;
        }
        if (declaredLength > MAX_CACHE_BYTES)
        {
            log.debug("{}[body skipped: too large, content-type={}, declaredLength={}]", INDENT, contentType, declaredLength);
            return response;
        }

        byte[] bytes = StreamUtils.copyToByteArray(response.getBody());
        if (bytes.length > MAX_CACHE_BYTES)
        {
            log.debug("{}[body too large to print: {} bytes]", INDENT, bytes.length);
        }
        else
        {
            logPayload(bytes, contentType);
        }
        return new CachedResponse(response, bytes);
    }

    private static void logHeaders(HttpHeaders headers)
    {
        for (Map.Entry<String, List<String>> entry : headers.entrySet())
        {
            log.debug("{}{}: {}", INDENT, entry.getKey(), String.join(", ", entry.getValue()));
        }
    }

    private static void logPayload(byte[] bytes, MediaType contentType)
    {
        if (bytes == null || bytes.length == 0)
        {
            return;
        }
        if (!isTextLike(contentType))
        {
            log.debug("{}[payload skipped: binary content-type={}, {} bytes]", INDENT, contentType, bytes.length);
            return;
        }
        log.debug("{}body: {}", INDENT, abbreviate(new String(bytes, charsetOf(contentType))));
    }

    /** 只有文本类报文才打印内容，multipart、二进制流一律跳过 */
    private static boolean isTextLike(MediaType contentType)
    {
        if (contentType == null)
        {
            return true;
        }
        String type = contentType.getType();
        String subtype = contentType.getSubtype();
        if ("text".equalsIgnoreCase(type))
        {
            return true;
        }
        if ("json".equalsIgnoreCase(subtype) || subtype.toLowerCase().endsWith("+json"))
        {
            return true;
        }
        if ("xml".equalsIgnoreCase(subtype) || subtype.toLowerCase().endsWith("+xml"))
        {
            return true;
        }
        return "application/x-www-form-urlencoded".equalsIgnoreCase(type + "/" + subtype);
    }

    private static Charset charsetOf(MediaType contentType)
    {
        Charset charset = contentType == null ? null : contentType.getCharset();
        return charset == null ? StandardCharsets.UTF_8 : charset;
    }

    private static String abbreviate(String text)
    {
        if (text.length() <= MAX_CHARS)
        {
            return text;
        }
        return text.substring(0, MAX_CHARS) + "...(truncated, total " + text.length() + " chars)";
    }

    /**
     * 响应包装：body 已缓存为字节数组，重复调用 {@link #getBody()} 都能拿到完整内容。
     */
    private static final class CachedResponse implements ClientHttpResponse
    {
        private final ClientHttpResponse delegate;

        private final byte[] body;

        private CachedResponse(ClientHttpResponse delegate, byte[] body)
        {
            this.delegate = delegate;
            this.body = body;
        }

        @Override
        public HttpStatusCode getStatusCode() throws IOException
        {
            return delegate.getStatusCode();
        }

        @Override
        public String getStatusText() throws IOException
        {
            return delegate.getStatusText();
        }

        @Override
        public HttpHeaders getHeaders()
        {
            return delegate.getHeaders();
        }

        @Override
        public InputStream getBody()
        {
            return new ByteArrayInputStream(body);
        }

        @Override
        public void close()
        {
            delegate.close();
        }
    }
}
