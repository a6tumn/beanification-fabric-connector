package tamaized.beanification.gradle

import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.logging.Logging
import org.gradle.api.tasks.compile.JavaCompile
import tamaized.beanification.gradle.asm.CompileTimeTransformer

class BeanificationPlugin implements Plugin<Project> {

	@Override
	void apply(Project project) {
		def pluginJar = new File(BeanificationPlugin.class.protectionDomain.codeSource.location.toURI())

		project.extensions.getByType(LoomGradleExtensionAPI).runs.configureEach {
			if (pluginJar.name.endsWith('.jar'))
				jvmArguments.add("-javaagent:${pluginJar.absolutePath}")
		}

		project.tasks.withType(JavaCompile).configureEach {
			def outputDir = it.destinationDirectory
			it.doLast {
				def tree = outputDir.get().asFileTree
				println "Tree (Gradle-JavaCompile): ${tree}"
				tree.matching {
					it.include '**/*.class'
				}.each { file ->
					println "Processing: ${file.getName()}"
					CompileTimeTransformer.processClassFile(file) { Logging.getLogger(BeanificationPlugin).lifecycle(it) }
				}
			}
		}
	}
}