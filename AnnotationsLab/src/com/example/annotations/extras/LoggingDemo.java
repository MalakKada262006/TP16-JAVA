package com.example.annotations.extras;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.Arrays;

interface CalculService {
	@Loggable
	int additionner(int a, int b);

	String ping();
}

class CalculServiceImpl implements CalculService {
	@Override
	public int additionner(int a, int b) {
		return a + b;
	}

	@Override
	public String ping() {
		return "OK";
	}
}

class LoggingProxyHandler implements InvocationHandler {
	private final Object target;

	public LoggingProxyHandler(Object target) {
		this.target = target;
	}

	@Override
	public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
		if (method.isAnnotationPresent(Loggable.class)) {
			System.out.println("[LOG] Heure      : " + LocalDateTime.now());
			System.out.println("[LOG] Méthode    : " + method.getName());
			System.out.println("[LOG] Paramètres : " + (args != null ? Arrays.toString(args) : "[]"));

			Object resultat = method.invoke(target, args);

			System.out.println("[LOG] Retour     : " + resultat);
			return resultat;
		}
		return method.invoke(target, args);
	}

	@SuppressWarnings("unchecked")
	public static <T> T creerProxy(T target, Class<T> interfaceType) {
		return (T) Proxy.newProxyInstance(interfaceType.getClassLoader(), new Class<?>[] { interfaceType },
				new LoggingProxyHandler(target));
	}
}

public class LoggingDemo {
	public static void main(String[] args) {
		CalculService service = LoggingProxyHandler.creerProxy(new CalculServiceImpl(), CalculService.class);
		service.additionner(15, 27);
		System.out.println("Ping : " + service.ping());
	}
}
