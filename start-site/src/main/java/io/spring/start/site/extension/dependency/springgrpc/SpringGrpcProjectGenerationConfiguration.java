/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.extension.dependency.springgrpc;

import io.spring.initializr.generator.buildsystem.gradle.GradleBuildSystem;
import io.spring.initializr.generator.buildsystem.maven.MavenBuildSystem;
import io.spring.initializr.generator.condition.ConditionalOnBuildSystem;
import io.spring.initializr.generator.condition.ConditionalOnRequestedDependency;
import io.spring.initializr.generator.project.ProjectGenerationConfiguration;
import io.spring.start.site.extension.dependency.springgrpc.SpringGrpcProjectGenerationConfiguration.SpringGrpcCondition;

import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

/**
 * Configuration for generation of projects that depend on Spring gRPC.
 *
 * @author Moritz Halbritter
 */
@ProjectGenerationConfiguration
@Conditional(SpringGrpcCondition.class)
class SpringGrpcProjectGenerationConfiguration {

	private static final String GRPC_PLUGIN_VERSION = "0.9.6";

	@Bean
	GrpcProjectContributor grpcProjectContributor() {
		return new GrpcProjectContributor();
	}

	@Bean
	@ConditionalOnBuildSystem(value = GradleBuildSystem.ID, dialect = GradleBuildSystem.DIALECT_GROOVY)
	GrpcGradleGroovyBuildCustomizer grpcGradleGroovyBuildCustomizer() {
		return new GrpcGradleGroovyBuildCustomizer(GRPC_PLUGIN_VERSION);
	}

	@Bean
	@ConditionalOnBuildSystem(value = GradleBuildSystem.ID, dialect = GradleBuildSystem.DIALECT_KOTLIN)
	GrpcGradleKotlinBuildCustomizer grpcGradleKotlinBuildCustomizer() {
		return new GrpcGradleKotlinBuildCustomizer(GRPC_PLUGIN_VERSION);
	}

	@Bean
	@ConditionalOnBuildSystem(MavenBuildSystem.ID)
	GrpcMavenBuildCustomizer grpcMavenBuildCustomizer() {
		return new GrpcMavenBuildCustomizer();
	}

	static class SpringGrpcCondition extends AnyNestedCondition {

		SpringGrpcCondition() {
			super(ConfigurationPhase.PARSE_CONFIGURATION);
		}

		@ConditionalOnRequestedDependency("spring-grpc-server")
		static class SpringGrpcServer {

		}

		@ConditionalOnRequestedDependency("spring-grpc-client")
		static class SpringGrpcClient {

		}

	}

}
