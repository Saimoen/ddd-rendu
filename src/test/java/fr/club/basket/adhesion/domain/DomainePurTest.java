package fr.club.basket.adhesion.domain;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Garde-fou d'architecture : le package domain ne dépend d'aucun framework.
 */
// 💡 Junior tip : ce test échoue dès que quelqu'un ajoute un @Entity, un @Service ou un
// @Autowired dans le domaine. La règle d'architecture n'est plus une simple convention orale :
// elle est vérifiée à chaque « mvn test ».
class DomainePurTest {

    private static final Path SOURCES_DU_DOMAINE = Path.of("src/main/java/fr/club/basket/adhesion/domain");
    private static final List<String> IMPORTS_INTERDITS = List.of(
            "import org.springframework",
            "import jakarta.persistence",
            "import javax.persistence",
            "import org.hibernate");

    @Test
    void le_domaine_ne_depend_ni_de_spring_ni_de_jpa() throws IOException {
        try (Stream<Path> fichiers = Files.walk(SOURCES_DU_DOMAINE)) {
            List<String> violations = fichiers
                    .filter(fichier -> fichier.toString().endsWith(".java"))
                    .flatMap(DomainePurTest::importsInterdits)
                    .toList();

            assertThat(violations).as("Imports de framework trouvés dans le domaine").isEmpty();
        }
    }

    private static Stream<String> importsInterdits(Path fichier) {
        try {
            return Files.readAllLines(fichier).stream()
                    .filter(ligne -> IMPORTS_INTERDITS.stream().anyMatch(ligne.strip()::startsWith))
                    .map(ligne -> fichier.getFileName() + " : " + ligne.strip());
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible de " + fichier, e);
        }
    }
}
