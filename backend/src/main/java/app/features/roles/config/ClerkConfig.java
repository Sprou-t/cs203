package app.features.roles.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import okhttp3.OkHttpClient;

/**
 * Configuration class for Clerk HTTP client
 * Provides HTTP client for Clerk API operations
 */
@Configuration
public class ClerkConfig {
    
    @Value("${clerk.secret-key:}")
    private String clerkSecretKey;
    
    /**
     * Creates OkHttp client bean configured for Clerk API
     * Used for managing user roles and metadata
     */
    @Bean
    public OkHttpClient clerkHttpClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS);
        
        // Only add Authorization header if secret key is configured
        if (clerkSecretKey != null && !clerkSecretKey.isEmpty()) {
            builder.addInterceptor(chain -> {
                okhttp3.Request original = chain.request();
                okhttp3.Request request = original.newBuilder()
                        .header("Authorization", "Bearer " + clerkSecretKey)
                        .header("Content-Type", "application/json")
                        .method(original.method(), original.body())
                        .build();
                return chain.proceed(request);
            });
        }
        
        return builder.build();
    }
    
    @Bean
    public String clerkApiBaseUrl() {
        return "https://api.clerk.com/v1";
    }
}
