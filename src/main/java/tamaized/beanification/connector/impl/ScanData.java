package tamaized.beanification.connector.impl;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Type;

import java.lang.annotation.ElementType;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class ScanData {
	private final Set<Annotation> annotations = new LinkedHashSet<>();
	private final Set<Class> classes = new LinkedHashSet<>();

	public Set<Class> getClasses() {
		return classes;
	}

	public Set<Annotation> getAnnotations() {
		return annotations;
	}

	public record Class(Type clazz, @Nullable Type parent, Set<Type> interfaces) {
	}

	public record Annotation(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {
	}
}
