/**
 * Поддерживаемые браузеры для запуска UI-тестов.
 * Имя браузера задаётся системным свойством {@code -Dbrowser}
 * и разбирается регистронезависимо через {@link #fromString(String)}.
 */
public enum BrowserType {
    CHROME,
    FIREFOX;

    /**
     * Разбирает имя браузера без учёта регистра.
     *
     * @param name имя браузера (chrome, Chrome, FIREFOX и т.д.)
     * @return соответствующий BrowserType
     * @throws IllegalArgumentException если имя не распознано
     */
    public static BrowserType fromString(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя браузера не задано");
        }
        return BrowserType.valueOf(name.trim().toUpperCase());
    }
}
