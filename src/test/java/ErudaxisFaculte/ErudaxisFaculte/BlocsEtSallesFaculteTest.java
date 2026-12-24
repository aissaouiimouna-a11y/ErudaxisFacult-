package ErudaxisFaculte.ErudaxisFaculte;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Vérifie la navigation en lecture seule vers les listes « Types de salles » et « Salles ».
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BlocsEtSallesFaculteTest extends BaseTest {

    @Test
    @Order(1)
    void leMenuOuvreLaListeDesTypesDeSalles() {
        verifierOuvertureDepuisLeMenu("Types de salles");
    }

    @Test
    @Order(2)
    void leMenuOuvreLaListeDesSalles() {
        verifierOuvertureDepuisLeMenu("Salles");
    }

    private void verifierOuvertureDepuisLeMenu(String sousMenu) {
        openPage(cfg("dashboard.path"));
        clickByExactText("Gestion scolaire");
        clickByExactText("Blocs et salles");
        clickByExactText(sousMenu);

        assertTrue(isVisible(By.xpath("//table"), 15),
                "La liste « " + sousMenu + " » ne s'affiche pas : " + driver.getCurrentUrl());
        assertTrue(visibleQuelquePart(By.xpath("//table//thead//th"), 10),
                "Les colonnes de la liste « " + sousMenu + " » sont absentes");
        assertTrue(!driver.getCurrentUrl().contains(cfg("dashboard.path")),
                "Le menu « " + sousMenu + " » n'a pas quitté le tableau de bord");
    }

    private static boolean visibleQuelquePart(By locator, int secondes) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secondes)).until(d -> {
                for (WebElement element : d.findElements(locator)) {
                    if (element.isDisplayed()) {
                        return true;
                    }
                }
                return false;
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
