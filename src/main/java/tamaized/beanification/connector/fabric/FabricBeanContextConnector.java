package tamaized.beanification.connector.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.jspecify.annotations.Nullable;
import tamaized.beanification.BeanContext;
import tamaized.beanification.ContextConnector;
import tamaized.beanification.InternalAutowired;
import tamaized.beanification.InternalBeanRegistrar;
import tamaized.beanification.connector.impl.ScanData;
import tamaized.beanification.connector.impl.ScanningUtil;
import tamaized.beanification.scan.AnnotationScanData;
import tamaized.beanification.scan.ScanCondition;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class FabricBeanContextConnector implements ContextConnector {

	@InternalAutowired
	private ModScanDataConverter modScanDataConverter;

	@InternalAutowired
	private ModuleAnnotationRetriever moduleAnnotationRetriever;

	private final String modid;

	private final List<String> moduleNames;

	@Nullable
	private ModContainer cachedModContainer;

	@Nullable
	private AnnotationScanData cachedScanData = null;

	private FabricBeanContextConnector(String modid, String... additionalScanModules) {
		this.modid = modid;
		moduleNames = Stream.concat(
			modid.equals("beanification") ? Stream.empty() : Stream.of("beanification"),
			Stream.of(additionalScanModules)
		).toList();
	}

	public static void init(String modid, String... additionalScanModules) {
		BeanContext.registerConnectors(new FabricBeanContextConnector(modid, additionalScanModules));
		BeanContext.init(new Log4jLoggerWrapper());
	}

	@Override
	public void registerInternalBeans(InternalBeanRegistrar registrar) {
		registrar.register(ModScanDataConverter.class, null, new ModScanDataConverter());
		registrar.register(ModuleAnnotationRetriever.class, null, new ModuleAnnotationRetriever(moduleNames));
	}

	@Override
	public List<ScanCondition> conditions() {
		return List.of(new RequiresModsScanCondition(), new RequiresEnvScanCondition());
	}

	public ModContainer getModContainer() {
		return Objects.requireNonNull(cachedModContainer);
	}

	@Override
	public AnnotationScanData scan(List<ScanCondition> conditions) {
		if (cachedScanData != null)
			return cachedScanData;

		ModContainer modContainer = FabricLoader.getInstance().getModContainer(modid).orElseThrow(() -> new RuntimeException("Where is " + modid + "???!"));

		cachedModContainer = modContainer;

		ScanData scanData = ScanningUtil.scanMod(modContainer);

		cachedScanData = new AnnotationScanData(
			moduleAnnotationRetriever,
			conditions,
			modScanDataConverter.convert(scanData)
		);
		return cachedScanData;
	}
}
