package tamaized.beanification.connector.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import tamaized.beanification.connector.impl.ScanningUtil;
import tamaized.beanification.scan.AnnotationScanData;
import tamaized.beanification.scan.ScanCondition;

import java.util.Map;

public class RequiresEnvScanCondition implements ScanCondition {

	@Override
	public boolean test(AnnotationScanData.ScannedMember member) {
		Map<String, Object> requiresDist = member.annotations().get(AnnotationScanData.TypeData.of(RequiresEnv.class));
		if (requiresDist == null)
			return true;

		return requiresDist.get("value") instanceof ScanningUtil.EnumHolder holder && EnvType.valueOf(holder.value()) == FabricLoader.getInstance().getEnvironmentType();
	}

}
