package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Компонент: модальное окно «Создать новый список желаний».
 */
public class CreateWishlistModal extends BasePage {

    private static final By MODAL = By.cssSelector(".modal.show");
    private static final By TITLE_INPUT = By.cssSelector(".modal.show input[type='text']");
    private static final By DESCRIPTION_TEXTAREA = By.cssSelector(".modal.show textarea");
    private static final By SUBMIT = By.xpath(
            "//div[contains(@class,'modal') and contains(@class,'show')]"
                    + "//button[normalize-space()='Создать']");

    public CreateWishlistModal(WebDriver driver) {
        super(driver);
    }

    /**
     * Заполняет форму и создаёт список желаний.
     *
     * @param title       название списка
     * @param description описание списка
     */
    public void create(String title, String description) {
        find(MODAL);
        find(TITLE_INPUT).sendKeys(title);
        List<WebElement> textareas = findAll(DESCRIPTION_TEXTAREA);
        if (!textareas.isEmpty()) {
            textareas.get(0).sendKeys(description);
        }
        find(SUBMIT).click();
        waitInvisible(MODAL);
    }
}
