package ErudaxisFaculte.ErudaxisFaculte;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;

/**
 * Tableau de bord de l'établissement Faculté (lecture seule).
 * La connexion et le choix de l'établissement sont faits par BaseTest.
 * Les chiffres du tableau de bord changent chaque jour : on ne vérifie que les libellés.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DashboardFaculteTest extends BaseTest {

    @Test
    @Order(1)
    void laConnexionArriveSurLeTableauDeBordFaculte() {
        assertTrue(driver.getCurrentUrl().contains(cfg("dashboard.path")),
                "Le tableau de bord n'est pas affiché : " + driver.getCurrentUrl());
        assertTrue(isVisible(texteComplet("bienvenue chez facult"), 15),
                "Le message « Bienvenue chez faculte » est absent : mauvais établissement ?");
    }

    @Test
    @Order(2)
    void leMenuLateralProposeLesRubriques() {
        for (String rubrique : new String[] {"tableau de bord", "gestion administration",
                "gestion scolaire", "emplois", "assiduité", "lms", "cantine", "transport"}) {
            assertTrue(isVisible(texteComplet(rubrique), 10), "Rubrique absente du menu : " + rubrique);
        }
    }

    @Test
    @Order(3)
    void lesDeuxOngletsSontAffiches() {
        assertTrue(isVisible(texteComplet("mon tableau de bord"), 10), "Onglet « Mon tableau de bord » absent");
        assertTrue(isVisible(texteComplet("direction ia"), 10), "Onglet « Direction IA » absent");
    }

    @Test
    @Order(4)
    void leBilanAfficheSesFiltres() {
        for (String filtre : new String[] {"bilan", "comparer à", "période", "à date",
                "année complète", "année scolaire"}) {
            assertTrue(isVisible(texteComplet(filtre), 10), "Filtre du bilan absent : " + filtre);
        }
    }

    @Test
    @Order(5)
    void lesBlocsAujourdHuiEtATraiterSontAffiches() {
        assertTrue(isVisible(texteComplet("aujourd"), 10), "Bloc « Aujourd'hui » absent");
        assertTrue(isVisible(texteComplet("à traiter"), 10), "Bloc « À traiter » absent");
    }

    // Les balises script, style et noscript sont ignorées : leur texte est invisible et peut
    // contenir des mots courts (« code », « action »...) qui fausseraient la recherche.
    // Texte réparti sur plusieurs nœuds (ex. « Bienvenue chez » puis le nom de l'établissement) :
    // on cherche le plus petit élément dont le texte complet contient le fragment, sans tenir
    // compte de la casse. Le fragment doit être en minuscules et sans apostrophe.
    private static By texteComplet(String fragment) {
        String bas = "translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà')";
        return By.xpath("//*[not(self::script or self::style or self::noscript)"
                + " and contains(" + bas + ",'" + fragment + "')"
                + " and not(*[not(self::script or self::style or self::noscript)"
                + " and contains(" + bas + ",'" + fragment + "')])]");
    }
}