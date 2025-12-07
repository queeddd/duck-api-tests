package autotests.duck_controller;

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

public class DuckDelete extends TestNGCitrusSpringSupport {

    String url = "http://localhost:2222";

    @Test(description = "Создание уточки, удаление и проверка корректного ответа сервера")
    @CitrusTest
    public void successDeleteDuck(@Optional @CitrusResource TestCaseRunner runner) {
        createDuck(runner, "grey", 1.43, "rubber", "quack", "ACTIVE");
        deleteDuck(runner, getIdCreatedDuck(runner));
        validateResponseActiveWingsFly(runner, "{\n \"message\": \"Duck is deleted\"\n}");
    }

    // Формирование POST-запроса для создания новой уточки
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
                                "\"wingsState\": \"" + wingsState + "\"}"));
    }

    // Извлечение id созданной уточки из ответа сервера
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

    // Формирование DELETE-запроса для удаления уточки
    public void deleteDuck(TestCaseRunner runner, String idDuck) {
        runner.$(
                http()
                        .client(url)
                        .send()
                        .delete("/api/duck/delete")
                        .queryParam("id", idDuck));
    }

    // Проверка ответа сервера на успешное удаление
    public void validateResponseActiveWingsFly(TestCaseRunner runner, String responseMessage) {
        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response(HttpStatus.OK)
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(responseMessage));
    }
}
