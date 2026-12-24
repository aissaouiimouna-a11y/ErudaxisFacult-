package ErudaxisFaculte.ErudaxisFaculte;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;

/**
 * Vérifie les listes et formulaires du paramétrage des moyennes sans créer de données.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ParametrageMoyennesFaculteTest extends BaseTest {

    private static final String PAGE_TYPES_EXAMEN = "/plan/parametresexamen/types-examen";
    private static final String PAGE_FORMULES = "/plan/parametresexamen/config-examen";
    private static final String PAGE_AJOUT_FORMULE = "/plan/parametresexamen/add-config";

    @Test
    @Order(1)
    void leMenuOuvreLaListeDesTypesDExamen() {
        ouvrirSousMenu("Types d'examen");

        assertTrue(driver.getCurrentUrl().contains(PAGE_TYPES_EXAMEN),
                "URL inattendue pour les types d'examen : " + driver.getCurrentUrl());
        assertTrue(isVisible(textLocatorIgnoreCase("liste des types des examens"), 10),
                "Le titre « Liste des types des examens » est absent");
        assertTrue(isVisible(By.xpath("//table"), 10), "Le tableau des types d'examen est absent");
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter types examen"), 10),
                "Le bouton d'ajout des types d'examen est absent");
    }

    @Test
    @Order(2)
    void leFormulaireTypeExamenSouvreEtPeutEtreAnnule() {
        ouvrirSousMenu("Types d'examen");
        clickByText("Ajouter types examen");

        assertTrue(isVisible(By.xpath(DIALOG), 10), "Le formulaire d'ajout du type d'examen est absent");
        assertTrue(isVisible(By.xpath(DIALOG + "//*[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà'),'ajouter types examen')]"), 10),
                "Le titre du formulaire d'ajout est absent");
        assertTrue(isVisible(By.xpath(DIALOG + "//input[contains(@placeholder,'Nom du type')]"), 10),
                "Le champ « Nom du type d'examen » est absent");
        assertTrue(isVisible(By.xpath(DIALOG + "//button[contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'ajouter plus')]"), 10),
                "Le bouton « Ajouter plus » est absent");

        closeDialog();
        assertTrue(isAbsent(By.xpath(DIALOG), 5), "Le formulaire doit se fermer après annulation");
    }

    @Test
    @Order(3)
    void leMenuOuvreLaListeDesFormules() {
        ouvrirSousMenu("Configuration des formules");

        assertTrue(driver.getCurrentUrl().contains(PAGE_FORMULES),
                "URL inattendue pour les formules : " + driver.getCurrentUrl());
        assertTrue(isVisible(textLocatorIgnoreCase("liste des formules"), 10),
                "Le titre « Liste des Formules » est absent");
        assertTrue(isVisible(By.xpath("//table"), 10), "Le tableau des formules est absent");
        for (String colonne : new String[] {"titre", "nombre des matières"}) {
            assertTrue(isVisible(textLocatorIgnoreCase(colonne), 10), "Colonne absente : " + colonne);
        }
        assertTrue(driver.findElements(By.xpath("//table//thead//th")).size() >= 3,
                "Les colonnes Titre, Nombre des matières et Action sont attendues");
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter formule"), 10),
                "Le bouton d'ajout de formule est absent");
    }

    @Test
    @Order(4)
    void leFormulaireAjoutFormuleAfficheSesChamps() {
        ouvrirSousMenu("Configuration des formules");
        clickByText("Ajouter formule");

        assertTrue(driver.getCurrentUrl().contains(PAGE_AJOUT_FORMULE),
                "Le bouton d'ajout n'ouvre pas le formulaire : " + driver.getCurrentUrl());
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter formule"), 10),
                "Le titre « Ajouter Formule » est absent");
        assertTrue(isVisible(textLocatorIgnoreCase("formation"), 10), "Le champ Formation est absent");
        assertTrue(isVisible(textLocatorIgnoreCase("titre"), 10), "Le champ Titre est absent");
        assertTrue(isVisible(textLocatorIgnoreCase("formule des matières"), 10),
                "La section « Formule Des Matières » est absente");
        assertTrue(isVisible(textLocatorIgnoreCase("formule finale"), 10),
                "La formule finale est absente");
        assertTrue(isVisible(textLocatorIgnoreCase("annuler"), 10), "Le bouton Annuler est absent");
        assertTrue(isVisible(textLocatorIgnoreCase("ajouter"), 10), "Le bouton Ajouter est absent");
        assertTrue(isVisible(By.xpath("//input[contains(@placeholder,'Titre de la formule')]"), 10),
                "Le champ « Titre de la formule » est absent");
    }

    private void ouvrirSousMenu(String sousMenu) {
        openPage(cfg("dashboard.path"));
        clickByExactText("Gestion scolaire");
        clickByExactText("Paramétrage des moyennes");
        clickByExactText(sousMenu);
    }
}
