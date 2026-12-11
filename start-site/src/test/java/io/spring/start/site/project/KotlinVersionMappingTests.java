/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package io.spring.start.site.project;

import io.spring.initializr.generator.version.Version;
import io.spring.initializr.generator.version.VersionParser;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link KotlinVersionMapping}.
 *
 * @author Moritz Halbritter
 */
class KotlinVersionMappingTests {

	private final KotlinVersionMapping mapping = new KotlinVersionMapping();

	@CsvSource(textBlock = """
			2.3.0,17,25
			2.4.0,17,26
			""")
	@ParameterizedTest(name = "Kotlin {0} | min {1} | max {2}")
	void test(String kotlinVersion, int expectedJavaMin, int expectedJavaMax) {
		Version version = toVersion(kotlinVersion);
		int min = this.mapping.getMinJavaVersion(version);
		int max = this.mapping.getMaxJavaVersion(version);
		assertThat(min).isEqualTo(expectedJavaMin);
		assertThat(max).isEqualTo(expectedJavaMax);
	}

	private Version toVersion(String version) {
		return VersionParser.DEFAULT.parse(version);
	}

}
