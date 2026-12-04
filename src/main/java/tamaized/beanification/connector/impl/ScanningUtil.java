package tamaized.beanification.connector.impl;

import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class ScanningUtil {
	private static final Logger LOGGER = LoggerFactory.getLogger("beanification");

	public static ScanData scanMod(ModContainer modContainer) {
		ScanData result = new ScanData();
		for (Path root : modContainer.getRootPaths()) {
			try (Stream<Path> paths = Files.walk(root)) {
				paths.filter(path -> path.toString().endsWith(".class"))
					.forEach(path -> {
						try (InputStream in = Files.newInputStream(path)) {
							AnnotationCollector collector = new AnnotationCollector();
							ClassReader reader = new ClassReader(in);
							reader.accept(collector, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
							collector.addTo(result);
						} catch (IOException | IllegalArgumentException e) {
							LOGGER.error("Exception scanning {} path {}", modContainer, path, e);
						}
					});
			} catch (IOException e) {
				LOGGER.error("Exception scanning root {} of {}", root, modContainer, e);
			}
		}
		return result;
	}


	public static AnnotationVisitor createAnnotationVisitor(Deque<ScanData.Annotation> annotations, ScanData.Annotation annotation, boolean nestedAnnotation) {
		return new AnnotationVisitor(Opcodes.ASM9) {
			@Override
			public void visit(String name, Object value) {
				annotation.annotationData().put(name, value);
			}

			@Override
			public void visitEnum(String name, String desc, String value) {
				visit(name, new EnumHolder(desc, value));
			}

			@Override
			public AnnotationVisitor visitArray(String name) {
				List<Object> values = new ArrayList<>();
				annotation.annotationData().put(name, values);
				return createArrayAnnotationVisitor(values);
			}

			@Override
			public AnnotationVisitor visitAnnotation(String name, String desc) {
				Map<String, Object> values = new HashMap<>();
				annotation.annotationData().put(name, values);

				ScanData.Annotation child = new ScanData.Annotation(
					Type.getType(desc),
					annotation.targetType(),
					annotation.clazz(),
					annotation.memberName(),
					values
				);

				annotations.addFirst(child);
				return createAnnotationVisitor(annotations, child, true);
			}

			@Override
			public void visitEnd() {
				if (nestedAnnotation)
					annotations.addLast(annotations.removeFirst());
			}
		};
	}

	private static AnnotationVisitor createArrayAnnotationVisitor(List<Object> values) {
		return new AnnotationVisitor(Opcodes.ASM9) {
			@Override
			public void visit(String name, Object value) {
				values.add(value);
			}

			@Override
			public void visitEnum(String name, String desc, String value) {
				visit(name, new EnumHolder(desc, value));
			}
		};
	}

	public record EnumHolder(String desc, String value) {
	}
}
