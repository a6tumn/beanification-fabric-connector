package tamaized.beanification.connector.fabric;

import net.fabricmc.loader.api.FabricLoader;
import tamaized.beanification.InternalAutowired;
import tamaized.beanification.connector.impl.ScanData;
import tamaized.beanification.connector.impl.ScanningUtil;
import tamaized.beanification.scan.AnnotationScanData;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ModuleAnnotationRetriever implements AnnotationScanData.AnnotationScanFilterStrategy {

	@InternalAutowired
	private ModScanDataConverter modScanDataConverter;

	private final List<String> moduleNames;

	private final Map<String, Supplier<AnnotationScanData>> cachedModuleScan = new HashMap<>();

	public ModuleAnnotationRetriever(List<String> moduleNames) {
		this.moduleNames = moduleNames;
	}

	public final Optional<AnnotationScanData> getModuleScanData(String moduleName) {
		if (cachedModuleScan.containsKey(moduleName)) {
			return Optional.ofNullable(cachedModuleScan.get(moduleName).get());
		}

		FabricLoader.getInstance().getModContainer(moduleName).ifPresentOrElse(module -> {
			ScanData result = ScanningUtil.scanMod(module);
			cachedModuleScan.put(moduleName, () -> new AnnotationScanData(modScanDataConverter.convert(result)));
		}, () -> cachedModuleScan.put(moduleName, () -> null));

		return Optional.ofNullable(cachedModuleScan.get(moduleName).get());
	}

	@Override
	public final Stream<AnnotationScanData.AnnotationData> filter(AnnotationScanData scanData, ElementType elementType, List<Class<? extends Annotation>> types) {
		return types.stream().flatMap(type -> Stream.concat(
			scanData.getAnnotatedBy(type, elementType),
			moduleNames.stream().flatMap(moduleName -> getModuleScanData(moduleName)
				.map(s -> s.getAnnotatedBy(type, elementType))
				.orElseGet(Stream::empty)
			)
		));
	}

}
