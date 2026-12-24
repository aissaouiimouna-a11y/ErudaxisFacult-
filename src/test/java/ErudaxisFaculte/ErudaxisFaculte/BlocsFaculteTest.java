package ErudaxisFaculte.ErudaxisFaculte;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Gestion scolaire > Blocs et salles > Blocs (établissement Faculté).
 * Tests en lecture seule : la page n'a pas d'icône de suppression (œil et crayon seulement),
 * donc aucun bloc de test n'est créé, il ne pourrait pas être nettoyé.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BlocsFaculteTest extends BaseTest {

    private static final String PAGE_BLOCS = "/plan/parametresalle/bloc";

    private final By champRecherche = By.xpath("//input[@placeholder='Recherche...']");
    private final By lignes = By.xpath("//table//tbody//tr");

    @Test
    @Order(1)
    void laPageAfficheLeTitreEtLesBoutons() {
        ouvrirBlocs();

        assertTrue(visibleQuelquePart(texteComplet("liste des blocs"), 10), "Titre « Liste des blocs » absent");
        assertTrue(visibleQuelquePart(texteComplet("exporter"), 10), "Bouton « Exporter » absent");
        assertTrue(visibleQuelquePart(texteComplet("ajouter bloc"), 10), "Bouton « Ajouter bloc » absent");
        assertTrue(visibleQuelquePart(texteComplet("entrées par page"), 10), "Sélecteur « entrées par page » absent");
    }

    @Test
    @Order(2)
    void leTableauAfficheSesColonnes() {
        ouvrirBlocs();

        for (String colonne : new String[] {"code", "nom du bloc", "nombre des salles", "action"}) {
            if (!visibleQuelquePart(texteComplet(colonne), 10)) {
                screenshot("blocs-colonne-" + colonne.replace(' ', '-'));
                dumpPage("Colonne absente : " + colonne);
                assertTrue(false, "Colonne absente : " + colonne + " (voir la Console et target/screenshots)");
            }
        }
    }

    @Test
    @Order(3)
    void rechercherUnBlocFiltreLaListe() {
        ouvrirBlocs();
        Assumptions.assumeTrue(isPresent(lignes, 10), "Aucun bloc dans la liste : test ignoré");

        // On cherche le nom du premier bloc de la liste, quel qu'il soit
        String nom = driver.findElement(By.xpath("(//table//tbody//tr)[1]/td[2]")).getText().trim();
        Assumptions.assumeTrue(!nom.isEmpty(), "Le premier bloc n'a pas de nom : test ignoré");
        int avant = rowCount();

        WebElement champ = wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                .elementToBeClickable(champRecherche));
        replaceText(champ, nom);
        champ.sendKeys(Keys.ENTER);
        pause(1500);

        assertTrue(rowCount() >= 1, "Le bloc recherché n'apparaît pas : " + nom);
        assertTrue(rowCount() <= avant, "La recherche ne doit pas ajouter de lignes");
    }

    @Test
    @Order(4)
    void laPagePageDeuxAfficheLaSuite() {
        ouvrirBlocs();

        assertTrue(visibleQuelquePart(texteComplet("affichage 1 à"), 10), "Compteur « Affichage 1 à… » absent");
        Assumptions.assumeTrue(isPresent(By.xpath("//button[normalize-space(.)='2']"), 5),
                "Une seule page de blocs : test ignoré");

        safeClick(driver.findElement(By.xpath("//button[normalize-space(.)='2']")));
        pause(800);

        // 7 blocs par page : la page 2 commence au huitième
        assertTrue(visibleQuelquePart(texteComplet("affichage 8 à"), 10), "La page 2 ne commence pas au 8e bloc");
    }

    @Test
    @Order(5)
    void leMenuMeneALaListeDesBlocs() {
        openPage(cfg("dashboard.path"));

        clickByExactText("Gestion scolaire");
        clickByExactText("Blocs et salles");
        clickByExactText("Blocs");

        assertTrue(visibleQuelquePart(texteComplet("liste des blocs"), 10), "Le menu n'ouvre pas la liste des blocs");
        assertTrue(driver.getCurrentUrl().contains(PAGE_BLOCS),
                "URL inattendue : " + driver.getCurrentUrl());
    }

    // ---------- Outils ----------

    // Vrai dès qu'UN des éléments trouvés est affiché : certaines bibliothèques de tableaux
    // créent une copie cachée de l'en-tête, qui serait le premier élément trouvé.
    private static boolean visibleQuelquePart(By locator, int secondes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secondes)).until(d -> {
                for (WebElement e : d.findElements(locator)) {
                    try {
                        if (e.isDisplayed()) {
                            return true;
                        }
                    } catch (RuntimeException ignore) {
                        // élément remplacé pendant la lecture : on passe au suivant
                    }
                }
                return false;
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void ouvrirBlocs() {
        openPage(PAGE_BLOCS);
        assertTrue(visibleQuelquePart(texteComplet("liste des blocs"), 15),
                "La liste des blocs ne s'affiche pas : " + driver.getCurrentUrl());
    }

    // Les balises script, style et noscript sont ignorées : leur texte est invisible et peut
    // contenir des mots courts (« code », « action »...) qui fausseraient la recherche.
    // Texte réparti sur plusieurs nœuds : on cherche le plus petit élément dont le texte complet
    // contient le fragment, sans tenir compte de la casse (fragment en minuscules, sans apostrophe).
    private static By texteComplet(String fragment) {
        String bas = "translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈÀ','abcdefghijklmnopqrstuvwxyzéèà')";
        return By.xpath("//*[not(self::script or self::style or self::noscript)"
                + " and contains(" + bas + ",'" + fragment + "')"
                + " and not(*[not(self::script or self::style or self::noscript)"
                + " and contains(" + bas + ",'" + fragment + "')])]");
    }
}