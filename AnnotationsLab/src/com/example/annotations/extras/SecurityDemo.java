package com.example.annotations.extras;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;

class DocumentService {
	@RequiresRole({ "USER", "ADMIN" })
	public void lireDocument(String titre) {
		System.out.println("Lecture du document : " + titre);
	}

	@RequiresRole({ "ADMIN" })
	public void supprimerDocument(String titre) {
		System.out.println("Suppression définitive du document : " + titre);
	}
}

class SecurityProcessor {
	public static void executerAvecSecurite(Object service, String nomMethode, Set<String> rolesUtilisateur,
			Object... args) throws Exception {
		Class<?>[] paramTypes = Arrays.stream(args).map(Object::getClass).toArray(Class<?>[]::new);
		Method method = service.getClass().getMethod(nomMethode, paramTypes);

		if (method.isAnnotationPresent(RequiresRole.class)) {
			RequiresRole annotation = method.getAnnotation(RequiresRole.class);
			boolean autorise = Arrays.stream(annotation.value()).anyMatch(rolesUtilisateur::contains);

			if (!autorise) {
				throw new SecurityException("Accès refusé à '" + nomMethode + "'. Rôles requis : "
						+ Arrays.toString(annotation.value()) + " | Rôles actuels : " + rolesUtilisateur);
			}
		}
		method.invoke(service, args);
	}
}

public class SecurityDemo {
	public static void main(String[] args) {
		DocumentService docService = new DocumentService();
		Set<String> utilisateurStandard = Set.of("USER");

		try {
			SecurityProcessor.executerAvecSecurite(docService, "lireDocument", utilisateurStandard, "Rapport_2026.pdf");
			SecurityProcessor.executerAvecSecurite(docService, "supprimerDocument", utilisateurStandard,
					"Rapport_2026.pdf");
		} catch (Exception e) {
			System.err.println("Erreur de sécurité : " + e.getMessage());
		}
	}
}