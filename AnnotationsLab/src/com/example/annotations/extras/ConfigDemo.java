package com.example.annotations.extras;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Properties;

class AppConfig {
	@ConfigValue(key = "app.nom")
	private String nomApplication;

	@ConfigValue(key = "app.port", defaultValue = "80")
	private int port;

	@ConfigValue(key = "app.debug", defaultValue = "false")
	private boolean modeDebug;

	@ConfigValue(key = "app.timeout", defaultValue = "5000")
	private int timeout;

	@Override
	public String toString() {
		return "AppConfig{nom='" + nomApplication + "', port=" + port + ", debug=" + modeDebug + ", timeout=" + timeout
				+ "}";
	}
}

class ConfigInjector {
	public static void injecter(Object cible, String cheminFichier) throws IOException, IllegalAccessException {
		Properties props = new Properties();
		try (FileInputStream fis = new FileInputStream(cheminFichier)) {
			props.load(fis);
		}

		for (Field field : cible.getClass().getDeclaredFields()) {
			if (field.isAnnotationPresent(ConfigValue.class)) {
				ConfigValue annotation = field.getAnnotation(ConfigValue.class);
				String valeurBrute = props.getProperty(annotation.key(), annotation.defaultValue());

				field.setAccessible(true);
				Class<?> type = field.getType();

				if (type == String.class) {
					field.set(cible, valeurBrute);
				} else if (type == int.class || type == Integer.class) {
					field.setInt(cible, Integer.parseInt(valeurBrute));
				} else if (type == boolean.class || type == Boolean.class) {
					field.setBoolean(cible, Boolean.parseBoolean(valeurBrute));
				} else if (type == double.class || type == Double.class) {
					field.setDouble(cible, Double.parseDouble(valeurBrute));
				}
			}
		}
	}
}

public class ConfigDemo {
	public static void main(String[] args) throws Exception {
		AppConfig config = new AppConfig();
		ConfigInjector.injecter(config, "application.properties");
		System.out.println("Configuration chargée : " + config);
	}
}