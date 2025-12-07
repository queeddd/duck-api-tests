package autotests.duck_action_controller;

import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import com.consol.citrus.testng.spring.TestNGCitrusSpringSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

import static com.consol.citrus.http.actions.HttpActionBuilder.http;
import static com.consol.citrus.validation.DelegatingPayloadVariableExtractor.Builder.fromBody;

public class DuckActionSwim extends TestNGCitrusSpringSupport {

    String url = "http://localhost:2222";

    // TODO: SHIFT-AQA-3
    @Test(description = "Успешная проверка способности утки плавать при корректном существующем ID")
    @CitrusTest
    public void successSwim(@Optional @CitrusResource TestCaseRunner runner) {

        // Создаем новую утку и получаем её уникальный идентификатор
        createDuck(runner, "brown", 2.32, "rubber", "quack", "ACTIVE");

        // Выполняем запрос на действие «плыть» с актуальным ID
        duckSwim(runner, getIdCreatedDuck(runner));

        // Проверяем, что сервис вернул корректный положительный ответ
        validateResponseSuccessSwim(runner, "{\n \"message\": \"I'm swimming\"\n}");
    }

    @Test(description = "Проверка плавания утки с некорректным или несуществующим ID")
    @CitrusTest
    public void invalidIdSwim(@Optional @CitrusResource TestCaseRunner runner) {

        // Выполняем запрос для несуществующего идентификатора
        duckSwim(runner, "999999");

        // Ожидаем ошибку 404 и валидируем содержимое ответа
        validateResponseInvalidIdSwim(runner, "{\n \"message\": \"Paws are not found ((((\"\n}");
    }

    // Отправка запроса на создание утки с заданными параметрами
    public void createDuck(TestCaseRunner runner, String color, double height, String material, String sound, String wingsState) {
        runner.$(
                http()
                        .client(url)
                        .send()
                        .post("/api/duck/create")
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body("{\n" +
                                "\"color\": \"" + color + "\",\n" +
                                "\"height\": " + height + ",\n" +
                                "\"material\": \"" + material + "\",\n" +
                                "\"sound\": \"" + sound + "\",\n" +
                                "\"wingsState\": \"" + wingsState + "\"}")
        );
    }

    // Извлечение ID созданной утки из JSON-ответа сервера
    public String getIdCreatedDuck(TestCaseRunner runner) {
        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response()
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .extract(fromBody().expression("$.id", "duckId"))
        );
        return "${duckId}";
    }

    // Выполнение запроса на выполнение действия "плыть"
    public void duckSwim(TestCaseRunner runner, String id) {
        runner.$(
                http()
                        .client(url)
                        .send()
                        .get("/api/duck/action/swim")
                        .queryParam("id", id)
        );
    }

    // Проверка ответа при передаче несуществующего ID (ожидаем 404)
    public void validateResponseInvalidIdSwim(TestCaseRunner runner, String responseMessage) {
        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response(HttpStatus.NOT_FOUND)
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(responseMessage)
        );
    }

    // Проверка корректного ответа сервиса при успешном плавании (ожидаем 200)
    public void validateResponseSuccessSwim(TestCaseRunner runner, String responseMessage) {
        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response(HttpStatus.OK)
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(responseMessage)
        );
    }
}
