package tamaized.beanification.connector.impl;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.*;

import java.lang.annotation.ElementType;
import java.util.*;
import java.util.stream.Collectors;

public final class AnnotationCollector extends ClassVisitor {
	private @Nullable ClassMetadata metadata;
	private final Deque<ScanData.Annotation> annotations = new ArrayDeque<>();

	public AnnotationCollector() {
		super(Opcodes.ASM9);
	}

	@Override
	public void visit(int version, int access, String name, String signature, @Nullable String superName, String[] interfaces) {
		metadata = new ClassMetadata(
			Type.getObjectType(name),
			superName != null ? Type.getObjectType(superName) : null,
			Arrays.stream(interfaces).map(Type::getObjectType).collect(Collectors.toUnmodifiableSet())
		);
	}

	@Override
	public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
		return visitAnnotation(ElementType.TYPE, descriptor, Objects.requireNonNull(metadata).type().getClassName());
	}

	@Override
	public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
		return new FieldVisitor(Opcodes.ASM9) {
			@Override
			public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
				return AnnotationCollector.this.visitAnnotation(ElementType.FIELD, descriptor, name);
			}
		};
	}

	@Override
	public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
		return new MethodVisitor(Opcodes.ASM9) {
			@Override
			public AnnotationVisitor visitAnnotation(String annotationDescriptor, boolean visible) {
				return AnnotationCollector.this.visitAnnotation(ElementType.METHOD, annotationDescriptor, name + descriptor);
			}
		};
	}

	public void addTo(ScanData data) {
		ClassMetadata metadata = Objects.requireNonNull(this.metadata);
		data.getClasses().add(new ScanData.Class(metadata.type(), metadata.superType(), metadata.interfaces()));
		data.getAnnotations().addAll(annotations);
	}

	private AnnotationVisitor visitAnnotation(ElementType elementType, String descriptor, String member) {
		ScanData.Annotation annotation = new ScanData.Annotation(Type.getType(descriptor), elementType, Objects.requireNonNull(metadata).type(), member, new HashMap<>());
		annotations.addFirst(annotation);
		return ScanningUtil.createAnnotationVisitor(annotations, annotation, false);
	}

	private record ClassMetadata(Type type, @Nullable Type superType, Set<Type> interfaces) {
	}
}
