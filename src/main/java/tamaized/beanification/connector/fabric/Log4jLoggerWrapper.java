package tamaized.beanification.connector.fabric;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tamaized.beanification.BeanContext;
import tamaized.beanification.util.LoggerWrapper;

public class Log4jLoggerWrapper implements LoggerWrapper {

	@SuppressWarnings("LoggerInitializedWithForeignClass")
	private static final Logger LOGGER = LoggerFactory.getLogger(BeanContext.class);

	@Override
	public void info(String text, Object... params) {
		LOGGER.info(text, params);
	}

	@Override
	public void debug(String text, Object... params) {
		LOGGER.debug(text, params);
	}

	@Override
	public void error(String text, Object... params) {
		LOGGER.error(text, params);
	}
}
