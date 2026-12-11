/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.elasticsearch;

import io.spring.initializr.generator.buildsystem.Build;
import io.spring.initializr.generator.condition.ConditionalOnRequestedDependency;
import io.spring.initializr.generator.language.ClassName;
import io.spring.start.site.container.ComposeFileCustomizer;
import io.spring.start.site.container.DockerServiceResolver;
import io.spring.start.site.container.ServiceConnections.ServiceConnection;
import io.spring.start.site.container.ServiceConnectionsCustomizer;
import io.spring.start.site.container.Testcontainers;
import io.spring.start.site.container.Testcontainers.Container;
import io.spring.start.site.container.Testcontainers.SupportedContainer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for generation of projects that depend on Elasticsearch.
 *
 * @author Moritz Halbritter
 * @author Stephane Nicoll
 * @author Eddú Meléndez
 * @author Kaique Vieira Soares
 */
@Configuration(proxyBeanMethods = false)
class ElasticsearchProjectGenerationConfiguration {

	private static final ClassName SSL_ANNOTATION = ClassName
		.of("org.springframework.boot.testcontainers.service.connection.Ssl");

	@Bean
	@ConditionalOnRequestedDependency("testcontainers")
	ServiceConnectionsCustomizer elasticsearchServiceConnectionsCustomizer(Build build,
			DockerServiceResolver serviceResolver, Testcontainers testcontainers) {
		Container container = testcontainers.getContainer(SupportedContainer.ELASTICSEARCH);
		return (serviceConnections) -> {
			if (isElasticsearchEnabled(build)) {
				serviceResolver.doWith("elasticsearch9", (service) -> {
					ServiceConnection connection = ServiceConnection.ofContainer("elasticsearch", service,
							container.className(), container.generic());
					serviceConnections.addServiceConnection(connection.withAnnotation(SSL_ANNOTATION));
				});
			}
		};
	}

	@Bean
	@ConditionalOnRequestedDependency("docker-compose")
	ComposeFileCustomizer elasticsearchComposeFileCustomizer(Build build, DockerServiceResolver serviceResolver) {
		return (composeFile) -> {
			if (isElasticsearchEnabled(build)) {
				serviceResolver.doWith("elasticsearch9",
						(service) -> composeFile.services()
							.add("elasticsearch",
									service.andThen((builder) -> builder.environment("ELASTIC_PASSWORD", "secret")
										.environment("xpack.security.enabled", "false")
										.environment("discovery.type", "single-node"))));
			}
		};
	}

	private boolean isElasticsearchEnabled(Build build) {
		return build.dependencies().has("elasticsearch") || build.dependencies().has("data-elasticsearch")
				|| build.dependencies().has("spring-ai-vectordb-elasticsearch");
	}

}
