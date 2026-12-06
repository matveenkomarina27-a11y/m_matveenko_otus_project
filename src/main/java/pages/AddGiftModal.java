package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Компонент: модальное окно «Добавить подарок».
 *
 * <p>Важно: необязательные поля ссылок заполняются валидными значениями —
 * пустые строки в storeUrl/imageUrl отклоняются API (найденное на реконе
 * расхождение UI/API: форма отправляет пустые строки, сервер отвечает 403).</p>
 */
public class AddGiftModal extends BasePage {

    private static final By MODAL = By.cssSelector(".modal.show");
    private static final By NAME_INPUT = By.cssSelector(".modal.show input[type='text']");
    private static final By DESCRIPTION_TEXTAREA = By.cssSelector(".modal.show textarea");
    private static final By STORE_URL_INPUT = By.cssSelector(".modal.show input[placeholder*='product']");
    private static final By PRICE_INPUT = By.cssSelector(".modal.show input[type='number']");
    private static final By IMAGE_URL_INPUT = By.cssSelector(".modal.show input[placeholder*='image']");
    private static final By SUBMIT = By.xpath(
            "//div[contains(@class,'modal') and contains(@class,'show')]"
                    + "//button[normalize-space()='Добавить']");

    public AddGiftModal(WebDriver driver) {
        super(driver);
    }

    /**
     * Заполняет форму и добавляет подарок в список.
     *
     * @param name        название подарка
     * @param description описание
     * @param storeUrl    ссылка на товар в магазине (валидный URL)
     * @param price       цена
     * @param imageUrl    ссылка на изображение (валидный URL)
     */
    public void add(String name, String description, String storeUrl, String price, String imageUrl) {
        find(MODAL);
        find(NAME_INPUT).sendKeys(name);
        find(DESCRIPTION_TEXTAREA).sendKeys(description);
        find(STORE_URL_INPUT).sendKeys(storeUrl);
        find(PRICE_INPUT).sendKeys(price);
        find(IMAGE_URL_INPUT).sendKeys(imageUrl);
        find(SUBMIT).click();
        waitInvisible(MODAL);
    }
}
