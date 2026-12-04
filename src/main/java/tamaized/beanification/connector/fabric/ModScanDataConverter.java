package tamaized.beanification.connector.fabric;

import tamaized.beanification.connector.impl.ScanData;
import tamaized.beanification.scan.AnnotationScanData;

import java.util.stream.Stream;

public class ModScanDataConverter {

	public Stream<AnnotationScanData.RawAnnotationData> convert(ScanData scanData) {
		return scanData.getAnnotations().stream().map(data -> new AnnotationScanData.RawAnnotationData(
			new AnnotationScanData.TypeData(data.annotationType().getClassName()),
			data.targetType(),
			new AnnotationScanData.TypeData(data.clazz().getClassName()),
			data.memberName(),
			data.annotationData()
		));
	}

}
