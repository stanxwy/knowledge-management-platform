package com.atguigu.kmp.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

import lombok.Data;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.ThreadPoolExecutor;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;


@Configuration
@EnableScheduling
@MapperScan("com.atguigu.kmp.mapper")
@Data 
public class KmpConfig
{

    /** MinIO 公网访问端点，不包对象路径。 */
    @Value("${kmp.minio-public-endpoint}")
    private String minioPublicEndpoint;

    @Value("${kmp.knowledge-import.poll-interval-ms:5000}")
    private long knowledgeImportPollIntervalMs;

    @Value("${kmp.knowledge-import.batch-size:100}")
    private int knowledgeImportBatchSize;

    @Value("${kmp.knowledge-import.expire-minutes:30}")
    private long knowledgeImportExpireMinutes;


    @Value("${kmp.knowledge-system.base-url}")
    private String knowledgeSystemBaseUrl;

    @Value("${kmp.knowledge-system.connect-timeout}")
    private Duration knowledgeSystemConnectTimeout;

    @Value("${kmp.knowledge-system.read-timeout}")
    private Duration knowledgeSystemReadTimeout;

    /**
     * RestClient客户端：调用知识库接口
     *
     * @return RestClient
     */
    @Bean("knowledgeSystemRestClient")
    public RestClient knowledgeSystemRestClient()
    {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(knowledgeSystemConnectTimeout);
        requestFactory.setReadTimeout(knowledgeSystemReadTimeout);

        return RestClient
                .builder()
                .requestFactory(requestFactory)
                .requestInterceptor(new HttpLoggingInterceptor())
                .baseUrl(knowledgeSystemBaseUrl)
                .build();
    }


    @Value("${kmp.faq-search.base-url}")
    private String faqSearchBaseUrl;

    @Value("${kmp.faq-search.index-name}")
    private String faqSearchIndexName;

    @Value("${kmp.faq-search.connect-timeout}")
    private Duration faqSearchConnectTimeout;

    @Value("${kmp.faq-search.read-timeout}")
    private Duration faqSearchReadTimeout;

    /**
     * RestClient客户端：调用知识库接口
     *
     * @return RestClient
     */
    @Bean("faqSearchRestClient")
    public RestClient faqSearchRestClient()
    {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(faqSearchConnectTimeout);
        requestFactory.setReadTimeout(faqSearchReadTimeout);

        return RestClient
                .builder()
                .requestFactory(requestFactory)
                .requestInterceptor(new HttpLoggingInterceptor())
                .baseUrl(faqSearchBaseUrl)
                .build();
    }


    // @Value("${kmp.question-cluster.external-base-url}")
    private String questionClusterExternalBaseUrl;

    /**
     * RestClient客户端：调用知识库接口
     *
     * @return RestClient
     */
    @Bean("questionClusterRestClient")
    public RestClient questionClusterRestClient()
    {
        // TODO
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        // requestFactory.setConnectTimeout(null);
        // requestFactory.setReadTimeout(null);

        return RestClient
                .builder()
                .requestFactory(requestFactory)
                .requestInterceptor(new HttpLoggingInterceptor())
                .baseUrl(questionClusterExternalBaseUrl)
                .build();
    }

    
    /**
     * 注册 MySQL 分页插件；分页插件应保持为内部插件链的最后一项。
     *
     * @return MyBatis-Plus 插件链
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor()
    {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit(500L); // 超出直接拒绝，抛异常而非静默截断
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }


    /**
     * 百炼 REST 客户端统一使用五秒连接、二十秒读取超时。
     *
     * @return 独立 RestClient Builder
     */
    @Bean("qwenRestClientBuilder")
    public RestClient.Builder qwenRestClientBuilder()
    {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(20));
        return RestClient.builder()
                .requestFactory(requestFactory)
                .requestInterceptor(new HttpLoggingInterceptor());
    }

    /**
     * 手动检测任务单线程有界执行器。
     *
     * @return 检测任务执行器
     */
    @Bean("questionClusterCheckExecutor")
    public ThreadPoolTaskExecutor questionClusterCheckExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("question-cluster-check-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}