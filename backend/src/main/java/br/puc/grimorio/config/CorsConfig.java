package br.puc.grimorio.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Libera o frontend (Vite) para chamar a API direto pelo navegador. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

	private final String[] origins;

	public CorsConfig(@Value("${cors.allowed-origins}") String[] origins) {
		this.origins = origins;
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
				.allowedOrigins(origins)
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
	}
}
